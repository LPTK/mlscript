package hkmc2
package syntax

import hkmc2.utils.*, shorthands.*
import hkmc2.Message.MessageContext
import semantics.Elaborator.State
import mlscript.generated.DescentModule.{Descent, Rule}
import java.lang.{Boolean as JBool, Integer as JInt}
import Parser.*, BracketKind.*

/** Select the generated grammar for a complete compilation, including nested imports. */
object BootstrapParser extends Parser.Factory:
  def create(origin: Origin, tokens: LTL, rules: ParseRules, report: Raise)(using State): Parser =
    new BootstrapParser(origin, tokens, rules, report)

/** A JVM parser for the compiler's own bracketed token streams. The generated
  * recursive descent selects and sequences grammar alternatives. The Scala side
  * supplies locations, syntax trees, and the actions of the compiler's ParseRules. */
final class BootstrapParser(origin: Origin, tokens: LTL, rules: ParseRules, report: Raise)(using State)
    extends Parser(origin, tokens, rules, report, dbg = false):
  outer =>

  type Grammar = ParseRule[Tree]
  protected def doPrintDbg(msg: => Str): Unit = ()

  override def rec(tokens: LTL, fallbackLoc: Opt[Loc], description: Str): BootstrapParser =
    new BootstrapParser(origin, tokens, rules, report)

  override def parseRuleImpl[A](prec: Int, rule: ParseRule[A], allowNewlines: Bool): Opt[A] =
    driver.parseRule(prec, new Action[A, Opt[A]](rule, S(_), () => N), allowNewlines)

  override def blockOfImpl(rule: Grammar, annotations: Ls[Tree], allowNewlines: Bool): Ls[Tree] =
    driver.statements(rule, annotations, allowNewlines)

  override def expr(prec: Int, allowNewlines: Bool)(using sourcecode.Line): Tree =
    driver.expr(prec, allowNewlines)

  override def simpleExprImpl(prec: Int, allowNewlines: Bool): Tree =
    driver.primary(prec, allowNewlines)

  override def exprContImpl(acc: Tree, prec: Int, allowNewlines: Bool, gobbleSpaces: Bool): Tree =
    driver.climb(acc, prec, allowNewlines, gobbleSpaces)

  private def keywordAt(input: LTL): Opt[Keyword] = input match
    case (KEYWORD(kw), _) :: _ => S(kw)
    case _ => N

  private def alternative[A](rule: ParseRule[A], input: LTL): ParseRule[A] =
    rule.getKwAlt(keywordAt(input).get, S(input.head._2)).get

  private def bracket(input: LTL): BRACKETS = input.head._1 match
    case br: BRACKETS => br
    case _ => lastWords("Expected a bracketed token")

  private def child(input: LTL): BootstrapParser =
    val br = bracket(input)
    rec(bracketContents(br), S(br.innerLoc), br.describe)

  private def expected(rule: ParseRule[?], input: LTL): Unit =
    val (found, loc) = input match
      case (token, l) :: _ => token.describe -> S(l)
      case Nil => "end of input" -> lastLoc
    err(msg"Expected ${rule.whatComesAfter} ${rule.mkAfterStr}; found $found instead" -> loc :: Nil)

  // The intermediate result type changes at every expression alternative.
  // Compose the action with the continuation while its existential type is
  // in scope. Only the final result R crosses the Java method boundary.
  private final class Action[A, R](rule: ParseRule[A], success: A => R, failure: () => R)
      extends Rule[LTL, Tree, R]:
    def accepts(input: LTL): JBool = keywordAt(input).exists(k => rule.kwAlts.contains(k.name))
    def keyword(input: LTL): Rule[LTL, Tree, R] = new Action(alternative(rule, input), success, failure)
    def takesExpr(): JBool = rule.exprAlt.nonEmpty
    def takesBlock(): JBool = rule.blkAlt.nonEmpty
    def canContinue(): JBool = rule.kwAlts.nonEmpty || rule.exprAlt.nonEmpty

    def afterExpr(tree: Tree): Rule[LTL, Tree, R] =
      val alt = rule.exprAlt.get
      new Action(alt.rest, rest => success(alt.k(tree, rest)), failure)

    def block(input: LTL, prec: JInt): R =
      val alt = rule.blkAlt.get
      val trees = child(input).concludeWith(_.block(allowNewlines = true))
      val tree = locatedBlock(bracket(input), input.head._2, trees)
      blockContinuation(tree, prec, alt.infixes, alt.rest).fold(failure())((lhs, rhs) => success(alt.k(lhs, rhs)))

    def nested(input: LTL, prec: JInt): R =
      child(input).concludeWith(_.parseRule(prec, rule, allowNewlines = true)).fold(failure())(success)

    def finish(input: LTL, skip: JBool): R = rule.emptyAlt match
      case S(empty) => success(empty())
      case N =>
        if skip then consume
        expected(rule, input)
        failure()

  private object driver extends Descent[LTL, Tree, Ls[Tree], Grammar]:
    def current(): LTL = cur
    def skipSpaces(): LTL = yeetSpaces
    def consumeOne(): LTL =
      val input = cur
      consume
      input
    def tail(input: LTL): LTL = input.tail
    def contents(input: LTL): LTL = bracketContents(bracket(input))
    def kind(input: LTL): Str = input match
      case Nil => "end"
      case (NEWLINE, _) :: _ => "newline"
      case (COMMA, _) :: _ => "comma"
      case (SPACE, _) :: _ => "space"
      case (BRACKETS(Indent, _), _) :: _ => "indent"
      case (BRACKETS(Curly, _), _) :: _ => "curly"
      case (LITVAL(_), _) :: _ => "literal"
      case (SELECT(_, _), _) :: _ => "selection"
      case (BRACKETS(Round, _), _) :: _ => "round"
      case (BRACKETS(Square | Angle, _), _) :: _ => "typeArgs"
      case (IDENT("@", _), _) :: (IDENT(_, false), _) :: _ => "annotation"
      case (id: IDENT, _) :: rest if isKey(id, rest) => "key"
      case (KEYWORD(_), _) :: _ => "keyword"
      case (IDENT(_, symbolic), _) :: _ => if symbolic then "operator" else "ident"
      case _ => "other"
    def keywordName(input: LTL): Str = keywordAt(input).fold("")(_.name)
    def rightPrec(input: LTL, fallback: JInt): JInt = keywordAt(input).flatMap(_.rightPrec).getOrElse(fallback.intValue)
    def minPrec(): JInt = Int.MinValue
    def prefix(): Grammar = rules.prefixRules
    def expressionRule(): Grammar = rules.prefixRulesAllowIndentedBlock
    def action(grammar: Grammar): Rule[LTL, Tree, Tree] = new Action(grammar, identity, () => errExpr)
    def subrule(grammar: Grammar, input: LTL): Grammar = alternative(grammar, input)
    def continueExpr(tree: Tree, prec: JInt, lines: JBool): Tree = exprCont(tree, prec, lines)
    def prefixBlock(grammar: Grammar, input: LTL): Tree =
      nestedStatements(input, grammar, Nil, true) match
        case Nil =>
          err(msg"Expected ${grammar.whatComesAfter} ${grammar.mkAfterStr}; found empty block instead" ->
            S(input.head._2) :: Nil)
          errExpr
        case tree :: Nil => tree
        case trees => Tree.Block(trees)

    def emptyList(): Ls[Tree] = Nil
    def prepend(tree: Tree, rest: Ls[Tree]): Ls[Tree] = tree :: rest
    def append(left: Ls[Tree], right: Ls[Tree]): Ls[Tree] = left ::: right
    def annotateAll(annotations: Ls[Tree], tree: Tree): Tree = annotations.annotate(tree)
    def definition(lhs: Tree, rhs: Tree): Tree = Tree.Def(lhs, rhs)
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
    def nestedStatements(input: LTL, grammar: Grammar, annotations: Ls[Tree], lines: JBool): Ls[Tree] =
      child(input).concludeWith(_.blockOf(grammar, annotations, lines))
    def keywordStatements(input: LTL, grammar: Grammar, annotations: Ls[Tree], lines: JBool): Ls[Tree] =
      val trees = nestedStatements(input, grammar, Nil, lines)
      if trees.isEmpty then err(
        msg"Expected ${grammar.whatComesAfter} ${grammar.mkAfterStr}; found end of block instead" ->
          S(input.head._2) :: Nil)
      trees.map(annotations.annotate)
    def prefixedStatements(input: LTL, sub: Grammar, grammar: Grammar, annotations: Ls[Tree], lines: JBool): Ls[Tree] =
      val alt = grammar.exprAlt.get
      val mapped = sub.map(e => outer.parseRule(1, alt.rest, lines).map(r => alt.k(e, r)).getOrElse(errExpr))
      nestedStatements(input, mapped, annotations, lines)
    def unexpected(grammar: Grammar, input: LTL): Tree =
      expected(grammar, input)
      errExpr

    def atom(input: LTL): Tree = input.head match
      case (IDENT(id, _), l) => Tree.Ident(id).withLoc(S(l))
      case (LITVAL(lit), l) => lit.asTree.withLoc(S(l))
      case _ => lastWords("Expected identifier or literal")
    def name(input: LTL): Str = input.head._1 match
      case IDENT(id, _) => id
      case _ => lastWords("Expected identifier")
    def selectionPrec(): JInt = SelPrec
    def applicationPrec(): JInt = AppPrec
    def leftPrec(input: LTL): JInt = keywordAt(input).get.leftPrecOrMin
    def opLeft(input: LTL): JInt = opPrec(name(input))._1
    def opRight(input: LTL): JInt = opPrec(name(input))._2
    def startsOperand(input: LTL): JBool = startsPrefixOperand(input)
    private def operator(tree: Tree): Tree.Ident = tree match
      case id: Tree.Ident => id
      case _ => lastWords("Expected an operator")
    def unary(op: Tree, rhs: Tree): Tree = Tree.PrefixOpApp(operator(op), rhs)
    def binary(lhs: Tree, op: Tree, rhs: Tree): Tree = Tree.OpApp(lhs, operator(op), operatorArgs(rhs))
    def operatorBlock(input: LTL): Tree =
      Tree.Block(child(input).concludeWith(_.split)).withLoc(S(input.head._2))
    def select(lhs: Tree, input: LTL): Tree = input.head match
      case (SELECT(id, dynamic), loc) =>
        val field = new Tree.Ident(id).withLoc(S(loc))
        if dynamic then Tree.DynAccess(lhs, field, true) else Tree.Sel(lhs, field)
      case _ => lastWords("Expected a selection")
    def application(lhs: Tree, input: LTL): Tree = input.head match
      case (br @ BRACKETS(Round, _), loc) => Tree.App(lhs, Tree.Tup(bracketedBlock(br)).withLoc(S(loc)))
      case (br: BRACKETS, loc) =>
        Tree.TyApp(lhs, bracketedBlock(br)).withLoc(S(lhs.toLoc.fold(loc)(_ ++ loc)))
      case _ => Tree.App(lhs, Tree.Tup(blockMaybeIndented))
    def hasInfix(input: LTL): JBool = keywordAt(input).exists:
      case Keyword.`=>` | Keyword.`->` => false
      case kw => rules.infixRules.kwAlts.contains(kw.name)
    def infix(input: LTL, lhs: Tree): Rule[LTL, Tree, Tree] =
      new Action[Tree => Tree, Tree](alternative(rules.infixRules, input), f => f(lhs), () => errExpr)
    def specialAtom(prec: JInt, lines: JBool): Tree = BootstrapParser.super.simpleExprImpl(prec, lines)
    def specialContinuation(lhs: Tree, prec: JInt, lines: JBool, spaces: JBool): Tree =
      BootstrapParser.super.exprContImpl(lhs, prec, lines, spaces)
    def regRef(lhs: Tree): JBool = lhs match
      case Tree.Sel(_, Tree.Ident("ref")) => true
      case _ => false
    def juxtapose(lhs: Tree, prec: JInt): Tree = exprJux(lhs, prec, allowNewlines = false)
