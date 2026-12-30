package hkmc2
package syntax
package descent

import hkmc2.utils.*, shorthands.*
import Message.MessageContext
import semantics.Elaborator.State
import Parser.{LTL, TokLoc}
import mlscript.generated.DecentModule.Decent

/** Parse a complete compilation unit using the MLscript rule interpreter.
  * The resulting trees use the calling compilation unit's elaboration state.
  */
object DecentParser extends Parser.Frontend:
  def bangSelectors: Bool = false

  def parse(origin: Origin, tokens: LTL, report: Raise)(using State): Ls[Tree] =
    val context = new Context(report)
    new Decent(context).program(context.layout(tokens))

/** Compiler operations needed by the generated parser. The lexer has already
  * paired each indentation increase with its dedent, exactly like brackets.
  * Keep a single newline between siblings and preserve every comma. */
final class Context(report: Raise)(using State):
  import BracketKind.Indent

  // Work backwards so a line-final ellipsis can enclose the remaining
  // siblings in constant time. Preprocessing each group once also makes
  // probing its first terminal independent of the size of its contents.
  def layout(input: LTL): LTL =
    var result: LTL = Nil
    var newline = Option.empty[TokLoc]
    val end = input.lastOption.map(_._2.right)
    def emit(item: TokLoc): Unit =
      newline.foreach(line => result = line :: result)
      result = item :: result
      newline = N
    input.reverseIterator.foreach:
      case (SPACE | COMMENT(_), _) => ()
      case line @ (NEWLINE, _) => if result.nonEmpty then newline = S(line)
      case (SUSPENSION(true), loc) if newline.isDefined =>
        result = BRACKETS(Indent, result)(newline.get._2.right ++ end) -> (loc.left ++ end) :: Nil
        newline = N
      case (group @ BRACKETS(k, tokens), loc) =>
        val inner = layout(tokens) match
          // Explicit brackets establish their own baseline.
          case (BRACKETS(Indent, nested), _) :: Nil if k != Indent => nested
          case other => other
        if k != Indent || inner.nonEmpty then emit(BRACKETS(k, inner)(group.innerLoc) -> loc)
      // A punctuation suffix forms a single keyword only when it touches
      // the word. The lexer keeps symbolic and alphabetic names separate.
      case word @ (IDENT(text, false), loc) =>
        result match
          case (IDENT(suffix, true), next) :: tail
          if loc.spanEnd == next.spanStart && Keyword.all.contains(text + suffix) =>
            result = IDENT(text + suffix, false) -> (loc ++ next) :: tail
          case _ => emit(word)
      case item => emit(item)
    result

  def contents(group: Stroken): LTL = group match
    case BRACKETS(_, tokens) => tokens
    case _ => lastWords("Expected a grouped token")

  /** A continuation group starts with a term operator. Calls and type
    * arguments have their own brackets. An exact prefix like an annotation
    * wins over a generic symbolic operator at the start of a member list. */
  def continuation(group: Stroken, operators: Kind): LTL = group match
    case BRACKETS(BracketKind.Curly | Indent, input @ ((t, _) :: _)) =>
      operators.next(t) match
        case S(rule) if rule.inside.isEmpty =>
          if rule.terminal == Terminal.Operator && operators.start(t).exists(_.terminal != Terminal.Operator)
          then Nil else input
        case _ => Nil
    case _ => Nil

  def multiple(input: LTL): Bool = input.exists:
    case (NEWLINE | COMMA, _) => true
    case _ => false

  // A separator between extensions starts a fresh arm even when the
  // following terminal (such as a selection) can only be infix.
  def separateLines(input: LTL): LTL = input.map:
    case (NEWLINE, loc) => COMMA -> loc
    case token => token

  def point(): Tree = Tree.SplitPoint()

  /** A single test uses its operand directly. Alternative tests share
    * a reference so elaboration evaluates the operand only once. */
  def split(lhs: Tree, arms: Ls[Tree]): Tree = arms match
    case single :: Nil => single.splitOn(lhs)(using report)
    case _ => Tree.OpSplit(lhs, arms)

  def indented(group: Stroken): LTL = group match
    case BRACKETS(Indent, tokens) => tokens
    case _ => Nil

  // A hanging line continues the enclosing expression, including its
  // pending clauses and binding powers. Splice only the immediate children,
  // so joining all continuations costs linear time across the token tree.
  def join(input: LTL, grammar: Kind, tail: LTL): LTL =
    input.reverseIterator.foldLeft(tail):
      case (all, (NEWLINE, _)) if all.nonEmpty && grammar.next(all.head._1).isDefined => all
      case (all, token) => token :: all

  def finish(rule: Production, parts: Parts): Tree = rule.build(parts)
  def items(): Items = new Items

  private def error(message: Message, loc: Loc): Tree =
    report(ErrorReport(message -> S(loc) :: Nil, source = Diagnostic.Source.Parsing))
    Tree.Error().withLoc(S(loc))

  def expected(what: Str, input: LTL, after: TokLoc): Tree =
    val loc = input match
      case Nil | (NEWLINE, _) :: _ => after._2.right
      case (_, next) :: _ => next
    error(msg"Expected $what after ${after._1.describe}", loc)

  def missingClause(what: Str, input: LTL, parts: Parts): Tree =
    val loc = input.headOption.fold(parts.end)(_._2)
    error(msg"Expected '$what' in ${parts.token.describe} expression", loc)

  def unexpected(input: TokLoc): Tree =
    error(msg"Unexpected ${input._1.describe} at the start of an expression", input._2)

  def expectedArm(input: TokLoc): Tree =
    error(msg"Expected an operator or branch clause here", input._2)

  def weakerArm(input: TokLoc): Tree =
    error(msg"This continuation would bind outside the group. Parenthesize the common operand.", input._2)

  def separated(input: LTL): Unit =
    error(msg"Expected a comma or newline before ${input.head._1.describe}", input.head._2)
    ()
