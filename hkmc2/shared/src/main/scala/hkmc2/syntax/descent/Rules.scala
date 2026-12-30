package hkmc2
package syntax
package descent

import hkmc2.utils.*, shorthands.*
import semantics.Elaborator.State
import Parser.{LTL, TokLoc}
import scala.collection.mutable

/** A terminal tests a lexer token. Word terminals can require adjacency.
  * A group consumes one balanced token and parses its contents as a fresh list. */
enum Terminal:
  case Word(text: Str)
  case Suffix(text: Str, finalOnly: Bool)
  case BeforeName(text: Str)
  case Group(bracket: BracketKind)
  case Name, Literal, Operator, Selection, Period, Spread, Quote

object Terminal:
  def of(token: Stroken): Opt[Terminal] = token match
    // The shared keyword table leaves ! available as a symbolic operator.
    // Reserve it here so a pending clause can consume it after a result.
    case IDENT(name, _) if name == "!" || Keyword.all.contains(name) => N
    case IDENT(_, true) => S(Operator)
    case IDENT(_, false) | ESC_IDENT(_) => S(Name)
    case LITVAL(_) => S(Literal)
    case SELECT(_, false) => S(Selection)
    case BRACKETS(k, _) => S(Group(k))
    case PERIOD => S(Period)
    case SUSPENSION(_) => S(Spread)
    case QUOTE => S(Quote)
    case _ => N

/** A reference names the grammar for one operand and its minimum binding power.
  * An optional keyword and its operand form a single optional path. */
final case class Step(marker: Opt[Str], optional: Bool, kind: Kind, power: Int):
  def accepts(t: Stroken): Bool = t match
    case IDENT(s, _) => marker.contains(s)
    case _ => false

/** A production ends when its list of references runs out. Sharing this
  * immutable value lets several introducers have exactly the same syntax. */
final class Tail(val steps: Vector[Step]):
  private def add(marker: Opt[Str], optional: Bool, kind: Kind, power: Int): Tail =
    new Tail(steps :+ Step(marker, optional, kind, power))

  def ref(kind: Kind, power: Int): Tail = add(N, false, kind, power)
  def opt(kind: Kind, power: Int): Tail = add(N, true, kind, power)
  def need(word: Str, kind: Kind, power: Int): Tail = add(S(word), false, kind, power)
  def maybe(word: Str, kind: Kind, power: Int): Tail = add(S(word), true, kind, power)

/** Every production consumes its terminal before entering a reference. Left
  * recursion lives exclusively in the continuation table and consumes its
  * terminal before the next iteration, even if every operand is optional. */
final case class Production(terminal: Terminal, left: Int, inside: Opt[Kind], tail: Tail, build: Action, resume: Opt[Kind]):
  def after(current: Kind): Kind = resume.getOrElse(current)
  def size: Int = tail.steps.length
  def step(index: Int): Step = tail.steps(index)
  def leftPower(t: Stroken): Int = (terminal, t) match
    case (Terminal.Operator, IDENT(name, _)) => Parser.opPrec(name)._1
    case _ => left
  def rightPower(t: Stroken, step: Step): Int = (terminal, t) match
    case (Terminal.Operator, IDENT(name, _)) => Parser.opPrec(name)._2
    case _ => step.power

/** The two halves of one Pratt rule. A derived kind can add choices to a
  * more general one without copying its tables or expanding recursive references. */
final class Kind(val name: Str, val parent: Opt[Kind], val adjacent: Bool):
  private val starts = mutable.LinkedHashMap.empty[Terminal, Production]
  private val extensions = mutable.LinkedHashMap.empty[Terminal, Production]

  def prefixes: Iterator[Production] = starts.valuesIterator
  def continuations: Iterator[Production] = extensions.valuesIterator

  private def insert(entry: Production): Unit =
    val table = if entry.left == 0 then starts else extensions
    val key = entry.terminal match
      case Terminal.Suffix(s, _) => Terminal.Word(s)
      case Terminal.BeforeName(s) => Terminal.Word(s)
      case other => other
    require(entry.left >= 0 && !table.contains(key), s"Ambiguous choice in $name for ${entry.terminal}")
    table(key) = entry

  def at(power: Int): Tail = Syntax.end.ref(this, power)

  def prefix(word: Str, tail: Tail, build: Action): Unit =
    insert(Production(Terminal.Word(word), 0, N, tail, build, resume = N))

  def infix(word: Str, left: Int, tail: Tail, build: Action): Unit =
    require(left > 0)
    insert(Production(Terminal.Word(word), left, N, tail, build, resume = N))

  def binary(word: Str, rhs: Kind, build: Action): Unit =
    val keyword = Keyword.all(word)
    infix(word, keyword.assumeLeftPrec, rhs.at(keyword.assumeRightPrec), build)

  def token(terminal: Terminal, left: Int, tail: Tail, build: Action): Unit =
    insert(Production(terminal, left, N, tail, build, resume = N))

  def group(bracket: BracketKind, left: Int, inside: Kind, build: Action): Unit =
    insert(Production(Terminal.Group(bracket), left, S(inside), Syntax.end, build, resume = N))

  /** After the closing bracket only continuations of the supplied kind
    * can extend this operand. An empty kind returns directly to the caller. */
  def delimited(bracket: BracketKind, inside: Kind, resume: Kind, build: Action): Unit =
    insert(Production(Terminal.Group(bracket), 0, S(inside), Syntax.end, build, S(resume)))

  def groupPrefix(bracket: BracketKind, inside: Kind, tail: Tail, build: Action): Unit =
    insert(Production(Terminal.Group(bracket), 0, S(inside), tail, build, resume = N))

  private def find(key: Terminal, prefix: Bool): Opt[Production] =
    val table = if prefix then starts else extensions
    table.get(key).orElse(parent.flatMap(_.find(key, prefix)))

  // A derived grammar can change the generic operator's right operand,
  // but exact spellings such as ::name retain their inherited meaning.
  private def lookup(token: Stroken, prefix: Bool): Opt[Production] =
    val exact = token match
      case IDENT(s, _) => find(Terminal.Word(s), prefix)
      case _ => N
    exact.orElse(Terminal.of(token).flatMap(find(_, prefix)))

  def follows(lhs: Tree, token: TokLoc): Bool =
    !adjacent || lhs.toLoc.exists(_.spanEnd == token._2.spanStart)

  def start(token: Stroken): Opt[Production] = lookup(token, true)
  def next(token: Stroken): Opt[Production] = lookup(token, false)

  private def symbolic: Opt[Production] =
    find(Terminal.Operator, prefix = false)

  /** An attached token and a symbolic operator can share a spelling.
    * Check the full left operand's extent before applying binding powers,
    * so the marker in a union parameter such as Int | Str? wraps the union. */
  def nextAfter(lhs: Tree, input: LTL): Opt[Production] =
    val choice = next(input.head._1)
    choice match
      case S(Production(terminal = Terminal.Suffix(_, finalOnly))) =>
        val atEnd = input.tail match
          case Nil | (NEWLINE | COMMA, _) :: _ => true
          case _ => false
        if (!finalOnly || atEnd) && lhs.toLoc.exists(_.spanEnd == input.head._2.spanStart)
        then choice else symbolic
      case S(Production(terminal = Terminal.BeforeName(_))) =>
        input.tail match
          case (token, loc) :: _ if loc.spanStart == input.head._2.spanEnd &&
              Terminal.of(token).contains(Terminal.Name) => choice
          case _ => symbolic
      case _ => choice

object Syntax:
  val annotationPower: Int = Keyword.maxPrec.get + 1
  def leftPower(word: Str): Int = Keyword.all(word).assumeLeftPrec
  def rightPower(word: Str): Int = Keyword.all(word).assumeRightPrec
  val end = new Tail(Vector.empty)
  val name = Terminal.Name
  val literal = Terminal.Literal
  def beforeName(word: Str): Terminal = Terminal.BeforeName(word)
  def suffix(word: Str, finalOnly: Bool): Terminal = Terminal.Suffix(word, finalOnly)
  val operator = Terminal.Operator
  val selection = Terminal.Selection
  val period = Terminal.Period
  val spread = Terminal.Spread
  val quote = Terminal.Quote

/** Kinds belong to one grammar. Construction order determines diagram order,
  * never the order in which the parser tries alternatives. */
final class Syntax:
  private val definitions = mutable.ArrayBuffer.empty[Kind]
  def kinds: Iterator[Kind] = definitions.iterator

  private def add(name: Str, parent: Opt[Kind], adjacent: Bool): Kind =
    require(!definitions.exists(_.name == name))
    val kind = new Kind(name, parent, adjacent)
    definitions += kind
    kind

  def define(name: Str): Kind = add(name, N, adjacent = false)
  def adjacent(name: Str): Kind = add(name, N, adjacent = true)
  def derive(name: Str, parent: Kind): Kind = add(name, S(parent), parent.adjacent)

/** Reductions have no access to the token cursor. The grammar has already
  * selected and parsed every operand, including any nested lists. */
trait Action:
  def apply(parts: Parts)(using State): Tree

/** Captures for a single invocation of a production. A missing optional
  * clause occupies one slot, keeping the positions of later operands fixed. */
final class Parts(val input: TokLoc, val previous: Opt[Tree], val items: Ls[Tree], size: Int) extends Located:
  def toLoc: Opt[Loc] = S(loc)
  // The tail fixes the number of slots. Store the operand and the marker
  // location directly, leaving unfilled optional slots empty.
  private val trees = new Array[Tree](size)
  private val locations = new Array[Loc](size)
  def put(index: Int, at: TokLoc, tree: Tree): Unit =
    trees(index) = tree
    locations(index) = at._2
  def arg(index: Int): Tree = opt(index).get
  def opt(index: Int): Opt[Tree] = Option(trees(index))
  def marker(index: Int): Loc = locations(index)
  def end: Loc = trees.reverseIterator.flatMap(t => Option(t).flatMap(_.toLoc)).nextOption().getOrElse(loc).right
  def left: Tree = previous.get
  def loc: Loc = input._2
  def token: Stroken = input._1
