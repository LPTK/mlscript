package hkmc2
package codegen
package javabackend

import hkmc2.utils.*, shorthands.*
import semantics.*, Elaborator.{Ctx, State}
import syntax.{Tree, Literal, MachineNum, MachineNumType, Keyword}
import Message.MessageContext
import scala.collection.mutable
import JavaCompiler.{namespace, typeArgs}

/** Generate a Java or Scala compilation unit from optimized, explicitly returning MIR.
  * Static declarations must be known before rendering signatures or forward references.
  * Keep Java names local to the emission request, including references to imported symbols. */
private final class JavaBuilder(language: JavaCompiler.Target, unit: Str, imported: collection.Map[Symbol, Str],
    reject: (Message, Opt[Loc]) => Nothing)(using ctx: Ctx, state: State):
  import TypedBackend.*

  private val scalaOutput = language != CompilationTarget.Java
  private def identifier(id: Str): Str = JavaNames.identifier(id, language)
  private def binders(vs: Ls[VarSymbol]): Str = language.typeArgs(vs.iterator.map(v => identifier(v.nme)))

  val exports = mutable.HashMap.empty[Symbol, Str]

  // A declaration names an existing JVM symbol. Escaped MLscript identifiers
  // must be a single Java name here, since no generated declaration can rename it.
  private def hostIdentifier(sym: Symbol): Str =
    val id = sym.nme
    if id.isEmpty || id.head.isDigit || !id.forall(c => c.isLetterOrDigit || c == '_' || c == '$') then
      reject(msg"'${sym.nme}' is not a ${language.displayName} identifier", sym.toLoc)
    id

  // Lowering erases declarations. Follow the declaration owners across imports
  // so aliases and opened packages always resolve to the original JVM path.
  private def hostName(cls: InnerSymbol): Str =
    val prefix = cls.asDefnSym.defn.flatMap(_.owner).fold("")(outer => hostName(outer) + ".")
    val suffix = if !scalaOutput && cls.asObj.isDefined then "$" else ""
    prefix + hostIdentifier(cls) + suffix

  // Keep the nominal identity behind each rendered class name for Java
  // widening conversions. The table belongs to this compilation unit.
  private val classes = mutable.HashMap.empty[Str, BaseTypeSymbol]
  private def lookup(sym: Symbol): Opt[Str] =
    val path = exports.get(sym).orElse(imported.get(sym)).orElse:
      sym match
        case cls: BaseTypeSymbol if cls.defn.exists(Inheritance.isExternal) => S(hostName(cls))
        case _ => N
    sym match
      case cls: BaseTypeSymbol => path.foreach(classes(_) = cls)
      case _ => ()
    path
  private def name(sym: Symbol): Str = lookup(sym).getOrElse:
    reject(msg"The ${language.displayName} backend has no binding for '${sym.nme}'", sym.toLoc)
  private val types = new JavaTypes(language, lookup, typeName)

  // Use wildcards for tests and any missing type arguments in public signatures.
  // A wildcard accepts any instantiation, even for bounded and higher-kinded parameters.
  private def typeName(raw: Str): Str =
    if !scalaOutput then raw
    else raw match
      case "Object" => "Any"
      case "Boolean" | "Long" | "Float" | "Double" => "java.lang." + raw
      case _ => classes.get(raw) match
        case S(cls) if cls.asObj.isDefined && cls.defn.exists(Inheritance.isExternal) => raw + ".type"
        case S(cls) => raw + language.typeArgs(cls.defn.iterator.flatMap(_.tparams.iterator.map(_ => "?")))
        case _ => raw

  // Generated type parameters are first-order. A host declaration may hide
  // higher-kinded parameters (such as the collection constructor in SeqOps).
  private def localParams(raw: Str): Ls[TyParam] = classes.get(raw).flatMap(_.defn) match
    case S(d) if !Inheritance.isExternal(d) => d.tparams
    case _ => Nil

  private def localType(raw: Str): Str =
    raw + language.typeArgs(localParams(raw).iterator.map(_ => "??"))

  private def declaration(id: Str, tpe: Str): Str =
    if scalaOutput then s"$id: ${typeName(tpe)}" else s"$tpe $id"

  private def storage(id: Str, tpe: Str): Str =
    if scalaOutput then s"var ${declaration(id, tpe)} = scala.compiletime.uninitialized"
    else s"${declaration(id, tpe)};"

  private def staticModifier(static: Bool): Str =
    if static && !scalaOutput then "static " else ""

  private def methodHeader(mods: Str, params: Ls[VarSymbol], result: Str, id: Str, args: Str): Str =
    if scalaOutput then s"${mods}def $id${binders(params)}($args): ${typeName(result)}"
    else s"$mods${genericPrefix(params)}$result $id($args)"

  private val code = new StringBuilder
  private var depth = 0
  private var serial = 0
  private def fresh(prefix: Str): Str =
    serial += 1
    prefix + "$" + serial
  private def line(text: Str): Unit =
    code ++= "  " * depth ++= (if scalaOutput then text.stripSuffix(";") else text) += '\n'
  private def section[A](header: Str)(body: => A): A =
    line(header + " {")
    indented(body)

  private def indented[A](body: => A): A =
    depth += 1
    val result = body
    depth -= 1
    line("}")
    result

  private def owner(sym: Opt[InnerSymbol]): Str = sym.fold(unit)(name)
  private def member(sym: TermSymbol): Str =
    if sym.defn.exists(Inheritance.isExternal) then hostIdentifier(sym) else identifier(sym.nme)
  private def hostCall(call: Call): Bool = call.fun.targetSymbol.exists:
    case f: TermSymbol if f.k == syntax.Fun => f.defn.exists(Inheritance.isExternal)
    case _ => false
  private def visibility(sym: TermSymbol): Str =
    if sym.isPrivate || sym.isExplicitlyPrivate then
      if scalaOutput then s"private[$unit] " else "private "
    else if scalaOutput then "" else "public "

  def program(block: Block, preserved: Set[ScopedSymbol], dependencies: Ls[Str]): Str =
    val globals = collectPreservedBindings(block, preserved)
    val declarations = mutable.LinkedHashMap.empty[Str, mutable.ListBuffer[Defn]]
    def register(parent: Str, d: Defn): Unit =
      declarations.getOrElseUpdate(parent, mutable.ListBuffer.empty) += d
    globals.foreach(sym => exports(sym) = unit + "." + identifier(sym.nme))
    foreachTopLevel(block):
      case c: ClsLikeDefn =>
        val parent = owner(c.owner)
        val path = parent + "." + identifier(c.sym.nme)
        c.companion match
          case S(mod) if isStandaloneModule(mod) => exports(mod.isym) = path
          case S(_) => reject(msg"Class companions are not supported by the ${language.displayName} backend", c.sym.toLoc)
          case N =>
            exports(c.isym) = path
            if c.isSingleton then exports(c.sym) = path + ".$instance"
        register(parent, c)
      case f: FunDefn =>
        exports(f.dSym) = unit + "." + member(f.dSym)
        register(unit, f)
      case v: ValDefn if v.owner.isEmpty && globals(v.sym) =>
        exports(v.tsym) = name(v.sym)
        register(unit, v)
      case _ => ()

    def members(parent: Str): Unit = declarations.get(parent).foreach: ds =>
      ds.foreach:
        case f: FunDefn => method(f, true, Set.empty)
        case v: ValDefn => field(v.tsym, true, Set.empty)
        case c @ ClsLikeDefn(companion = S(mod)) =>
          val id = identifier(c.sym.nme)
          // A stable Scala val forces the outer object's initializer on first
          // access. A nested object alone can initialize independently on the JVM.
          if scalaOutput then line(s"val $id = new $id$$Module()")
          section(if scalaOutput then s"final class $id$$Module" else "public static final class " + id):
            if !scalaOutput then line(s"static { $unit.$$init(); }")
            mod.publicFields.foreach((_, f) => field(f, true, Set.empty))
            mod.privateFields.foreach(f => field(f, true, Set.empty))
            mod.methods.foreach(m => method(m, true, Set.empty))
            members(name(mod.isym))
        case c: ClsLikeDefn => clazz(c)

    if scalaOutput then line(ScalaRuntime.header)
    line(s"package ${language.namespace};")
    if scalaOutput then line("import mlsErasure.??")
    if !scalaOutput then line("""@SuppressWarnings({"unchecked", "rawtypes"})""")
    section(if scalaOutput then s"object $unit" else s"public final class $unit"):
      if !scalaOutput then line(s"private $unit() {}")
      globals.toVector.sortBy(_.uid).foreach:
        case v: LocalVarSymbol =>
          line((if scalaOutput then "" else "public static ") + storage(identifier(v.nme), types.raw(v.erasedType)))
        case _ => ()
      members(unit)
      // Static entry points may be called directly by Java. Force dependencies to
      // initialize even when a source import is used only for its side effects.
      if scalaOutput then
        line("def $init(): Unit = ()")
        line("val $result: Any = $entry()")
      else
        line("public static void $init() {}")
        line("public static final Object $result = $entry();")
      section(if scalaOutput then "private def $entry(): Any =" else "private static Object $entry()"):
        dependencies.foreach(dep => line(s"$dep.$$init();"))
        val body = new Body(N, JavaType.any)
        if body.block(block) then line("return MlsRuntime.Unit.INSTANCE;")
    code.result()

  private def field(sym: TermSymbol, static: Bool, bound: Set[VarSymbol]): Unit =
    // Java field access selects storage statically. Hiding an inherited field
    // would let a base-typed reader see a different value from a derived reader.
    if sym.defn.exists(Inheritance.isOpen) then
      reject(msg"The ${language.displayName} backend does not support open fields", sym.toLoc)
    val t = types.slot(sym.erasedType, types.fieldSignature(sym), bound)
    line(visibility(sym) + staticModifier(static) + storage(member(sym), t.signature))

  private def fixedParams(ps: LoweredParamList): Ls[Param] =
    if ps.restParam.nonEmpty then reject(msg"${language.displayName} methods require fixed parameter lists", ps.toLoc)
    ps.params

  private def classParams(cls: ClsLikeDefn): Ls[Param] =
    (cls.paramsOpt.toList ::: cls.auxParams).flatMap(fixedParams)

  private def clazz(cls: ClsLikeDefn): Unit =
    if cls.methodKeys.nonEmpty then reject(msg"${language.displayName} requires statically named methods", cls.sym.toLoc)
    val id = identifier(cls.sym.nme)
    val source = cls.isym.defn
    val vars = source.toList.flatMap(_.tparams.map(_.sym))
    val bound = vars.toSet
    val parent = cls.parentPath.map(p => p.classSymbol.getOrElse:
      reject(msg"${language.displayName} requires a statically known superclass", p.toLoc))
    val ext = parent.fold("")(p => " extends " + types.parent(name(p), p, source.flatMap(_.ext), bound))
    val abstractMethods = source.toList.flatMap(_.body.methods.filter(Inheritance.isAbstract))
    abstractMethods.find(_.k != syntax.Fun).foreach: field =>
      reject(msg"The ${language.displayName} backend does not support abstract fields", field.tsym.toLoc)
    val modifier = if abstractMethods.nonEmpty || Inheritance.hasModifier(cls.annotations, Keyword.`abstract`)
      then "abstract " else ""
    val body = new Body(S(cls.isym), JavaType.any)
    val header = body.header(classParams(cls), bound)
    val hidden = cls.isSingleton || source.exists:
      case c: ClassDef => c.privateCtor.nonEmpty
      case _ => false
    val baseArgs = parent.fold(""): p =>
      val (prefix, args) = splitSuperTail(cls.preCtor).getOrElse:
        reject(msg"${language.displayName} requires a direct parent constructor call", cls.sym.toLoc)
      if !prefix.isEmpty then reject(msg"${language.displayName} requires simple parent constructor arguments", cls.sym.toLoc)
      val base = p.irClsLikeDefn.getOrElse(reject(msg"${language.displayName} requires a compiled parent class", cls.sym.toLoc))
      body.arguments(args, classParams(base), cls.sym.toLoc).mkString("(", ", ", ")")
    val declaration = s"${modifier}class $id${binders(vars)}"
    val classHeader = if scalaOutput then
      val ctorAccess = if hidden then s" private[$unit] " else ""
      s"$declaration$ctorAccess($header)$ext$baseArgs"
    else s"public static $declaration$ext"
    if scalaOutput && cls.isSingleton then line(s"object $id { ${storage("$instance", id)} }")
    section(classHeader):
      if scalaOutput then line(s"$unit.$$init()")
      else
        line(s"static { $unit.$$init(); }")
        if cls.isSingleton then line(s"private static $id $$instance;")
      cls.publicFields.foreach((_, f) => field(f, false, bound))
      cls.privateFields.foreach(f => field(f, false, bound))
      def initialize(): Unit =
        if parent.isEmpty then body.block(cls.preCtor)
        body.block(cls.ctor)
        ()
      if scalaOutput then initialize()
      else
        val access = if hidden then "private" else "public"
        section(s"$access $id($header)"):
          if parent.nonEmpty then line(s"super$baseArgs;")
          initialize()
      abstractMethods.foreach: td =>
        val tparams = td.signatureHeader.typeParamSymbols
        val scope = bound ++ tparams
        val ret = types.slot(td.tsym.declaredResultType, td.resultSignature, scope)
        val args = new Body(S(cls.isym), ret).header(physical(td.tsym).flatMap(fixedParams), scope)
        line(methodHeader(if scalaOutput then "" else "public abstract ", tparams, ret.signature, member(td.tsym), args) + ";")
      cls.methods.foreach(m => method(m, false, bound))

  private def genericPrefix(vs: Ls[VarSymbol]): Str = if vs.isEmpty then "" else binders(vs) + " "

  private def physical(sym: TermSymbol): Ls[LoweredParamList] = sym.irFunDefn match
    case S(f) => f.params
    case N => sym.defn.toList.flatMap(_.physicalParams.map(LoweredParamList.callingConvention))

  private def method(f: FunDefn, static: Bool, enclosing: Set[VarSymbol]): Unit =
    val sym = f.dSym
    if f.generator || f.async then reject(msg"${language.displayName} does not support generators or async functions", sym.toLoc)
    val tparams = sym.defn.toList.flatMap(_.signatureHeader.typeParamSymbols)
    val bound = enclosing ++ tparams
    val ret = types.slot(sym.declaredResultType, sym.defn.flatMap(_.resultSignature), bound)
    val body = new Body(if static then N else f.owner, ret)
    val ps = f.params.flatMap(fixedParams)
    val args = body.header(ps, bound)
    val overrides = sym.defn.exists(Inheritance.hasModifier(_, Keyword.`override`))
    val mods = visibility(sym) + staticModifier(static) + (if scalaOutput && overrides then "override " else "")
    if overrides && !scalaOutput then line("@Override")
    val signature = methodHeader(mods, tparams, ret.signature, member(sym), args)
    section(if scalaOutput then signature + " =" else signature):
      if scalaOutput then body.mutableParameters(ps, f.body)
      body.block(f.body)

  /** Use Java assignment conversions when the source type already fits.
    * Java rejects direct casts between unrelated final classes. Going through
    * Object in that case retains the runtime check of an MIR ascription. */
  private def convert(value: Str, from: Str, to: Str): Str =
    if fits(from, to) then value
    else if scalaOutput then
      if subtype(from, to) then value else s"$value.asInstanceOf[${typeName(to)}]"
    else if from == "Object" || from == "Number" && numeric(to) || subtype(to, from) then s"(($to) ($value))"
    else if subtype(from, to) then
      // A Scala singleton may extend C[Nothing], which Java cannot pass as
      // C[A]. Keep the raw conversion at that boundary.
      if classes(from).asObj.nonEmpty && classes(to).defn.exists(_.tparams.nonEmpty)
      then s"(($to) ($value))" else value
    else s"(($to) (Object) ($value))"

  private def fits(from: Str, to: Str): Bool =
    to == "Object" || from == to || to == "Number" && numeric(from)

  private def subtype(sub: Str, sup: Str): Bool =
    classes.get(sub).exists(a => classes.get(sup).exists(b => ErasedType.isSubtypeOf(a, b).contains(true)))

  private def numeric(tpe: Str): Bool = tpe match
    case "Integer" | "Long" | "Float" | "Double" => true
    case _ => false

  private def literal(lit: Literal): Str = lit match
    case Tree.IntLit(n) =>
      if !n.isValidInt then reject(msg"${language.displayName} integer literals must fit in a signed 32-bit integer", lit.toLoc)
      n.toString
    case Tree.DecLit(n) => n.toDouble.toString
    case Tree.BoolLit(b) => b.toString
    case Tree.StrLit(s) =>
      val escaped = s.iterator.map:
        case '"' => "\\\""
        case '\\' => "\\\\"
        case ch if ch < ' ' && scalaOutput => f"\\u${ch.toInt}%04x"
        case ch if ch < ' ' => f"\\${ch.toInt}%03o"
        case ch if ch >= 127 => f"\\u${ch.toInt}%04x"
        case ch => ch.toString
      escaped.mkString("\"", "", "\"")
    case Tree.UnitLit(_) => "null"
    case Tree.MachineNumLit(n) => n match
      case _: MachineNum.Int64 => n.numeral + "L"
      case _: MachineNum.Float32 => n.numeral + "f"
      case _ => n.numeral

  /** A method's names and control flow. Java locals use only raw types. The source
    * binders are in scope at parameter, result and field boundaries. */
  private final class Body(receiver: Opt[InnerSymbol], ret: JavaType):
    private val locals = mutable.HashMap.empty[Symbol, Str]
    private val parameters = mutable.HashMap.empty[Symbol, JavaType]
    private lazy val selfType = receiver.fold(JavaType.any): cls =>
      val params = cls.asDefnSym.defn.toList.flatMap(_.tparams.map(_.sym))
      JavaType(name(cls), name(cls), params.iterator.map(v => v -> JavaType.parameter(v, language)).toMap, N)
    private def local(sym: Symbol): Str =
      locals.getOrElseUpdate(sym, fresh(identifier(sym.nme)))

    def header(ps: Ls[Param], bound: Set[VarSymbol]): Str =
      ps.iterator.map: p =>
        val slot = types.slot(p.sym.erasedType, p.sign, bound)
        parameters(p.sym) = slot
        declaration(local(p.sym), slot.signature)
      .mkString(", ")

    // Tail-call elimination updates the arguments of a loop in place. Scala
    // parameters are immutable, so only copy those the loop assigns to.
    def mutableParameters(ps: Ls[Param], body: Block): Unit =
      ps.foreach: p =>
        if body.definedVars(p.sym) then
          val arg = local(p.sym)
          val id = fresh(identifier(p.sym.nme))
          locals(p.sym) = id
          parameters.remove(p.sym)
          line(s"var ${declaration(id, localType(types.raw(p.sym.erasedType)))} = $arg")

    // Use the declarations visible to javac. MIR can infer a narrower result
    // for a call or field read through an erased type parameter.
    private def memberType(path: Path, sym: TermSymbol): JavaType =
      val base = path match
        case Select(q, _) => pathType(q)
        case _ => selfType
      types.member(sym, base)

    // Rendering a.b.c also emits each prefix as a receiver. Reuse its
    // declaration type so a chain of n selections takes n member lookups.
    private lazy val selections = new java.util.IdentityHashMap[Select, JavaType]
    private def pathType(path: Path): JavaType = path match
      case sel: Select => Option(selections.get(sel)).getOrElse:
        val tpe = referenceType(sel)
        selections.put(sel, tpe)
        tpe
      case Value.This(sym) if receiver.contains(sym) => selfType
      case Value.SimpleRef(v: LocalVarSymbol) => parameters.getOrElse(v, JavaType.plain(types.raw(v.erasedType)))
      case _ => referenceType(path)

    private def referenceType(path: Path): JavaType = path.targetSymbol match
      case S(f: TermSymbol) if f.k != syntax.Fun || f.defn.exists(_.physicalParams.isEmpty) => memberType(path, f)
      case _ => JavaType.plain(simpleType(path))

    // An erased operand can be passed to a T slot via the raw owner.
    // Casting it to the concrete argument of T would impose an extra runtime
    // check at the write. A raw method invocation also erases its result.
    private def rawCall(fun: Path, sym: TermSymbol, argss: NELs[Ls[Arg]]): Set[VarSymbol] =
      val base = fun match
        case Select(q, _) => pathType(q)
        case _ => selfType
      val bound = ownerParams(sym)
      if bound.isEmpty || !scalaOutput && base.signature == base.raw && base.arguments.isEmpty then Set.empty
      else
        // A cast changes the receiver for every argument in the same call.
        // Include all consumed parameters when any argument needs erasure.
        val writes = Set.newBuilder[VarSymbol]
        var erase = false
        physical(sym).lazyZip(argss).foreach: (ps, args) =>
          val padded = OptionalParams.pad(fixedParams(ps), args).getOrElse:
            reject(msg"Missing required argument for ${language.displayName} call", fun.toLoc)
          ps.params.lazyZip(padded).foreach: (p, a) =>
            val tpe = types.slot(p.sym.erasedType, p.sign, bound)
            writes ++= tpe.parameters
            if eraseWrite(tpe, base, a.value) then erase = true
        if erase then writes.result() else Set.empty

    private def ownerParams(sym: TermSymbol): Set[VarSymbol] =
      fieldOwner(sym).flatMap(_.defn) match
        case S(cls) if cls.tparams.nonEmpty => cls.tparams.iterator.map(_.sym).toSet
        case _ => Set.empty

    // A field and a method parameter consume their input in the same way.
    // A direct T can use a simple declaration lookup. For nested inputs
    // such as Box[T], use the erased interface without expanding T.
    private def eraseWrite(tpe: JavaType, base: JavaType, actual: Result): Bool =
      if !tpe.parameters.hasNext then false
      else
        val from = resultType(actual)
        if (base eq selfType) && from == tpe then false
        else tpe.parameter.flatMap(base.arguments.get) match
          case S(arg) if arg.arguments.isEmpty && arg.parameter.isEmpty && arg.raw == arg.signature =>
            !fits(from.valueType, arg.raw) && !subtype(from.valueType, arg.raw)
          case S(arg) if arg.parameter.nonEmpty => from.parameter != arg.parameter
          case _ => scalaOutput || base.signature != base.raw || base.arguments.nonEmpty

    private def javaType(r: Result): Str = resultType(r).valueType

    private def resultType(r: Result): JavaType = r match
      case p: Path => pathType(p)
      case Call(Value.SimpleRef(op: BuiltinSymbol), _) => op.nme match
        case "!" | "===" | "!==" | "<" | ">" | "<=" | ">=" => JavaType.plain("Boolean")
        case "-" | "*" | "/" | "%" => JavaType.plain("Number")
        case _ => JavaType.any
      case Call(fun, argss) => fun.targetSymbol match
        case S(f: TermSymbol) if f.k == syntax.Fun =>
          if rawCall(fun, f, argss).nonEmpty then JavaType.plain(types.raw(f.declaredResultType)) else memberType(fun, f)
        case _ => JavaType.plain(fun.classSymbol.fold("Object")(name))
      case _ => JavaType.plain(simpleType(r))

    private def simpleType(r: Result): Str = r match
      case Value.This(sym: InnerSymbol) => types.nominal(sym).getOrElse("Object")
      case Value.Lit(Tree.IntLit(_)) => "Integer"
      case Value.Lit(Tree.StrLit(_)) => "String"
      case Value.Lit(Tree.BoolLit(_)) => "Boolean"
      case Value.Lit(Tree.DecLit(_)) => "Double"
      case Cast(_, target, _) => types.raw(S(target))
      case _: Tuple => "MlsRuntime.Tuple"
      case Instantiate(_, cls, _) => cls.classSymbol.fold("Object")(name)
      case p: Path => p.targetSymbol match
        case S(obj: ModuleOrObjectSymbol) => types.nominal(obj).getOrElse("Object")
        case S(field: TermSymbol) => types.raw(field.erasedType)
        case _ => "Object"
      case _ => "Object"

    // Locals already have the erased type. At a typed boundary, only the
    // type arguments change. An ascription preserves the MIR's nominal checks.
    private def eraseArguments(value: Str, path: Opt[Result], raw: Str, erased: => Str): Str =
      path match
        case S(Value.SimpleRef(v: LocalVarSymbol)) if locals.contains(v) && !parameters.contains(v) &&
            types.raw(v.erasedType) == raw && localParams(raw).nonEmpty => value
        case _ => s"($value: $erased)"

    private def slot(r: Result, tpe: Str): Str = r match
      // A cast to List[A] already checks List at runtime. Avoid emitting
      // both the MIR cast to List[?] and a second cast for the signature.
      case Cast(inner, target, _) if scalaOutput && tpe.startsWith(types.raw(S(target)) + "[") =>
        slot(inner, tpe)
      case _ =>
        adaptToSlot(r, r.toLoc)(result(r))(
          (value, _) =>
            val from = resultType(r)
            if scalaOutput && (from.signature == tpe || typeName(from.raw) == tpe) then value
            else if scalaOutput && tpe.startsWith(from.raw + "[") && localParams(from.raw).nonEmpty then
              eraseArguments(value, S(r), from.raw, localType(from.raw))
            else convert(value, from.valueType, tpe),
          effect => effect.fold("null")(x => convert(s"MlsRuntime.discard($x)", "Object", tpe)))

    private def self(sym: InnerSymbol): Str =
      if receiver.contains(sym) then "this"
      else if sym == ctx.builtins.Unit then "MlsRuntime.Unit.INSTANCE"
      else if sym.asObj.isDefined then
        // Scala emits a singleton class with a static MODULE$ field.
        val external = sym.asDefnSym.defn.exists(Inheritance.isExternal)
        if external && scalaOutput then name(sym)
        else name(sym) + (if external then ".MODULE$" else ".$instance")
      else reject(msg"${language.displayName} cannot access this enclosing receiver", sym.toLoc)

    private def variable(sym: ScopedSymbol): Str = lookup(sym).getOrElse:
      locals.getOrElse(sym, reject(msg"${language.displayName} cannot access the local binding '${sym.nme}' here", sym.toLoc))

    private def access(sym: TermSymbol, qual: Opt[Path], erase: Set[VarSymbol]): Str =
      fieldOwner(sym) match
        case S(mod: ModuleOrObjectSymbol) if mod.asMod.nonEmpty => name(mod) + "." + member(sym)
        case S(cls) =>
          val ownerType = name(cls)
          // Generic Scala collections expose overloaded bridge methods on
          // subclasses. Qualify calls taking arguments through the declared
          // owner to disambiguate these methods for javac.
          val bridge = !scalaOutput && cls.defn.exists(_.tparams.nonEmpty) &&
            sym.defn.exists(d => Inheritance.isExternal(d) && d.physicalParams.nonEmpty) &&
            qual.exists(q => javaType(q) != ownerType && subtype(javaType(q), ownerType))
          val base =
            if scalaOutput && erase.nonEmpty then
              val recv = qual.fold(self(cls))(slot(_, ownerType))
              // Unrelated positions can be higher-kinded, so leave them existential.
              eraseArguments(recv, qual, ownerType, ownerType + language.typeArgs(
                cls.defn.iterator.flatMap(_.tparams.iterator.map(p => if erase(p.sym) then "??" else "?"))))
            else if !scalaOutput && (erase.nonEmpty || bridge) then s"(($ownerType) (${qual.fold(self(cls))(result)}))"
            else qual.fold(self(cls))(slot(_, ownerType))
          base + "." + member(sym)
        case N if sym.owner.isEmpty => name(sym)
        case N => reject(msg"${language.displayName} requires a class or module for '${sym.nme}'", sym.toLoc)

    private def read(sym: TermSymbol, qual: Opt[Path]): Str =
      val ref = access(sym, qual, erase = Set.empty)
      if sym.k != syntax.Fun || scalaOutput && sym.defn.exists(d => Inheritance.isExternal(d) && d.physicalParams.isEmpty) then ref
      else if sym.irFunDefn.exists(_.params.isEmpty) || sym.defn.exists(_.physicalParams.isEmpty) then ref + "()"
      else functionValue(ref, sym)

    private def functionValue(ref: Str, sym: TermSymbol): Str =
      val args = fresh("args")
      val ps = physical(sym) match
        case ps :: Nil => ps
        case _ => reject(msg"${language.displayName} function values require a single parameter list", sym.toLoc)
      val params = fixedParams(ps)
      val actual = params.iterator.zipWithIndex.map: (p, i) =>
        val v = if scalaOutput then
          if p.flags.opt then s"(if $args.length > $i then $args($i) else null)" else s"$args($i)"
        else if p.flags.opt then s"$args.length > $i ? $args[$i] : null" else s"$args[$i]"
        convert(v, "Object", types.raw(p.sym.erasedType))
      val check = s"MlsRuntime.checkArity($args, ${ps.paramCountLB}, ${params.size});"
      if scalaOutput then s"(($args: Array[Any]) => { $check $ref(${actual.mkString(", ")}) }: MlsRuntime.Fn)"
      else s"((MlsRuntime.Fn) ($args -> { $check return $ref(${actual.mkString(", ")}); }))"

    private def operand(arg: Arg): Str =
      if arg.spread.nonEmpty then reject(msg"Spread arguments are not supported by the ${language.displayName} backend", arg.value.toLoc)
      result(arg.value)

    // Check the outer class of an erased input. Reconstructing its arguments
    // can introduce an independent wildcard inside an invariant type such as
    // Cell[Cell[T]], which Scala cannot pass to a Sink[??].
    private def input(tpe: Opt[ErasedValueType], sign: Opt[Term]): Str =
      val raw = types.raw(tpe)
      if !scalaOutput then raw
      else if localParams(raw).nonEmpty then localType(raw)
      else types.slot(tpe, sign, Set.empty).signature

    def arguments(args: Ls[Arg], ps: Ls[Param], loc: Opt[Loc]): Ls[Str] =
      if args.exists(_.spread.nonEmpty) then reject(msg"${language.displayName} calls require fixed argument lists", loc)
      if args.length > ps.length then reject(msg"Too many arguments for ${language.displayName} call", loc)
      val padded = OptionalParams.pad(ps, args).getOrElse:
        reject(msg"Missing required argument for ${language.displayName} call", loc)
      ps.lazyZip(padded).map: (p, a) =>
        slot(a.value, input(p.sym.erasedType, p.sign))

    private def construct(cls: BaseTypeSymbol, args: Ls[Arg], loc: Opt[Loc]): Str =
      val params = cls.irClsLikeDefn match
        case S(decl) => classParams(decl)
        case N => cls.defn match
          case S(cd: ClassDef) if Inheritance.isExternal(cd) =>
            (cd.paramsOpt.toList ::: cd.auxParams).flatMap(ps => fixedParams(LoweredParamList.callingConvention(ps)))
          case _ => reject(msg"${language.displayName} cannot construct '${cls.nme}'", loc)
      s"new ${name(cls)}(${arguments(args, params, loc).mkString(", ")})"

    private def operator(op: Str, args: Ls[Arg], loc: Opt[Loc]): Str =
      if args.exists(_.spread.nonEmpty) then reject(msg"Operators require fixed arguments", loc)
      def number(x: Path): Str = slot(x, "Number")
      def double(x: Path): Str = x match
        case _ if javaType(x) == "Integer" || javaType(x) == "Double" => result(x)
        case _ if numeric(javaType(x)) && !scalaOutput => s"((double) (${result(x)}))"
        case _ => s"${number(x)}.doubleValue()"
      (op, args.map(_.value)) match
        case ("!", x :: Nil) => s"(!${slot(x, "Boolean")})"
        case ("+", x :: Nil) => number(x)
        case ("-", x :: Nil) => s"MlsRuntime.subtract(0, ${number(x)})"
        case ("+", x :: y :: Nil) => s"MlsRuntime.add(${result(x)}, ${result(y)})"
        case ("===", x :: y :: Nil) => s"MlsRuntime.same(${result(x)}, ${result(y)})"
        case ("!==", x :: y :: Nil) => s"(!MlsRuntime.same(${result(x)}, ${result(y)}))"
        case ("-" | "*" | "/" | "%", x :: y :: Nil) =>
          val method = op match
            case "-" => "subtract"
            case "*" => "multiply"
            case "/" => "divide"
            case _ => "remainder"
          s"MlsRuntime.$method(${number(x)}, ${number(y)})"
        case ("<" | ">" | "<=" | ">=", x :: y :: Nil) =>
          s"(${double(x)} $op ${double(y)})"
        case _ => reject(msg"The ${language.displayName} backend does not support the operator '$op' here", loc)

    private def array(values: Str): Str =
      if scalaOutput then s"Array[Any]($values)" else s"new Object[]{$values}"

    private def tuple(path: Path): Str = slot(path, "MlsRuntime.Tuple")
    private def index(path: Path): Str = slot(path, "Integer")

    private def call(fun: Path, argss: NELs[Ls[Arg]], loc: Opt[Loc]): Str = fun match
      case Value.SimpleRef(op: BuiltinSymbol) => operator(op.nme, argss.flatten, loc)
      // Lowering pads constructor argument lists before capturing their operands.
      case _ if fun.classSymbol.nonEmpty => construct(fun.classSymbol.get, argss.flatten, loc)
      case _ if fun.targetSymbol.contains(State.tupleGetSymbol) =>
        argss.flatten match
          case Arg(N, t) :: Arg(N, i) :: Nil => s"${tuple(t)}.get(${index(i)})"
          case _ => reject(msg"Invalid tuple read", loc)
      case _ => fun.targetSymbol match
        case S(sym: TermSymbol) if sym.k == syntax.Fun =>
          val erase = rawCall(fun, sym, argss)
          val callee = fun match
            case _: SuperSelect => "super." + member(sym)
            case Select(q, _) => access(sym, S(q), erase)
            case _ => access(sym, N, erase)
          // Pad each list before flattening. In f()(42) the second argument
          // must never fill an omitted optional slot in the first list.
          val lists = physical(sym)
          if lists.length != argss.length then reject(msg"${language.displayName} requires a fully applied method", loc)
          val values = lists.lazyZip(argss).map((ps, args) => arguments(args, fixedParams(ps), loc))
          // Scala host methods, including extensions, expose the original
          // argument lists. JVM calls use their flattened bytecode signature.
          if scalaOutput && sym.defn.exists(Inheritance.isExternal) then
            callee + values.iterator.map(_.mkString("(", ", ", ")")).mkString
          else s"$callee(${values.iterator.flatten.mkString(", ")})"
        case _ =>
          if argss.tail.nonEmpty then reject(msg"${language.displayName} function values accept a single argument list", loc)
          val values = argss.head.iterator.map(operand).mkString(", ")
          s"${slot(fun, "MlsRuntime.Fn")}.apply(${array(values)})"

    private def result(r: Result): Str = r match
      case Value.Lit(lit) => literal(lit)
      case Value.SimpleRef(v: LocalVarSymbol) => variable(v)
      case Value.This(sym: InnerSymbol) => self(sym)
      case Value.MemberRef(_, sym: ModuleOrObjectSymbol) => self(sym)
      case Value.MemberRef(bms, sym: TermSymbol) =>
        if sym.owner.isEmpty && sym.k != syntax.Fun then variable(bms)
        else read(sym, N)
      case sel: Select => sel match
        case MachineNumValueRead(tpe, q) =>
          val v = slot(q, "Number")
          tpe match
            case MachineNumType.Float32 | MachineNumType.Float64 => s"$v.doubleValue()"
            case _ => s"Math.toIntExact($v.longValue())"
        case _ => sel.symbol match
          case S(obj: ModuleOrObjectSymbol) => self(obj)
          case S(sym: TermSymbol) => read(sym, S(sel.qual))
          case _ => reject(msg"${language.displayName} requires a resolved member for '${sel.name.name}'", sel.toLoc)
      case DynSelect(q, i, DynSelectKind.ArrayIdx) => s"${tuple(q)}.get(${index(i)})"
      case Call(fun, argss) => call(fun, argss, r.toLoc)
      case Instantiate(_, cls, argss) =>
        cls.classSymbol match
          case S(sym) => construct(sym, argss.flatten, r.toLoc)
          case _ => reject(msg"${language.displayName} requires a statically known constructor", r.toLoc)
      case Cast(value, target, _) => slot(value, types.raw(S(target)))
      case Tuple(mut, elems) =>
        s"new MlsRuntime.Tuple($mut, ${array(elems.iterator.map(operand).mkString(", "))})"
      case _: Record => reject(msg"Records are not supported by the ${language.displayName} backend", r.toLoc)
      case _: Lambda => reject(msg"${language.displayName} requires lifted functions", r.toLoc)
      case _ => reject(msg"The ${language.displayName} backend cannot translate this expression", r.toLoc)

    private def test(value: Str, pat: Case): Str = pat match
      case Case.Lit(lit) => s"MlsRuntime.same($value, ${literal(lit)})"
      case Case.Cls(cls, path) =>
        val t = types.nominal(cls).getOrElse(reject(msg"${language.displayName} cannot test for '${cls.nme}'", path.toLoc))
        if scalaOutput then s"$value.isInstanceOf[${typeName(t)}]" else s"$value instanceof $t"
      case Case.Tup(n, inf) =>
        val cmp = if inf then ">=" else "=="
        if scalaOutput then s"$value.isInstanceOf[MlsRuntime.Tuple] && $value.asInstanceOf[MlsRuntime.Tuple].length $cmp $n"
        else s"$value instanceof MlsRuntime.Tuple && ((MlsRuntime.Tuple) $value).length() $cmp $n"
      case Case.Field(id, _) => reject(msg"${language.displayName} cannot test for the field '${id.name}'", id.toLoc)

    private def define(d: Defn): Unit = d match
      case ValDefn(sym, binding, rhs) =>
        val lhs = if sym.owner.nonEmpty then access(sym, N, erase = Set.empty) else variable(binding)
        line(s"$lhs = ${slot(rhs, types.raw(sym.erasedType))};")
      case ClsLikeDefn(companion = S(mod)) if isStandaloneModule(mod) => block(mod.ctor)
      case c: ClsLikeDefn if c.isSingleton => line(s"${name(c.sym)} = new ${name(c.isym)}();")
      case c: ClsLikeDefn if exports.contains(c.isym) => ()
      case f: FunDefn if exports.contains(f.dSym) => ()
      case _ => reject(msg"${language.displayName} requires lifted declarations", d.sym.toLoc)

    private val exits = mutable.Set.empty[LabelSymbol]

    /** Whether the emitted statements can complete normally. MIR's isAbortive
      * conservatively assumes every label has a break. javac rejects even an
      * unreachable throw after a tail-call loop with no exit. */
    def block(b: Block): Bool = b match
      case End(_) => true
      case Unreachable(_) =>
        line("""throw new AssertionError("Unreachable");""")
        false
      case Return(r) =>
        // A return of type T needs an unchecked cast to T. A raw Box already
        // converts to Box<T> at the return boundary.
        val target = if scalaOutput || ret.raw == "Object" then ret.signature else ret.raw
        line(s"return ${slot(r, target)};")
        false
      case Throw(r, _) =>
        line(s"throw MlsRuntime.error(${result(r)});")
        false
      case Break(label) =>
        exits += label
        if scalaOutput then line(s"scala.util.boundary.break(())(using ${local(label)})")
        else line(s"break ${local(label)};")
        false
      case Continue(label) =>
        if scalaOutput then line(s"scala.util.boundary.break(())(using ${local(label)}$$next)")
        else line(s"continue ${local(label)};")
        false
      case Begin(sub, rest) =>
        block(sub) && block(rest)
      case Scoped(syms, body) =>
        syms.toVector.sortBy(_.uid).foreach: sym =>
          if !exports.contains(sym) && body.freeVars(sym) then
            val tpe = sym match
              case v: LocalVarSymbol => types.raw(v.erasedType)
              case _ => "Object"
            if scalaOutput then line(s"var ${declaration(local(sym), localType(tpe))} = null")
            else line(s"$tpe ${local(sym)} = null;")
        block(body)
      case Label(label, loop, body, rest) =>
        val id = local(label)
        val fallsThrough = if scalaOutput then
          def boundary(name: Str)(emit: => Bool): Bool =
            line(s"scala.util.boundary[Unit] { $name ?=>")
            indented(emit)
          boundary(id):
            if !loop then block(body)
            else section("while true do"):
              boundary(id + "$next"):
                val completes = block(body)
                if completes then line(s"scala.util.boundary.break(())(using $id)")
                completes
        else section(id + (if loop then ": while (true)" else ":")):
          val completes = block(body)
          if loop && completes then line("break;")
          completes
        if exits.remove(label) || fallsThrough then block(rest)
        else
          // A Scala while expression returns Unit even when every exit
          // returns from the enclosing method or jumps to another label.
          if scalaOutput && loop then line("""throw new AssertionError("Unreachable")""")
          false
      case TryBlock(sub, fin, rest) =>
        val completes = section("try")(block(sub))
        val finishes = section("finally")(block(fin))
        completes && finishes && block(rest)
      case Match(scrut, arms, dflt, rest) =>
        val value = fresh("match")
        if scalaOutput then line(s"val $value: Any = ${result(scrut)}")
        else line(s"Object $value = ${result(scrut)};")
        var completes = false
        var prefix = ""
        arms.foreach: (pat, branch) =>
          val condition = test(value, pat)
          val head = if scalaOutput then s"${prefix}if $condition then" else s"${prefix}if ($condition)"
          if section(head)(block(branch)) then completes = true
          prefix = "else "
        val otherwise = dflt.forall(d => if arms.isEmpty then block(d) else section("else")(block(d)))
        (completes || otherwise) && block(rest)
      case Assign(NoSymbol, call: Call, rest) if hostCall(call) =>
        // JVM procedures return void and cannot be passed to discard.
        line(s"${result(call)};")
        block(rest)
      case Assign(NoSymbol, rhs, rest) =>
        line(s"MlsRuntime.discard(${result(rhs)});")
        block(rest)
      case Assign(v: LocalVarSymbol, rhs, rest) =>
        line(s"${variable(v)} = ${slot(rhs, types.raw(v.erasedType))};")
        block(rest)
      case a @ AssignField(lhs, id, rhs, rest) =>
        a.symbol match
          case S(f: TermSymbol) =>
            val base = pathType(lhs)
            val sign = types.fieldSignature(f)
            val decl = types.slot(f.erasedType, sign, ownerParams(f))
            val erase = if eraseWrite(decl, base, rhs) then decl.parameters.toSet else Set.empty[VarSymbol]
            val tpe = if scalaOutput && erase.isEmpty then types.member(f, base).signature
              else input(f.erasedType, sign)
            line(s"${access(f, S(lhs), erase)} = ${slot(rhs, tpe)};")
          case _ => reject(msg"${language.displayName} requires a resolved field for '${id.name}'", id.toLoc)
        block(rest)
      case AssignDynField(q, i, DynSelectKind.ArrayIdx, rhs, rest) =>
        line(s"${tuple(q)}.set(${index(i)}, ${result(rhs)});")
        block(rest)
      case AssignDynField(_, _, _, rhs, _) => reject(msg"${language.displayName} requires a static member or tuple index", rhs.toLoc)
      case Define(d, rest) =>
        define(d)
        block(rest)
