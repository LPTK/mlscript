package hkmc2
package codegen
package javabackend

import hkmc2.utils.*, shorthands.*
import semantics.*, Elaborator.{Ctx, State}
import syntax.{Tree, Literal, MachineNum, MachineNumType, Keyword}
import Message.MessageContext
import scala.collection.mutable

/** Generate a Java compilation unit from optimized, explicitly returning MIR.
  * Static declarations must be known before rendering signatures or forward references.
  * Keep Java names local to the emission request, including references to imported symbols. */
private final class JavaBuilder(unit: Str, imported: collection.Map[Symbol, Str],
    reject: (Message, Opt[Loc]) => Nothing)(using ctx: Ctx, state: State):
  import JavaNames.*, TypedBackend.*

  val exports = mutable.HashMap.empty[Symbol, Str]

  // A declaration names an existing JVM symbol. Escaped MLscript identifiers
  // must be a single Java name here, since no generated declaration can rename it.
  private def hostIdentifier(sym: Symbol): Str =
    val id = sym.nme
    if id.isEmpty || id.head.isDigit || !id.forall(c => c.isLetterOrDigit || c == '_' || c == '$') then
      reject(msg"'${sym.nme}' is not a Java identifier", sym.toLoc)
    id

  // Lowering erases declarations. Follow the declaration owners across imports
  // so aliases and opened packages always resolve to the original JVM path.
  private def hostName(cls: InnerSymbol): Str =
    val prefix = cls.asDefnSym.defn.flatMap(_.owner).fold("")(outer => hostName(outer) + ".")
    val suffix = if cls.asObj.isDefined then "$" else ""
    prefix + hostIdentifier(cls) + suffix

  private def lookup(sym: Symbol): Opt[Str] =
    exports.get(sym).orElse(imported.get(sym)).orElse:
      sym match
        case cls: BaseTypeSymbol if cls.defn.exists(Inheritance.isExternal) => S(hostName(cls))
        case _ => N
  private def name(sym: Symbol): Str = lookup(sym).getOrElse:
    reject(msg"The Java backend has no binding for '${sym.nme}'", sym.toLoc)
  private val types = new JavaTypes(lookup)
  private val code = new StringBuilder
  private var depth = 0
  private var serial = 0
  private def fresh(prefix: Str): Str =
    serial += 1
    prefix + "$" + serial
  private def line(text: Str): Unit =
    code ++= "  " * depth ++= text += '\n'
  private def section[A](header: Str)(body: => A): A =
    line(header + " {")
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
    if sym.isPrivate || sym.isExplicitlyPrivate then "private " else "public "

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
          case S(_) => reject(msg"Class companions are not supported by the Java backend", c.sym.toLoc)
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
          section("public static final class " + identifier(c.sym.nme)):
            line(s"static { $unit.$$init(); }")
            mod.publicFields.foreach((_, f) => field(f, true, Set.empty))
            mod.privateFields.foreach(f => field(f, true, Set.empty))
            mod.methods.foreach(m => method(m, true, Set.empty))
            members(name(mod.isym))
        case c: ClsLikeDefn => clazz(c)

    line(s"package ${JavaCompiler.packageName};")
    line("""@SuppressWarnings({"unchecked", "rawtypes"})""")
    section(s"public final class $unit"):
      line(s"private $unit() {}")
      globals.toVector.sortBy(_.uid).foreach:
        case v: LocalVarSymbol => line(s"public static ${types.raw(v.erasedType)} ${identifier(v.nme)};")
        case _ => ()
      members(unit)
      // Static entry points may be called directly by Java. Force dependencies to
      // initialize even when a source import is used only for its side effects.
      line("public static void $init() {}")
      line("public static final Object $result = $entry();")
      section("private static Object $entry()"):
        dependencies.foreach(dep => line(s"$dep.$$init();"))
        val body = new Body(N, JavaType.any)
        if body.block(block) then line("return MlsRuntime.Unit.INSTANCE;")
    code.result()

  private def field(sym: TermSymbol, static: Bool, bound: Set[VarSymbol]): Unit =
    // Java field access selects storage statically. Hiding an inherited field
    // would let a base-typed reader see a different value from a derived reader.
    if sym.defn.exists(Inheritance.isOpen) then
      reject(msg"The Java backend does not support open fields", sym.toLoc)
    val sign = sym.defn.flatMap(_.sign).orElse(sym.decl.collect { case p: Param => p }.flatMap(_.sign))
    val t = types.slot(sym.erasedType, sign, bound)
    line(s"${visibility(sym)}${if static then "static " else ""}${t.signature} ${member(sym)};")

  private def fixedParams(ps: LoweredParamList): Ls[Param] =
    if ps.restParam.nonEmpty then reject(msg"Java methods require fixed parameter lists", ps.toLoc)
    ps.params

  private def classParams(cls: ClsLikeDefn): Ls[Param] =
    (cls.paramsOpt.toList ::: cls.auxParams).flatMap(fixedParams)

  private def clazz(cls: ClsLikeDefn): Unit =
    if cls.methodKeys.nonEmpty then reject(msg"Java requires statically named methods", cls.sym.toLoc)
    val id = identifier(cls.sym.nme)
    val source = cls.isym.defn
    val vars = source.toList.flatMap(_.tparams.map(_.sym))
    val bound = vars.toSet
    val parent = cls.parentPath.map(p => p.classSymbol.getOrElse:
      reject(msg"Java requires a statically known superclass", p.toLoc))
    val ext = parent.fold("")(p => " extends " + types.parent(name(p), p, source.flatMap(_.ext), bound))
    val abstractMethods = source.toList.flatMap(_.body.methods.filter(Inheritance.isAbstract))
    abstractMethods.find(_.k != syntax.Fun).foreach: field =>
      reject(msg"The Java backend does not support abstract fields", field.tsym.toLoc)
    val modifier = if abstractMethods.nonEmpty || Inheritance.hasModifier(cls.annotations, Keyword.`abstract`)
      then "abstract " else ""
    section(s"public static ${modifier}class $id${binders(vars)}$ext"):
      line(s"static { $unit.$$init(); }")
      if cls.isSingleton then line(s"private static $id $$instance;")
      cls.publicFields.foreach((_, f) => field(f, false, bound))
      cls.privateFields.foreach(f => field(f, false, bound))
      val body = new Body(S(cls.isym), JavaType.any)
      val header = body.header(classParams(cls), bound)
      val visibility = source match
        case S(c: ClassDef) if c.privateCtor.nonEmpty => "private"
        case _ if cls.isSingleton => "private"
        case _ => "public"
      section(s"$visibility $id($header)"):
        parent.foreach: p =>
          val (prefix, args) = splitSuperTail(cls.preCtor).getOrElse:
            reject(msg"Java requires a direct parent constructor call", cls.sym.toLoc)
          if !prefix.isEmpty then reject(msg"Java requires simple parent constructor arguments", cls.sym.toLoc)
          val base = p.irClsLikeDefn.getOrElse(reject(msg"Java requires a compiled parent class", cls.sym.toLoc))
          line(s"super(${body.arguments(args, classParams(base), cls.sym.toLoc).mkString(", ")});")
        if parent.isEmpty then body.block(cls.preCtor)
        body.block(cls.ctor)
      abstractMethods.foreach: td =>
        val tparams = td.signatureHeader.typeParamSymbols
        val scope = bound ++ tparams
        val ret = types.slot(td.tsym.declaredResultType, td.resultSignature, scope)
        val args = new Body(S(cls.isym), ret).header(physical(td.tsym).flatMap(fixedParams), scope)
        line(s"public abstract ${genericPrefix(tparams)}${ret.signature} ${member(td.tsym)}($args);")
      cls.methods.foreach(m => method(m, false, bound))

  private def genericPrefix(vs: Ls[VarSymbol]): Str = if vs.isEmpty then "" else binders(vs) + " "

  private def physical(sym: TermSymbol): Ls[LoweredParamList] = sym.irFunDefn match
    case S(f) => f.params
    case N => sym.defn.toList.flatMap(_.physicalParams.map(LoweredParamList.callingConvention))

  private def method(f: FunDefn, static: Bool, enclosing: Set[VarSymbol]): Unit =
    val sym = f.dSym
    if f.generator || f.async then reject(msg"Java does not support generators or async functions", sym.toLoc)
    val tparams = sym.defn.toList.flatMap(_.signatureHeader.typeParamSymbols)
    val bound = enclosing ++ tparams
    val ret = types.slot(sym.declaredResultType, sym.defn.flatMap(_.resultSignature), bound)
    val body = new Body(if static then N else f.owner, ret)
    val args = body.header(f.params.flatMap(fixedParams), bound)
    val mods = visibility(sym) + (if static then "static " else "") + genericPrefix(tparams)
    if sym.defn.exists(Inheritance.hasModifier(_, Keyword.`override`)) then line("@Override")
    section(s"$mods${ret.signature} ${member(sym)}($args)"):
      body.block(f.body)

  /** Java rejects even explicit casts between unrelated final classes. Passing
    * through Object retains the dynamic check in the presence of MIR ascriptions. */
  private def cast(value: Str, tpe: Str): Str =
    if tpe == "Object" then value
    else if value == "this" then s"(($tpe) this)"
    else s"(($tpe) (Object) ($value))"

  private def literal(lit: Literal): Str = lit match
    case Tree.IntLit(n) =>
      if !n.isValidInt then reject(msg"Java integer literals must fit in a signed 32-bit integer", lit.toLoc)
      n.toString
    case Tree.DecLit(n) => n.toDouble.toString
    case Tree.BoolLit(b) => b.toString
    case Tree.StrLit(s) =>
      val escaped = s.iterator.map:
        case '"' => "\\\""
        case '\\' => "\\\\"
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
    private def local(sym: Symbol): Str =
      locals.getOrElseUpdate(sym, fresh(identifier(sym.nme)))

    def header(ps: Ls[Param], bound: Set[VarSymbol]): Str =
      ps.iterator.map: p =>
        val slot = types.slot(p.sym.erasedType, p.sign, bound)
        s"${slot.signature} ${local(p.sym)}"
      .mkString(", ")

    // Only static Java declarations and literals guarantee the expression's
    // type. MIR may infer a narrower type for a call through an erased slot.
    private def hasType(r: Result, tpe: Str): Bool = r match
      case Value.SimpleRef(v: LocalVarSymbol) => types.raw(v.erasedType) == tpe
      case Value.Lit(Tree.IntLit(_)) => tpe == "Integer"
      case Value.Lit(Tree.StrLit(_)) => tpe == "String"
      case Value.Lit(Tree.BoolLit(_)) => tpe == "Boolean"
      case Cast(_, target, _) => types.raw(S(target)) == tpe
      case Call(fun, _) => fun.targetSymbol.exists:
        // A JVM method may erase a more precise Scala result to a supertype.
        case f: TermSymbol if f.k == syntax.Fun && !f.defn.exists(Inheritance.isExternal) =>
          types.raw(f.declaredResultType) == tpe
        case _ => false
      case _ => false

    private def slot(r: Result, tpe: Str): Str =
      adaptToSlot(r, r.toLoc)(result(r))(
        (value, _) => if tpe == "Object" || hasType(r, tpe) then value else cast(value, tpe),
        effect => cast(effect.fold("null")(x => s"MlsRuntime.discard($x)"), tpe))

    private def self(sym: InnerSymbol): Str =
      if receiver.contains(sym) then "this"
      else if sym == ctx.builtins.Unit then "MlsRuntime.Unit.INSTANCE"
      else if sym.asObj.isDefined then
        // Scala emits a singleton class with a static MODULE$ field.
        name(sym) + (if sym.asDefnSym.defn.exists(Inheritance.isExternal) then ".MODULE$" else ".$instance")
      else reject(msg"Java cannot access this enclosing receiver", sym.toLoc)

    private def variable(sym: ScopedSymbol): Str = lookup(sym).getOrElse:
      locals.getOrElse(sym, reject(msg"Java cannot access the local binding '${sym.nme}' here", sym.toLoc))

    private def access(sym: TermSymbol, qual: Opt[Path]): Str =
      fieldOwner(sym) match
        case S(mod: ModuleOrObjectSymbol) if mod.asMod.nonEmpty => name(mod) + "." + member(sym)
        case S(cls) =>
          val base = qual.fold(self(cls))(result)
          cast(base, name(cls)) + "." + member(sym)
        case N if sym.owner.isEmpty => name(sym)
        case N => reject(msg"Java requires a class or module for '${sym.nme}'", sym.toLoc)

    private def read(sym: TermSymbol, qual: Opt[Path]): Str =
      val ref = access(sym, qual)
      if sym.k != syntax.Fun then ref
      else if sym.irFunDefn.exists(_.params.isEmpty) || sym.defn.exists(_.physicalParams.isEmpty) then ref + "()"
      else functionValue(ref, sym)

    private def functionValue(ref: Str, sym: TermSymbol): Str =
      val args = fresh("args")
      val ps = physical(sym) match
        case ps :: Nil => ps
        case _ => reject(msg"Java function values require a single parameter list", sym.toLoc)
      val params = fixedParams(ps)
      val actual = params.iterator.zipWithIndex.map: (p, i) =>
        val v = if p.flags.opt then s"$args.length > $i ? $args[$i] : null" else s"$args[$i]"
        cast(v, types.raw(p.sym.erasedType))
      val check = s"MlsRuntime.checkArity($args, ${ps.paramCountLB}, ${params.size});"
      s"((MlsRuntime.Fn) ($args -> { $check return $ref(${actual.mkString(", ")}); }))"

    private def operand(arg: Arg): Str =
      if arg.spread.nonEmpty then reject(msg"Spread arguments are not supported by the Java backend", arg.value.toLoc)
      result(arg.value)

    def arguments(args: Ls[Arg], ps: Ls[Param], loc: Opt[Loc]): Ls[Str] =
      if args.exists(_.spread.nonEmpty) then reject(msg"Java calls require fixed argument lists", loc)
      if args.length > ps.length then reject(msg"Too many arguments for Java call", loc)
      val padded = OptionalParams.pad(ps, args).getOrElse:
        reject(msg"Missing required argument for Java call", loc)
      ps.lazyZip(padded).map((p, a) => slot(a.value, types.raw(p.sym.erasedType)))

    private def construct(cls: BaseTypeSymbol, args: Ls[Arg], loc: Opt[Loc]): Str =
      val params = cls.irClsLikeDefn match
        case S(decl) => classParams(decl)
        case N => cls.defn match
          case S(cd: ClassDef) if Inheritance.isExternal(cd) =>
            (cd.paramsOpt.toList ::: cd.auxParams).flatMap(ps => fixedParams(LoweredParamList.callingConvention(ps)))
          case _ => reject(msg"Java cannot construct '${cls.nme}'", loc)
      s"new ${name(cls)}(${arguments(args, params, loc).mkString(", ")})"

    private def operator(op: Str, args: Ls[Arg], loc: Opt[Loc]): Str =
      def number(s: Str): Str = cast(s, "Number")
      (op, args.map(operand)) match
        case ("!", x :: Nil) => s"(!${cast(x, "Boolean")})"
        case ("+", x :: Nil) => number(x)
        case ("-", x :: Nil) => s"MlsRuntime.subtract(0, ${number(x)})"
        case ("+", x :: y :: Nil) => s"MlsRuntime.add($x, $y)"
        case ("===", x :: y :: Nil) => s"MlsRuntime.same($x, $y)"
        case ("!==", x :: y :: Nil) => s"(!MlsRuntime.same($x, $y))"
        case ("-" | "*" | "/" | "%", x :: y :: Nil) =>
          val method = op match
            case "-" => "subtract"
            case "*" => "multiply"
            case "/" => "divide"
            case _ => "remainder"
          s"MlsRuntime.$method(${number(x)}, ${number(y)})"
        case ("<" | ">" | "<=" | ">=", x :: y :: Nil) =>
          s"(${number(x)}.doubleValue() $op ${number(y)}.doubleValue())"
        case _ => reject(msg"The Java backend does not support the operator '$op' here", loc)

    private def tuple(path: Path): Str = cast(result(path), "MlsRuntime.Tuple")
    private def index(path: Path): Str = cast(result(path), "Integer")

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
          val callee = fun match
            case _: SuperSelect => "super." + member(sym)
            case Select(q, _) => access(sym, S(q))
            case _ => access(sym, N)
          // Pad each list before flattening. In f()(42) the second argument
          // must never fill an omitted optional slot in the first list.
          val lists = physical(sym)
          if lists.length != argss.length then reject(msg"Java requires a fully applied method", loc)
          val values = lists.lazyZip(argss).flatMap((ps, args) => arguments(args, fixedParams(ps), loc))
          s"$callee(${values.mkString(", ")})"
        case _ =>
          if argss.tail.nonEmpty then reject(msg"Java function values accept a single argument list", loc)
          val values = argss.head.iterator.map(operand).mkString(", ")
          s"${cast(result(fun), "MlsRuntime.Fn")}.apply(new Object[]{$values})"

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
          val v = cast(result(q), "Number")
          tpe match
            case MachineNumType.Float32 | MachineNumType.Float64 => s"$v.doubleValue()"
            case _ => s"Math.toIntExact($v.longValue())"
        case _ => sel.symbol match
          case S(obj: ModuleOrObjectSymbol) => self(obj)
          case S(sym: TermSymbol) => read(sym, S(sel.qual))
          case _ => reject(msg"Java requires a resolved member for '${sel.name.name}'", sel.toLoc)
      case DynSelect(q, i, DynSelectKind.ArrayIdx) => s"${tuple(q)}.get(${index(i)})"
      case Call(fun, argss) => call(fun, argss, r.toLoc)
      case Instantiate(_, cls, argss) =>
        cls.classSymbol match
          case S(sym) => construct(sym, argss.flatten, r.toLoc)
          case _ => reject(msg"Java requires a statically known constructor", r.toLoc)
      case Cast(value, target, _) => slot(value, types.raw(S(target)))
      case Tuple(mut, elems) =>
        s"new MlsRuntime.Tuple($mut, new Object[]{${elems.iterator.map(operand).mkString(", ")}})"
      case _: Record => reject(msg"Records are not supported by the Java backend", r.toLoc)
      case _: Lambda => reject(msg"Java requires lifted functions", r.toLoc)
      case _ => reject(msg"The Java backend cannot translate this expression", r.toLoc)

    private def test(value: Str, pat: Case): Str = pat match
      case Case.Lit(lit) => s"MlsRuntime.same($value, ${literal(lit)})"
      case Case.Cls(cls, path) =>
        val t = types.nominal(cls).getOrElse(reject(msg"Java cannot test for '${cls.nme}'", path.toLoc))
        s"$value instanceof $t"
      case Case.Tup(n, inf) =>
        val cmp = if inf then ">=" else "=="
        s"$value instanceof MlsRuntime.Tuple && ((MlsRuntime.Tuple) $value).length() $cmp $n"
      case Case.Field(id, _) => reject(msg"Java cannot test for the field '${id.name}'", id.toLoc)

    private def define(d: Defn): Unit = d match
      case ValDefn(sym, binding, rhs) =>
        val lhs = if sym.owner.nonEmpty then access(sym, N) else variable(binding)
        line(s"$lhs = ${slot(rhs, types.raw(sym.erasedType))};")
      case ClsLikeDefn(companion = S(mod)) if isStandaloneModule(mod) => block(mod.ctor)
      case c: ClsLikeDefn if c.isSingleton => line(s"${name(c.sym)} = new ${name(c.isym)}();")
      case c: ClsLikeDefn if exports.contains(c.isym) => ()
      case f: FunDefn if exports.contains(f.dSym) => ()
      case _ => reject(msg"Java requires lifted declarations", d.sym.toLoc)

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
        val target = if ret.raw == "Object" then ret.signature else ret.raw
        line(s"return ${slot(r, target)};")
        false
      case Throw(r, _) =>
        line(s"throw MlsRuntime.error(${result(r)});")
        false
      case Break(label) =>
        exits += label
        line(s"break ${local(label)};")
        false
      case Continue(label) =>
        line(s"continue ${local(label)};")
        false
      case Begin(sub, rest) =>
        block(sub) && block(rest)
      case Scoped(syms, body) =>
        syms.toVector.sortBy(_.uid).foreach: sym =>
          if !exports.contains(sym) && body.freeVars(sym) then
            val tpe = sym match
              case v: LocalVarSymbol => types.raw(v.erasedType)
              case _ => "Object"
            line(s"$tpe ${local(sym)} = null;")
        block(body)
      case Label(label, loop, body, rest) =>
        val fallsThrough = section(local(label) + (if loop then ": while (true)" else ":")):
          val completes = block(body)
          if loop && completes then line("break;")
          completes
        (exits.remove(label) || fallsThrough) && block(rest)
      case TryBlock(sub, fin, rest) =>
        val completes = section("try")(block(sub))
        val finishes = section("finally")(block(fin))
        completes && finishes && block(rest)
      case Match(scrut, arms, dflt, rest) =>
        val value = fresh("match")
        line(s"Object $value = ${result(scrut)};")
        var completes = false
        var prefix = ""
        arms.foreach: (pat, branch) =>
          if section(s"${prefix}if (${test(value, pat)})")(block(branch)) then completes = true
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
          case S(f: TermSymbol) => line(s"${access(f, S(lhs))} = ${slot(rhs, types.raw(f.erasedType))};")
          case _ => reject(msg"Java requires a resolved field for '${id.name}'", id.toLoc)
        block(rest)
      case AssignDynField(q, i, DynSelectKind.ArrayIdx, rhs, rest) =>
        line(s"${tuple(q)}.set(${index(i)}, ${result(rhs)});")
        block(rest)
      case AssignDynField(_, _, _, rhs, _) => reject(msg"Java requires a static member or tuple index", rhs.toLoc)
      case Define(d, rest) =>
        define(d)
        block(rest)
