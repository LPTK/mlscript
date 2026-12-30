package hkmc2
package syntax
package descent

import hkmc2.utils.*, shorthands.*
import semantics.Elaborator.State
import Tree.*, BracketKind.*

/** Semantic actions for the MLscript grammar. Keyword singleton types and
  * the implicit elaboration state of blocks and type declarations belong to
  * the compiler API. No action looks ahead or consumes another token. */
object Build:
  private def action(f: State ?=> Parts => Tree): Action = new Action:
    def apply(parts: Parts)(using State): Tree = f(parts)

  private def spelling(p: Parts): Str = p.token match
    case IDENT(s, _) => s
    case ESC_IDENT(s) => s
    case _ => lastWords("Expected a name terminal")

  private def word(p: Parts): Keyword = Keyword.all(spelling(p))
  private def key(k: Keyword, loc: Loc): Keywrd[k.type] = new Keywrd[k.type](k).withLoc(S(loc))
  private def id(p: Parts): Ident = new Ident(spelling(p)).withLoc(S(p.loc))

  val name = action(id)
  val literal = action: p =>
    p.token match
      case LITVAL(lit) => lit.asTree.withLoc(S(p.loc))
      case _ => lastWords("Expected a literal terminal")
  val constant = action: p =>
    val tree = word(p) match
      case Keyword.`true` => BoolLit(true)
      case Keyword.`false` => BoolLit(false)
      case Keyword.`null` => UnitLit(true)
      case Keyword.__ => Under()
      case k => Keywrd[k.type](k)
    tree.withLoc(S(p.loc))

  val group = action: p =>
    p.items match
      case Nil => Unt().withLoc(S(p.loc))
      case single :: Nil => Bra(Round, single).withLoc(S(p.loc))
      case many => Bra(Round, Block(many).withLoc(S(p.loc)))
  val alias = action: p =>
    val symbol = group(p)
    p.opt(0).fold(symbol)(name => Jux(symbol, name))
  val tuple = action(p => Tup(p.items).withLoc(S(p.loc)))
  val block = action: p =>
    p.token match
      case BRACKETS(Indent, _) => Block(p.items)
      case _ => Block(p.items).withLoc(S(p.loc))
  val record = action(p => Bra(Curly, Block(p.items)).withLoc(S(p.loc)))
  val call = action(p => App(p.left, Tup(p.items).withLoc(S(p.loc))))
  val typeApply = action(p => TyApp(p.left, p.items).withLoc(S(p.loc ++ p.left.toLoc)))
  val refinement = action(p => Reft(p.left, Block(p.items).withLoc(S(p.loc))))
  val select = action: p =>
    p.token match
      case SELECT(s, false) => Sel(p.previous.getOrElse(Empty()), new Ident(s).withLoc(S(p.loc)))
      case _ => lastWords("Expected a selection terminal")
  val projection = action: p =>
    p.arg(0) match
      case member: Ident => MemberProj(p.left, member).withLoc(S(p.loc ++ member.toLoc))
      case _ => lastWords("A projection requires an attached member name")
  val access = action: p =>
    p.arg(0) match
      case b: Block => ImportIn(p.left, b)
      case indices @ Tup(index :: Nil) =>
        DynAccess(p.left, Bra(Square, index).withLocOf(indices), false)
      case field => DynAccess(p.left, field, true)

  val unary = action(p => p.opt(0).fold[Tree](id(p))(rhs => PrefixOpApp(id(p), rhs)))
  val operator = action: p =>
    val args = p.arg(0) match
      case Bra(Round, Block(items)) => items
      case single => single :: Nil
    OpApp(p.left, id(p), args)
  val prefix = action: p =>
    word(p) match
      case k: Keyword.Prefix => PrefixApp(key(k, p.loc), p.opt(0).getOrElse(Unt()))
      case _ => lastWords("Expected a prefix keyword")
  val infix = action: p =>
    word(p) match
      case k: Keyword.Infix => InfixApp(p.left, key(k, p.loc), p.arg(0))
      case _ => lastWords("Expected an infix keyword")
  val arrow = action: p =>
    val args = p.left match
      case Bra(Round, Block(items)) => Tup(items)
      case Bra(Round, arg) => Tup(arg :: Nil)
      case Unt() => Tup(Nil)
      case Tup(items) => TyTup(items)
      case arg => Tup(arg :: Nil)
    word(p) match
      case k: Keyword.Infix =>
        val result = p.arg(0)
        val body = if k == Keyword.`->` then p.opt(1).fold(result)(Effectful(_, result)) else result
        InfixApp(args.withLocOf(p.left), key(k, p.loc), body)
      case _ => lastWords("Expected an arrow")
  val arguments = action: p =>
    val args = p.arg(0) match
      case Block(items) => items
      case item => item :: Nil
    App(p.left, Tup(args))
  val optional = action(p => Optional(p.left).withLoc(S(p.loc ++ p.left.toLoc)))
  val optionalType = action: p =>
    val mark = p.loc.spanStart + 1
    val param = Optional(p.left).withLoc(S(p.loc.copy(spanEnd = mark) ++ p.left.toLoc))
    InfixApp(param, key(Keyword.`:`, p.loc.copy(spanStart = mark)), p.arg(0))
  val spread = action: p =>
    val k: Keyword.Ellipsis = if p.token == SUSPENSION(true) then Keyword.`...` else Keyword.`..`
    Spread(key(k, p.loc), p.opt(0))
  val quoted = action(p => Quoted(p.arg(0)).mkLocWith(p))
  val annotation = action: p =>
    p.arg(1) match
      // A lone annotation has no target. Elaborating its arguments as a
      // separate expression would report unrelated call and name errors.
      case error: Tree.Error => error
      case target => Annotated(p.arg(0), target).mkLocWith(p)
  val directive = action(p => Directive(p.arg(0), Tup(Nil)).mkLocWith(p))
  val pun = action: p =>
    p.arg(0) match
      case name: Ident => Pun(word(p) == Keyword.`=`, name).mkLocWith(p)
      case error => error
  val modifier = action: p =>
    word(p) match
      case k: Keyword.Modifier => Modified(key(k, p.loc), p.arg(0))
      case _ => lastWords("Expected a modifier")

  val bounds = action: p =>
    p.opt(1) match
      case S(output) => InOut(p.arg(0), output).mkLocWith(p)
      case N => modifier(p)

  val binding = action: p =>
    word(p) match
      case k: Keyword.LetLike =>
        // With no shared RHS each entry supplies its own binding. Preserve
        // the group for the same scoped desugaring as an indented list.
        val lhs = p.arg(0) match
          case braces @ Bra(Curly, group: Block) if p.opt(1).isEmpty => group.withLocOf(braces)
          case other => other
        LetLike(key(k, p.loc), lhs, p.opt(1), p.opt(2))
      case _ => lastWords("Expected a binding keyword")
  val assignment = action(p => Def(p.left, p.arg(0)))
  val definition = action: p =>
    val kind = word(p) match
      case Keyword.`fun` => Fun
      case Keyword.`val` => ImmutVal
      case Keyword.`using` => Ins
      case _ => lastWords("Expected a term declaration")
    TermDef(kind, p.arg(0), p.opt(1)).mkLocWith(p)
  val declaration = action: p =>
    val kind = word(p) match
      case Keyword.`type` => Als
      case Keyword.`pattern` => Pat
      case Keyword.`class` => Cls
      case Keyword.`module` => Mod
      case Keyword.`object` => Obj
      case Keyword.`trait` => Trt
      case _ => lastWords("Expected a type declaration")
    val rhs = if kind == Als || kind == Pat then p.opt(1) else N
    TypeDef(kind, p.arg(0), rhs).mkLocWith(p)

  // The compiler represents the default as one more arm of the split.
  private def split(p: Parts)(using State): Tree = p.opt(1) match
    case N => p.arg(0)
    case S(body) =>
      val default = PrefixApp(key(Keyword.`else`, p.marker(1)), body)
      p.arg(0) match
        case Block(items) => Block(items.appended(default))
        case single => Block(single :: default :: Nil)

  val conditional = action: p =>
    word(p) match
      case k: Keyword.IfLike => IfLike(key(k, p.loc), split(p))
      case _ => lastWords("Expected a conditional keyword")
  val cases = action(p => Case(key(Keyword.`case`, p.loc), split(p)))
  val assertion = action: p =>
    val failure = p.opt(1).map(t => key(Keyword.`else`, p.marker(1)) -> t)
    Assert(key(Keyword.`assert`, p.loc), p.arg(0), N, failure)
  val regionScope = action(p => Region(p.arg(0), p.arg(1)).mkLocWith(p))
  val handler = action(p => Hndl(p.arg(0), p.arg(1), p.arg(2), p.opt(3)).mkLocWith(p))
  val tryFinally = action(p => TryFinally(p.arg(0), p.arg(1)).mkLocWith(p))
  val construct = action(p => Constructor(p.opt(0).getOrElse(Empty())).mkLocWith(p))
  val instantiate = action: p =>
    LexicalNew(S(p.arg(0)), p.opt(1).collect { case b: Block => b }).mkLocWith(p)
  val outerScope = action(p => Outer(p.opt(0)).mkLocWith(p))
  val opened = action(p => Open(p.arg(0)).mkLocWith(p))
  val dynamic = action(p => Jux(key(Keyword.`dyn`, p.loc), p.arg(0)))

/** Collect the siblings of a block in source order. A group in the head
  * position of a declaration shares its introducer across all its entries.
  * Expand groups inside out so stacked modifiers apply to every entry. */
final class Items(using State):
  private val siblings = List.newBuilder[Tree]

  private def definitions(entries: Ls[Tree], make: (Tree, Opt[Tree]) => Tree): Unit =
    entries.foreach:
      case d @ Def(lhs, rhs) => siblings += make(lhs, S(rhs)).withLocOf(d)
      case head => siblings += make(head, N).withLocOf(head)

  def add(tree: Tree): Unit = tree match
    case TermDef(k, Block(entries), N) => definitions(entries, TermDef(k, _, _))
    case TypeDef(k, Block(entries), N) => definitions(entries, TypeDef(k, _, _))
    case PrefixApp(kw @ Keywrd(Keyword.`import`), Block(entries)) =>
      entries.foreach(t => siblings += PrefixApp(kw, t).withLocOf(t))
    case Modified(kw, Block(entries)) => entries.foreach(t => siblings += Modified(kw, t))
    case _ => siblings += tree

  def result(): Ls[Tree] = siblings.result()
