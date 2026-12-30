package hkmc2
package syntax

import hkmc2.utils.*, shorthands.*
import hkmc2.Message.MessageContext
import semantics.Elaborator.State
import Parser.*

/** The operations of the Scala parser exposed to the generated Descent example.
  * Nested groups call the driver's recursive parser through `rec`. */
abstract class BootstrapContext(origin: Origin, tokens: LTL, val rules: ParseRules, report: Raise)(using State)
    extends Parser(origin, tokens, rules, report, dbg = false):
  type Grammar = ParseRule[Tree]

  // These cursor operations take implicit tracing arguments at their Scala call sites.
  def current: LTL = cur
  def skipSpaces(): LTL = yeetSpaces
  def advance(): Unit = consume

  private def bracket(input: LTL): BRACKETS = input.head._1 match
    case br: BRACKETS => br
    case _ => lastWords("Expected a bracketed token")

  private def child(input: LTL): Parser =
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
