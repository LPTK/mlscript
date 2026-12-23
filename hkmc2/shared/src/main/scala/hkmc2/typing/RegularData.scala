package hkmc2
package typing
package logicsub

import scala.collection.mutable
import hkmc2.utils.*, shorthands.*
import semantics.*
import utils.*

/** One regular upper view per class in a component. The input and output
  * of each parameter have separate variables. Every stored result leading
  * back into the component must lie inside its destination's intervals. */
private[logicsub] final class RegularViews(
  val slots: Map[NominalTag, Ls[Wildcard]], val bounds: Ls[SubOr]
)

/** A closed system of receiver intervals shared by the declarations of a
  * recursive component. Its variables are placeholders with no state in
  * the inference environment of any particular use. */
private[logicsub] final class RegularScheme(template: RegularViews)(using Elaborator.State):
  /** Allocate all receivers together so a cycle back to any member of
    * the component returns to the very same endpoints. */
  def instantiate(level: Int): RegularViews =
    object Rename extends VariableMap(polarized = false):
      private val fresh = mutable.HashMap.empty[InfVarSymbol, InfVar]
      protected def variable(v: InfVar, pol: Bool): Type =
        fresh.getOrElseUpdate(v.sym, InfVar(level, InfVarSymbol(InstSymbol(v.sym), v.sym.hint), false))
    val slots = template.slots.iterator.map: (tag, args) =>
      tag -> args.map(w => Wildcard(Rename.apply(false)(w.in), Rename.apply(true)(w.out)))
    .toMap
    new RegularViews(slots, template.bounds.map(Rename.apply))

/** Compile the stored signatures of generic data types into finite systems
  * of bounds. A declaration can refer to itself under a larger argument,
  * e.g. Step[A] can store () -> Step[Array[A]]. Reading through such a cycle
  * with concrete substitutions would introduce infinitely many type atoms.
  * The scheme records the closure requirements once, before any incoming
  * argument is known. */
private[logicsub] final class RegularData(prim: PrimCtx)(using Elaborator.State):
  private val schemes = mutable.HashMap.empty[NominalTag, Opt[RegularScheme]]

  private final class Node(val slots: Ls[Wildcard], val edges: Ls[(NominalTag, Ls[TypeArg])])

  private def node(tag: NominalTag)(using ctx: InfCtx): Node =
    val definition = tag.definition.get
    val slots = definition.tparams.map: p =>
      def variable() = InfVar(1, InfVarSymbol(p.sym, ""), false)
      Wildcard(variable(), variable())
    val edges = List.newBuilder[(NominalTag, Ls[TypeArg])]
    // The same argument can occur on both sides of an invariant slot.
    // Follow each polarity once, including the bodies of transparent aliases.
    object Scan extends TypeTraverser:
      private val seen = mutable.HashSet.empty[(Bool, Identity[Type])]
      override def apply(pol: Bool)(t: Type): Unit =
        if seen.add(pol -> Identity(t)) then t.toBasic match
          case AliasName(name) => apply(pol)(name.body)
          case _ => super.apply(pol)(t)
      override protected def visitInstance(pol: Bool, instance: ClassLikeType): Unit =
        instance.sym match
          // Parameterless classes can connect two parameterized ones.
          // Their stored signatures can also introduce a constant argument.
          case dest: NominalTag if pol && dest.definition.isDefined =>
            edges += dest -> instance.args
          case _ => ()
        super.visitInstance(pol, instance)
      def field(f: FieldType): Unit =
        apply(true)(f.read)
        f.write.foreach(apply(false))
    tag.parent.foreach: parent =>
      if parent.definition.isDefined then
        val args = tag.argumentsAtParent(slots, parent, checkingHeader = false)
        Scan.apply(true)(ClassLikeType(parent, args, Nil, args.map(_ => false), N))
    definition.body.publicFlds.foreach: td =>
      if !td.tsym.isPrivate then tag.storage(td.tsym, slots).foreach(Scan.field)
    tag.sym.asClsOrMod.flatMap(ctx.receiver).foreach: receiver =>
      receiver.storedGuarantees(slots).foreach(Scan.field)
    new Node(slots, edges.result())

  /** Compute all reachable components together. Imported declarations can
    * first be encountered by structural lookup, without checking their bodies. */
  def prepare(root: NominalTag)(using ctx: InfCtx, cc: CCtx, tl: TL, raise: Raise): Unit =
    if schemes.contains(root) then return
    val nodes = mutable.HashMap.empty[NominalTag, Node]
    object Components extends SccAnalysis[NominalTag]:
      protected def isHandled(tag: NominalTag): Bool = schemes.contains(tag)
      protected def successors(tag: NominalTag) =
        nodes.getOrElseUpdate(tag, node(tag)).edges.iterator.map(_._1)
      protected def handleScc(members: Ls[NominalTag], sccId: Int): Unit =
        // Unwrapping a finite nesting of the same container can revisit
        // a projection without re-expanding a recursive signature.
        val cyclic = members.tail.nonEmpty || nodes(members.head).edges.exists(_._1 === members.head)
        val scheme = if cyclic && members.exists(tag => nodes(tag).slots.nonEmpty) then
          S(close(members, nodes))
        else N
        members.foreach(schemes(_) = scheme)
    Components.query(root)

  def scheme(tag: NominalTag)(using InfCtx, CCtx, TL, Raise): Opt[RegularScheme] =
    prepare(tag)
    schemes(tag)

  // Every edge goes to a preallocated interval. Reading D[T] in a
  // signature contributes T.out <: D.out and D.in <: T.in. These are
  // bounds on the template's own endpoints, so closure can propagate
  // across classes without projecting another nominal field. In particular
  // the variables must survive even if their least solution here is empty.
  private def close(members: Ls[NominalTag], nodes: collection.Map[NominalTag, Node])
      (using ctx: InfCtx, cc: CCtx, tl: TL, raise: Raise): RegularScheme =
    val slots = members.iterator.filter(tag => nodes(tag).slots.nonEmpty).map(tag => tag -> nodes(tag).slots).toMap
    val local = new InfCtx(N, mutable.HashMap.empty, Bot, Vector.single(new ConstraintScope))(
      using mutable.HashMap.empty, prim, ctx.ctx, ctx.cfg)
    val closure = cc.annotation(cc.origin)
    members.iterator.flatMap(tag => nodes(tag).edges).foreach: (tag, args) =>
      slots.get(tag).foreach: target =>
        RegularData.include(args, target)(c => local.constrain(c)(using closure, tl, raise))
    // Preserve declaration order and the identity of the slot variables.
    // The only flexible variables in this computation are the endpoints.
    val bounds = List.newBuilder[SubOr]
    def collect(endpoint: Type): Unit = endpoint match
      case v: InfVar =>
        local.varSt.remove(v.sym).foreach: state =>
          state.lowerBounds.foreach(lb => bounds += SubOr(lb, v, N))
          bounds ++= state.upperBounds.iterator
      case _ => lastWords("Expected a variable for each receiver endpoint")
    members.foreach: tag =>
      nodes(tag).slots.foreach: slot =>
        collect(slot.in)
        collect(slot.out)
    assert(local.varSt.isEmpty)
    new RegularScheme(new RegularViews(slots, bounds.result()))

private[logicsub] object RegularData:
  /** Place an incoming application inside its representative, including
    * erased trailing arguments. All writes must work on every receiver. */
  def include(args: Ls[TypeArg], target: Ls[Wildcard])(emit: SubOr => Unit): Unit =
    require(args.lengthCompare(target.length) <= 0)
    args.padTo(target.length, Wildcard.empty).lazyZip(target).foreach: (arg, slot) =>
      if arg.posPart != Bot && arg.posPart != slot.out then emit(SubOr(arg.posPart, slot.out, N))
      if arg.negPart != Top && arg.negPart != slot.in then emit(SubOr(slot.in, arg.negPart, N))

/** Identify a stored read independently of the receiver's evolving
  * arguments. A strict requirement keeps its declaration's label object.
  * Computed reads carry their own symbol through field intersections. */
private[logicsub] final case class DataProjection(
  ctx: InfCtx, tag: NominalTag, site: Symbol | Identity[FieldLabel]
)

private[logicsub] final case class ProjectionPath(
  active: Map[DataProjection, Ls[TypeArg]],
  opened: Map[(InfCtx, RegularScheme), RegularViews]
)

private[logicsub] object ProjectionPath:
  val empty = ProjectionPath(Map.empty, Map.empty)

/** Collect the projections of a single record comparison. Only ancestors
  * can trigger an approximation. Sibling lookups see the same incoming
  * path and comparisons in another branch cannot extend it. */
private[logicsub] final class RecordProjections(using ctx: KCtx, cc: CCtx, tl: TL, raise: Raise):
  private var path = cc.projections
  private lazy val widened = mutable.HashMap.empty[Identity[ClassLikeType], ClassLikeType]

  def receiver(source: ClassLikeType, label: FieldLabel, field: FieldType, emit: SubOr => Unit): ClassLikeType =
    (ctx, source.sym) match
      case (call: InfCtx, tag: NominalTag) if tag.definition.exists(_.tparams.nonEmpty) =>
        val site = field match
          case Readable(site = S(sym)) => sym
          case _ => Identity(label)
        val key = DataProjection(call, tag, site)
        cc.projections.active.get(key) match
          case N =>
            path = path.copy(active = path.active.updated(key, source.args))
            source
          case S(args) if args === source.args => source
          case S(_) => widened.getOrElseUpdate(Identity(source), approximate(key, source, emit))
      case _ => source

  // A single source can meet several field requirements on this row.
  // Its widened arguments and their incoming bounds are common to them.
  private def approximate(key: DataProjection, source: ClassLikeType, emit: SubOr => Unit): ClassLikeType =
    ctx.prim.approximants.scheme(key.tag)(using key.ctx, cc, tl, raise) match
      case N => source
      case S(scheme) =>
        val component = key.ctx -> scheme
        val instance = path.opened.getOrElse(component, {
          val views = cc.cache.approximants.getOrElseUpdate(key, scheme.instantiate(key.ctx.lvl))
          path = path.copy(opened = path.opened.updated(component, views))
          // Install the component once on this path, under the same
          // emptiness guards as the read that requires it.
          views.bounds.foreach(emit)
          views
        })
        val slots = instance.slots(key.tag)
        // Each incoming application must satisfy the interval, even
        // when its successor comparison is already in the visit cache.
        RegularData.include(source.args, slots)(emit)
        source.copy(args = slots, congr = slots.map(_ => false))

  def check(obligations: Ls[SubOr]): Unit =
    val nested = cc.withProjections(path)
    obligations.foreach(c => ctx.constrain(c)(using nested, tl, raise))
