package hkmc2
package codegen

import hkmc2.utils.*, shorthands.*
import semantics.*, Elaborator.{Ctx, State}

/** MIR conventions for backends that declare storage and call signatures before emitting bodies. */
private[codegen] object TypedBackend:
  def isBottom(r: Result)(using Ctx, State): Bool =
    r.erasedType_!.canonicalize == ErasedType.Nothing

  /** Adapt an operand to a physical slot. A bottom value supplies no representation, even
    * under a cast. Evaluate it once for effects before filling the slot with its default.
    * A literal undefined (including a dead parameter placeholder) has no effects. */
  def adaptToSlot[A](r: Result, loc: Opt[Loc])(emit: => A)(
      cast: (A, Opt[Loc]) => A, unspecified: Opt[A] => A)(using Ctx, State): A =
    if isBottom(r) then unspecified(Opt.when(!r.isUndefined)(emit))
    else cast(emit, r.toLoc.orElse(loc))

  /** Whether `body` belongs to a standalone module, which the backend compiles as a static namespace.
    *
    * Lowering represents a standalone module by a class without members whose companion holds the module's body, the
    * same shape as a class with a companion module. Only the module's definition records whether a source class is its
    * companion; when none is, Lowering creates the class (see `Lowering`). Treating a class with a companion as a
    * namespace would drop the class.
    */
  def isStandaloneModule(body: ClsLikeBody): Bool =
    body.isym.defn.exists(mod => (mod.kind is syntax.Mod) && mod.classCompanion.isEmpty)

  /** Returns the class or object that owns a resolved field or method symbol, when available. */
  def fieldOwner(sym: DefinitionSymbol[?]): Opt[BaseTypeSymbol] = sym match
    case ts: TermSymbol => ts.owner match
      case S(cls: BaseTypeSymbol) => S(cls)
      case _ => N
    case _ => N

  /** Visit statically declared definitions in execution order, including nested module
    * namespaces. Branches, loops and exception regions can contain local definitions. */
  def foreachTopLevel(block: Block)(visit: Defn => Unit): Unit =
    new BlockTraverserShallow:
      override def applyBlock(b: Block): Unit = b match
        case Match(rest = rst) => applySubBlock(rst)
        case Label(rest = rst) => applySubBlock(rst)
        case TryBlock(rest = rst) => applySubBlock(rst)
        case _ => super.applyBlock(b)
      override def applyDefn(defn: Defn): Unit =
        visit(defn)
        defn match
          case ClsLikeDefn(companion = S(body)) if isStandaloneModule(body) => applyBlock(body.ctor)
          case _ => ()
    .applyBlock(block)

  /** Separate the final parent constructor call from the code computing its operands. */
  def splitSuperTail(block: Block)(using State): Opt[Block -> Ls[Arg]] =
    def withRest(block: NonBlockTail, rest: Block): Block = block match
      case Scoped(syms, _) => Scoped(syms, rest)
      case Begin(sub, _) => Begin(sub, rest)
      case TryBlock(sub, finallyDo, _) => TryBlock(sub, finallyDo, rest)
      case Assign(lhs, rhs, _) => Assign(lhs, rhs, rest)
      case af @ AssignField(lhs, nme, rhs, _) => AssignField(lhs, nme, rhs, rest)(af.symbol)
      case AssignDynField(lhs, fld, kind, rhs, _) => AssignDynField(lhs, fld, kind, rhs, rest)
      case Define(defn, _) => Define(defn, rest)
      case Match(scrut, arms, dflt, _) => Match(scrut, arms, dflt, rest)
      case Label(label, loop, body, _) => Label(label, loop, body, rest)

    block match
      case End(_) => N
      case Assign(NoSymbol, Call(Value.SimpleRef(State.superSymbol), argss), _: End) =>
        S(End("") -> argss.flatten)
      case b: NonBlockTail =>
        splitSuperTail(b.rest).map: (prefix, args) =>
          withRest(b, prefix) -> args
      case _ => N

  /** Collects the bindings in `preserved` that `b` defines at its top level. They live in mutable globals, which the
    * module exports, so that importing modules and later worksheet blocks can access them.
    *
    * TODO: replace this structural scan with an explicit "session-visible bindings" set from lowering once that
    * information is available directly in the IR.
    */
  def collectPreservedBindings(
      b: Block,
      preserved: Set[ScopedSymbol],
  ): Set[ScopedSymbol] =
    def restOf(block: Block): Opt[Block] = block match
      case Define(_, rst) => S(rst)
      case Assign(_, _, rst) => S(rst)
      case AssignField(_, _, _, rst) => S(rst)
      case AssignDynField(_, _, _, _, rst) => S(rst)
      case Match(_, _, _, rst) => S(rst)
      case TryBlock(_, _, rst) => S(rst)
      case Label(_, _, _, rst) => S(rst)
      case _ => N

    def recur(block: Block): Set[ScopedSymbol] = block match
      case Scoped(_, body) =>
        recur(body)
      case Begin(sub, rst) =>
        recur(sub) ++ recur(rst)
      case Define(defn: ValDefn, rst) if preserved(defn.sym) =>
        recur(rst) + defn.sym
      case Define(_, rst) =>
        recur(rst)
      case Assign(sym: LocalVarSymbol, _, rst) if preserved(sym) =>
        recur(rst) + sym
      case _: BlockTail =>
        Set.empty
      case block =>
        restOf(block).fold(Set.empty)(recur)

    recur(b)
  end collectPreservedBindings
