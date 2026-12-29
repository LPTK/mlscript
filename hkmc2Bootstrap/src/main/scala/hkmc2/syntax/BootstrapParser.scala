package hkmc2
package syntax

import hkmc2.utils.*, shorthands.*
import hkmc2.Message.MessageContext
import semantics.Elaborator.State
import mlscript.generated.DescentModule.Descent
import Parser.*

/** Select the generated grammar for a complete compilation, including nested imports. */
object BootstrapParser extends Parser.Factory:
  def create(origin: Origin, tokens: LTL, rules: ParseRules, report: Raise)(using State): Parser =
    new BootstrapParser(origin, tokens, rules, report)

/** A compiler parser driven by the JVM code generated from Descent.mls.
  * The grammar reads the original token lists, ParseRules and trees. This class
  * supplies the operations that need parser state or Scala's existential types. */
final class BootstrapParser(origin: Origin, tokens: LTL, val rules: ParseRules, report: Raise)(using State)
    extends Parser(origin, tokens, rules, report, dbg = false):
  private val driver = new Descent(this)
  type Grammar = ParseRule[Tree]
  protected def doPrintDbg(msg: => Str): Unit = ()

  override def rec(tokens: LTL, fallbackLoc: Opt[Loc], description: Str): BootstrapParser =
    new BootstrapParser(origin, tokens, rules, report)

  override def parseRuleImpl[A](prec: Int, rule: ParseRule[A], allowNewlines: Bool): Opt[A] =
    driver.parseRule(prec, rule, allowNewlines)

  override def blockOfImpl(rule: Grammar, annotations: Ls[Tree], allowNewlines: Bool): Ls[Tree] =
    driver.statements(rule, annotations, allowNewlines)

  override def expr(prec: Int, allowNewlines: Bool)(using sourcecode.Line): Tree =
    driver.expr(prec, allowNewlines)

  override def simpleExprImpl(prec: Int, allowNewlines: Bool): Tree =
    driver.primary(prec, allowNewlines)

  override def exprContImpl(acc: Tree, prec: Int, allowNewlines: Bool, gobbleSpaces: Bool): Tree =
    driver.climb(acc, prec, allowNewlines, gobbleSpaces)

  // These cursor operations take implicit tracing arguments at their Scala call sites.
  def current: LTL = cur
  def skipSpaces(): LTL = yeetSpaces
  def advance(): Unit = consume

  private def bracket(input: LTL): BRACKETS = input.head._1 match
    case br: BRACKETS => br
    case _ => lastWords("Expected a bracketed token")

  private def child(input: LTL): BootstrapParser =
    val br = bracket(input)
    rec(bracketContents(br), S(br.innerLoc), br.describe)

  def expected(rule: ParseRule[?], input: LTL): Unit =
    val (found, loc) = input match
      case (token, l) :: _ => token.describe -> S(l)
      case Nil => "end of input" -> lastLoc
    err(msg"Expected ${rule.whatComesAfter} ${rule.mkAfterStr}; found $found instead" -> loc :: Nil)

  // Each alternative hides its own intermediate result type. Keep the rest
  // of the rule and its semantic action together under the same type witness.
  def afterExpr[A](rule: ParseRule[A], lhs: Tree, prec: Int, lines: Bool): Opt[A] =
    val alt = rule.exprAlt.get
    parseRule(prec, alt.rest, lines).map(rest => alt.k(lhs, rest))

  def blockRule[A](rule: ParseRule[A], input: LTL, prec: Int): Opt[A] =
    val alt = rule.blkAlt.get
    val trees = child(input).concludeWith(_.block(allowNewlines = true))
    val tree = locatedBlock(bracket(input), input.head._2, trees)
    blockContinuation(tree, prec, alt.infixes, alt.rest).map(alt.k.tupled)

  def nestedRule[A](rule: ParseRule[A], input: LTL, prec: Int): Opt[A] =
    child(input).concludeWith(_.parseRule(prec, rule, allowNewlines = true))

  def prefixBlock(grammar: Grammar, input: LTL): Tree =
    nestedStatements(input, grammar, Nil, true) match
      case Nil =>
        err(msg"Expected ${grammar.whatComesAfter} ${grammar.mkAfterStr}; found empty block instead" ->
          S(input.head._2) :: Nil)
        errExpr
      case tree :: Nil => tree
      case trees => Tree.Block(trees)

  def annotation(input: LTL): Tree = input match
    case (_, start) :: (IDENT(id, false), end) :: _ =>
      consume
      consume
      annot(new Tree.Ident(id).withLoc(S(start ++ end)))
    case _ => lastWords("Expected an annotation name")

  def loneAnnotation(grammar: Grammar, tree: Tree): Tree =
    err(msg"Expected ${grammar.whatComesAfter} ${grammar.mkAfterStr}" -> tree.toLoc.map(_.right) ::
      msg"found a lone annotation instead" -> tree.toLoc :: Nil)
    errExpr

  def nestedStatements(input: LTL, grammar: Grammar, annotations: Ls[Tree], lines: Bool): Ls[Tree] =
    child(input).concludeWith(_.blockOf(grammar, annotations, lines))

  def keywordStatements(input: LTL, grammar: Grammar, annotations: Ls[Tree], lines: Bool): Ls[Tree] =
    val trees = nestedStatements(input, grammar, Nil, lines)
    if trees.isEmpty then err(
      msg"Expected ${grammar.whatComesAfter} ${grammar.mkAfterStr}; found end of block instead" ->
        S(input.head._2) :: Nil)
    trees.map(annotations.annotate)

  def prefixedStatements(input: LTL, sub: Grammar, grammar: Grammar, annotations: Ls[Tree], lines: Bool): Ls[Tree] =
    val mapped = sub.map(e => afterExpr(grammar, e, 1, lines).getOrElse(errExpr))
    nestedStatements(input, mapped, annotations, lines)

  def operatorBlock(input: LTL): Tree =
    Tree.Block(child(input).concludeWith(_.split)).withLoc(S(input.head._2))

  def typeApplication(lhs: Tree, input: LTL): Tree =
    val loc = input.head._2
    Tree.TyApp(lhs, bracketedBlock(bracket(input))).withLoc(S(lhs.toLoc.fold(loc)(_ ++ loc)))

  def specialAtom(prec: Int, lines: Bool): Tree = super.simpleExprImpl(prec, lines)
  def specialContinuation(lhs: Tree, prec: Int, lines: Bool, spaces: Bool): Tree =
    super.exprContImpl(lhs, prec, lines, spaces)
