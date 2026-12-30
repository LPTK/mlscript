package hkmc2
package syntax

import hkmc2.utils.*, shorthands.*
import semantics.Elaborator.State
import mlscript.generated.DescentModule.Descent
import Parser.*

/** Select the generated grammar for a complete compilation, including nested imports. */
object BootstrapParser extends Parser.Factory:
  def create(origin: Origin, tokens: LTL, rules: ParseRules, report: Raise)(using State): Parser =
    new BootstrapParser(origin, tokens, rules, report)

/** A compiler parser driven by the JVM code generated from Descent.mls.
  * The grammar reads the original token lists, ParseRules and trees. BootstrapContext
  * supplies the operations that need parser state or Scala's existential types. */
final class BootstrapParser(origin: Origin, tokens: LTL, rules: ParseRules, report: Raise)(using State)
    extends BootstrapContext(origin, tokens, rules, report):
  private val driver = new Descent(this)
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
