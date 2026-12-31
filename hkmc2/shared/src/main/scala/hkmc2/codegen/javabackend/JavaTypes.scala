package hkmc2
package codegen
package javabackend

import hkmc2.utils.*, shorthands.*
import semantics.*, Elaborator.{Ctx, State}
import JavaCompiler.typeArgs

private object JavaNames:
  private val reserved =
    """abstract assert boolean break byte case catch char class const continue default do double else
      enum extends final finally float for goto if implements import instanceof int interface long native
      new package private protected public return short static strictfp super switch synchronized this
      throw throws transient try void volatile while true false null _ var yield record sealed permits
      Object String Boolean Integer Number Float Double Long Math RuntimeException AssertionError
      MlsRuntime java getClass wait notify notifyAll finalize clone hashCode equals toString""".split("\\s+").toSet

  private val scalaReserved =
    """abstract case catch class def do else enum export extends false final finally for forSome given
      if implicit import lazy match new null object override package private protected return sealed
      super then this throw trait try true type val var while with yield scala Any Unit Int""".split("\\s+").toSet

  /** Escape a UTF-16 code unit at a time. Reserving '$' for escapes and synthetic
    * names keeps ordinary identifiers readable and prevents collisions. */
  def identifier(name: Str, language: JavaCompiler.Target): Str =
    val out = new StringBuilder
    name.foreach: ch =>
      if ch == '_' || ch >= 'a' && ch <= 'z' || ch >= 'A' && ch <= 'Z' ||
          out.nonEmpty && ch >= '0' && ch <= '9' then out += ch
      else out ++= f"$$${ch.toInt}%04x"
    if out.isEmpty || reserved(name) || language != CompilationTarget.Java && scalaReserved(name) then out += '$'
    out.result()

/** The JVM erasure used by a body and the Java source type exposed at its boundary.
  * Boxed primitives also represent missing optional arguments and type arguments. */
private final case class JavaType(raw: Str, signature: Str, arguments: Map[VarSymbol, JavaType], parameter: Opt[VarSymbol]):
  def valueType: Str = if raw == "Object" then signature else raw

  /** Whether this slot depends on a type parameter, including occurrences
    * inside type arguments. Both T and F[A] erase to Object. Only a bare
    * T can be replaced by looking up its binder in the receiver. */
  def hasParameters: Bool =
    raw == "Object" && signature != raw || arguments.valuesIterator.exists(_.hasParameters)

  // Substitute by binder identity. A shadowing method parameter with the
  // same spelling as a class parameter has a different symbol.
  def through(receiver: JavaType): JavaType =
    parameter.flatMap(receiver.arguments.get).getOrElse(this)
private object JavaType:
  val any = plain("Object")
  val witness = JavaType("Object", "??", Map.empty, N)
  def plain(name: Str): JavaType = JavaType(name, name, Map.empty, N)
  def parameter(v: VarSymbol, language: JavaCompiler.Target): JavaType = JavaType("Object", JavaNames.identifier(v.nme, language), Map.empty, S(v))

private final class JavaTypes(language: JavaCompiler.Target, nameOf: Symbol => Opt[Str], typeName: Str => Str)
    (using ctx: Ctx, state: State):
  private val b = ctx.builtins

  private def kind(v: VarSymbol): TypeKind = v.decl match
    case S(p: TyParam) => p.kind
    case _ => TypeKind.proper

  /** Render the type parameters visible to callers. The variance of a
    * constructor's arguments constrains the constructors it accepts. */
  def binders(vs: Ls[VarSymbol], scope: Set[VarSymbol]): Str =
    def parameter(name: Str, k: TypeKind): Str =
      val domain = language.typeArgs(k.params.iterator.map: p =>
        val variance = p.vce.fold("")(if _ then "+" else "-")
        variance + parameter("_", p.kind))
      def bound(op: Str, t: Opt[Term]): Str =
        t.flatMap(signature(_, scope, JavaType.any, k.arity)).fold(""): b =>
          op + (if k.params.isEmpty then typeName(b.signature) else b.signature)
      name + domain + bound(" >: ", k.lb) + bound(" <: ", k.ub)
    language.typeArgs(vs.iterator.map: v =>
      val id = JavaNames.identifier(v.nme, language)
      if language == CompilationTarget.Java then id else parameter(id, kind(v)))

  // A constructor must accept its whole domain before producing the
  // erasure witness. The unused arguments need only have the right kinds.
  def erased(raw: Str, params: Ls[TyParam]): JavaType =
    val args = language.typeArgs(params.iterator.map(p => argumentName(p.kind, JavaType.witness)))
    JavaType(raw, raw + args, params.iterator.map(_.sym -> JavaType.witness).toMap, N)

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

  // The constructor argument of SeqOps[A, List, List[A]] must remain List.
  // Applying the wildcard fallback for a value type here would yield List[?].
  private def argumentName(kind: TypeKind, arg: JavaType): Str =
    if kind.params.isEmpty then typeName(arg.signature)
    else if arg eq JavaType.witness then
      def domain(k: TypeKind): Str =
        language.typeArgs(k.params.iterator.map(q => "_" + domain(q.kind)))
      domain(kind) + " =>> ??"
    else arg.signature

  private def applied(name: Str, params: Ls[TyParam], bindings: Map[VarSymbol, JavaType]): JavaType =
    val args = language.typeArgs(params.iterator.map: p =>
      bindings.get(p.sym).fold("?")(argumentName(p.kind, _)))
    JavaType(name, name + args, bindings, N)

  private def signature(term: Term, bound: Set[VarSymbol], receiver: JavaType, expectedArity: Int): Opt[JavaType] =
    def argument(arg: TypeArgumentResolution, seen: Set[TypeResolution], expandAlias: Bool, arity: Int): Opt[JavaType] =
      arg match
        case TypeArgumentResolution.Type(node) =>
          read(node, Nil, seen, expandAlias, arity).flatMap: t =>
            // A member such as Node[A].next: Node[Pair[A, A]] can double
            // a compound argument at every selection. Only propagate atoms
            // inside applications. A direct read of A keeps its full type.
            val actual = t.through(receiver)
            // A self reference can also duplicate the entire receiver,
            // as in Node[Pair[Node[A], Node[A]]]. Only reuse it at the root.
            // An abstract F[A] can contain substitutions even though it
            // has no nominal argument map.
            Opt.when((t ne receiver) && (t.parameter.isEmpty || actual.parameter.nonEmpty ||
              (actual eq JavaType.witness) || actual.raw == actual.signature))(actual)
        case _ => N
    def read(res: TypeResolution, args: Ls[TypeArgumentResolution], seen: Set[TypeResolution],
        expandAlias: Bool, arity: Int): Opt[JavaType] =
      if seen(res) then N
      else res.shapes.toList match
        case TypeShape.Reference(base = base) :: Nil => read(base, args, seen + res, expandAlias, arity)
        // Expand one alias per path. Repeatedly substituting a shared alias
        // such as Pair[Previous, Previous] can produce exponentially large headers.
        case TypeShape.Alias(_, S(body)) :: Nil if args.isEmpty && expandAlias =>
          read(body, Nil, seen + res, expandAlias = false, arity = arity)
        case TypeShape.Applied(base, actual) :: Nil if args.isEmpty => read(base, actual, seen + res, expandAlias, arity)
        case TypeShape.Parameter(symbol = v) :: Nil if bound(v) =>
          val params = kind(v).params
          if args.isEmpty && params.sizeIs == arity then S(JavaType.parameter(v, language))
          else if language != CompilationTarget.Java && arity == 0 && args.nonEmpty && args.length == params.length then
            val actuals = params.lazyZip(args).flatMap: (p, arg) =>
              argument(arg, seen + res, expandAlias, p.kind.arity).map(argumentName(p.kind, _))
            Opt.when(actuals.length == params.length):
              val ctor = JavaType.parameter(v, language).through(receiver)
              if ctor eq JavaType.witness then ctor
              else JavaType("Object", ctor.signature + language.typeArgs(actuals.iterator), Map.empty, N)
          else N
        case TypeShape.Nominal(cls) :: Nil if arity != 0 =>
          if args.isEmpty && cls.tparams.sizeIs == arity then nameOf(cls.sym).map(JavaType.plain) else N
        // Generated and declared classes have the source's generic arity. A built-in such
        // as Array[T] can have a non-generic representation in the Java runtime.
        case TypeShape.Nominal(cls) :: Nil if args.nonEmpty && cls.tparams.length == args.length =>
          nameOf(cls.sym).map: name =>
            // A self application, such as List[A] in List[A]'s parent
            // SeqOps[A, List, List[A]], can reuse even a compound element
            // type without expanding it at each link of a selection chain.
            def sameArgument(p: TyParam, a: TypeArgumentResolution): Bool = a.source.withoutCaptures match
              case Term.SimpleRef(v) => v is p.sym
              case _ => false
            if name == receiver.raw && cls.tparams.lazyZip(args).forall(sameArgument) then receiver
            else
              val next = seen + res
              val bindings = cls.tparams.lazyZip(args).flatMap: (p, arg) =>
                argument(arg, next, expandAlias, p.kind.arity).map(p.sym -> _)
              .toMap
              applied(name, cls.tparams, bindings)
        case TypeShape.Nominal(cls) :: Nil => nominal(cls.sym).map(JavaType.plain)
        case _ => N
    term.typeInterpretation.flatMap(read(_, Nil, Set.empty, expandAlias = true, arity = expectedArity))

  // Each direct parent argument is an independent slot. In particular,
  // SeqOps[A, List, List[A]].tail can return the original List[A] even
  // when A is compound, without copying it into a nested member type.
  private def parentType(name: Str, base: BaseTypeSymbol, ext: Opt[Term.New],
      bound: Set[VarSymbol], receiver: JavaType): Opt[JavaType] =
    (ext.map(_.cls.withoutCaptures), base.defn) match
      case (S(Term.TyApp(_, args)), S(cls)) if args.nonEmpty && cls.tparams.length == args.length =>
        val bindings = cls.tparams.lazyZip(args).flatMap: (p, arg) =>
          signature(arg, bound, receiver, p.kind.arity).map(t => p.sym -> t.through(receiver))
        S(applied(name, cls.tparams, bindings.toMap))
      case _ => N

  def parentView(cls: BaseTypeSymbol, receiver: JavaType): Opt[JavaType] =
    cls.irClassHeader.flatMap(_.parent.knownSymbol).flatMap(_.asClsOrMod).flatMap: base =>
      nameOf(base).flatMap(parentType(_, base, cls.defn.flatMap(_.ext), receiver.arguments.keySet, receiver))

  /** The Java type of a read through a parameterized receiver. A member whose
    * declared type is a class parameter (e.g. Box[A].value) has the corresponding
    * argument type. Raw receivers expose only the erased member type. */
  def member(sym: TermSymbol, receiver: JavaType): JavaType =
    val tpe = if sym.k == syntax.Fun then sym.declaredResultType else sym.erasedType
    val genericOwner = TypedBackend.fieldOwner(sym).flatMap(_.defn).exists(_.tparams.nonEmpty)
    if genericOwner && receiver.arguments.isEmpty then JavaType.plain(raw(tpe))
    else
      val sign = if sym.k == syntax.Fun then sym.defn.flatMap(_.resultSignature) else fieldSignature(sym)
      checkedSlot(tpe, sign, receiver.arguments.keySet, receiver).through(receiver)

  def fieldSignature(sym: TermSymbol): Opt[Term] =
    sym.defn.flatMap(_.sign).orElse(sym.decl.collect { case p: Param => p }.flatMap(_.sign))

  /** Only retain type parameters bound by this header or its enclosing class. Rewrites
    * may have specialized a slot or lifted it out of the source binder's scope. */
  def slot(tpe: Opt[ErasedValueType], sign: Opt[Term], bound: Set[VarSymbol]): JavaType =
    checkedSlot(tpe, sign, bound, JavaType.any)

  private def checkedSlot(tpe: Opt[ErasedValueType], sign: Opt[Term], bound: Set[VarSymbol], receiver: JavaType): JavaType =
    val erased = raw(tpe)
    sign.flatMap(signature(_, bound, receiver, 0)).filter(_.raw == erased).getOrElse(JavaType.plain(erased))

  /** A Java superclass requires concrete arguments. Use its raw name if the source
    * would require a wildcard or if lifting changed its parameter list. */
  def parent(name: Str, base: BaseTypeSymbol, ext: Opt[Term.New], bound: Set[VarSymbol]): Str =
    parentType(name, base, ext, bound, JavaType.any) match
      case S(t) if !t.signature.contains('?') => t.signature
      case _ => name
