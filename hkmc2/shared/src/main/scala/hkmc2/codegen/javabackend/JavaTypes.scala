package hkmc2
package codegen
package javabackend

import hkmc2.utils.*, shorthands.*
import semantics.*, Elaborator.{Ctx, State}

private object JavaNames:
  private val reserved =
    """abstract assert boolean break byte case catch char class const continue default do double else
      enum extends final finally float for goto if implements import instanceof int interface long native
      new package private protected public return short static strictfp super switch synchronized this
      throw throws transient try void volatile while true false null _ var yield record sealed permits
      Object String Boolean Integer Number Float Double Long Math RuntimeException AssertionError
      MlsRuntime java getClass wait notify notifyAll finalize clone hashCode equals toString""".split("\\s+").toSet

  /** Escape a UTF-16 code unit at a time. Reserving '$' for escapes and synthetic
    * names keeps ordinary identifiers readable and prevents collisions. */
  def identifier(name: Str): Str =
    val out = new StringBuilder
    name.foreach: ch =>
      if ch == '_' || ch >= 'a' && ch <= 'z' || ch >= 'A' && ch <= 'Z' ||
          out.nonEmpty && ch >= '0' && ch <= '9' then out += ch
      else out ++= f"$$${ch.toInt}%04x"
    if out.isEmpty || reserved(name) then out += '$'
    out.result()

  def binders(params: Ls[VarSymbol]): Str =
    if params.isEmpty then "" else params.iterator.map(p => identifier(p.nme)).mkString("<", ", ", ">")

/** The JVM erasure used by a body and the Java source type exposed at its boundary.
  * Boxed primitives also represent missing optional arguments and type arguments. */
private final case class JavaType(raw: Str, signature: Str, arguments: Map[VarSymbol, JavaType], parameter: Opt[VarSymbol]):
  def valueType: Str = if raw == "Object" then signature else raw

  // Substitute by binder identity. A shadowing method parameter with the
  // same spelling as a class parameter has a different symbol.
  def through(receiver: JavaType): JavaType = parameter.flatMap(receiver.arguments.get) match
    case S(actual) => actual
    case N if arguments.isEmpty || receiver.arguments.isEmpty => this
    case N =>
      val args = arguments.iterator.map((v, arg) => v -> arg.through(receiver)).toMap
      copy(arguments = args)
private object JavaType:
  val any = plain("Object")
  def plain(name: Str): JavaType = JavaType(name, name, Map.empty, N)
  def parameter(v: VarSymbol): JavaType = JavaType("Object", JavaNames.identifier(v.nme), Map.empty, S(v))

private final class JavaTypes(nameOf: Symbol => Opt[Str])(using ctx: Ctx, state: State):
  private val b = ctx.builtins

  def nominal(sym: Symbol): Opt[Str] =
    if sym == b.Int || sym == b.Int31 || sym == b.Int32 then S("Integer")
    else if sym == b.Num then S("Number")
    else if sym == b.Int64 then S("Long")
    else if sym == b.Float32 then S("Float")
    else if sym == b.Float64 then S("Double")
    else if sym == b.Str then S("String")
    else if sym == b.Bool then S("Boolean")
    else if sym == b.Unit then S("MlsRuntime.Unit")
    else if sym == b.Array then S("MlsRuntime.Tuple")
    else if sym == b.Function then S("MlsRuntime.Fn")
    else nameOf(sym)

  def raw(tpe: Opt[ErasedValueType]): Str = tpe.map(_.canonicalize) match
    case S(ErasedType.AnyRef(_, sym)) => nominal(sym).getOrElse("Object")
    case S(ErasedType.Primitive(prim)) => nominal(prim.sym).get
    case _ => "Object"

  private def signature(term: Term, bound: Set[VarSymbol]): Opt[JavaType] =
    def read(res: TypeResolution, args: Ls[TypeArgumentResolution], seen: Set[TypeResolution],
        expandAlias: Bool): Opt[JavaType] =
      if seen(res) then N
      else res.shapes.toList match
        // Generated and declared classes have the source's generic arity. A built-in such
        // as Array[T] can have a non-generic representation in the Java runtime.
        case TypeShape.Nominal(cls) :: Nil if args.nonEmpty && cls.tparams.length == args.length =>
          nameOf(cls.sym).map: name =>
            val params = args.map:
              case TypeArgumentResolution.Type(arg) => read(arg, Nil, seen + res, expandAlias)
              case _ => N
            val bindings = cls.tparams.lazyZip(params).flatMap((p, arg) => arg.map(p.sym -> _)).toMap
            JavaType(name, name + params.iterator.map(_.fold("?")(_.signature)).mkString("<", ", ", ">"), bindings, N)
        case TypeShape.Nominal(cls) :: Nil => nominal(cls.sym).map(JavaType.plain)
        case TypeShape.Parameter(symbol = v) :: Nil if args.isEmpty && bound(v) =>
          S(JavaType.parameter(v))
        case TypeShape.Reference(base = base) :: Nil => read(base, args, seen + res, expandAlias)
        // Expand one alias per path. Repeatedly substituting a shared alias
        // such as Pair[Previous, Previous] can produce exponentially large headers.
        case TypeShape.Alias(_, S(body)) :: Nil if args.isEmpty && expandAlias =>
          read(body, Nil, seen + res, expandAlias = false)
        case TypeShape.Applied(base, actual) :: Nil if args.isEmpty => read(base, actual, seen + res, expandAlias)
        case _ => N
    term.typeInterpretation.flatMap(read(_, Nil, Set.empty, expandAlias = true))

  /** The Java type of a read through a parameterized receiver. A member whose
    * declared type is a class parameter (e.g. Box[A].value) has the corresponding
    * argument type. Raw receivers expose only the erased member type. */
  def member(sym: TermSymbol, receiver: JavaType): JavaType =
    val tpe = if sym.k == syntax.Fun then sym.declaredResultType else sym.erasedType
    val sign = if sym.k == syntax.Fun then sym.defn.flatMap(_.resultSignature)
      else sym.defn.flatMap(_.sign).orElse(sym.decl.collect { case p: Param => p }.flatMap(_.sign))
    val genericOwner = TypedBackend.fieldOwner(sym).flatMap(_.defn).exists(_.tparams.nonEmpty)
    if genericOwner && receiver.arguments.isEmpty then JavaType.plain(raw(tpe))
    else slot(tpe, sign, receiver.arguments.keySet).through(receiver)

  /** Only retain type parameters bound by this header or its enclosing class. Rewrites
    * may have specialized a slot or lifted it out of the source binder's scope. */
  def slot(tpe: Opt[ErasedValueType], sign: Opt[Term], bound: Set[VarSymbol]): JavaType =
    val erased = raw(tpe)
    sign.flatMap(signature(_, bound)).filter(_.raw == erased).getOrElse(JavaType.plain(erased))

  /** A Java superclass requires concrete arguments. Use its raw name if the source
    * would require a wildcard or if lifting changed its parameter list. */
  def parent(name: Str, base: BaseTypeSymbol, ext: Opt[Term.New], bound: Set[VarSymbol]): Str =
    ext.map(_.cls.withoutCaptures) match
      case S(Term.TyApp(_, args)) if args.nonEmpty && base.defn.exists(_.tparams.length == args.length) =>
        val params = args.flatMap(signature(_, bound).map(_.signature))
        if params.length != args.length || params.exists(_.contains('?')) then name
        else name + params.mkString("<", ", ", ">")
      case _ => name
