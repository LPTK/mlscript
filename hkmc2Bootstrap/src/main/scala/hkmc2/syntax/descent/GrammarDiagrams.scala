package hkmc2
package syntax
package descent

import hkmc2.utils.*, shorthands.*
import codegen.js.JSBuilder.{makeStringLiteral as quote}
import mlscript.generated.GrammarModule.Grammar

/** Write linked railway diagrams from the grammar that the parser uses.
  * Run from the repository root. The optional argument names the output directory. */
object GrammarDiagrams:
  private def array(values: Iterator[Str]): Str = values.mkString("[", ",", "]")

  // Keep references as names. Expanding them here would unroll recursive
  // rules forever and lose the distinction between a call and a choice.
  private def production(p: Production): Str =
    val first = p.terminal match
      case Terminal.Word(s) => quote(s)
      case Terminal.BeforeName(s) => quote(s + " (attached to name)")
      case Terminal.Suffix(s, finalOnly) =>
        quote(s + (if finalOnly then " (attached, end of item)" else " (attached)"))
      case Terminal.Group(k) =>
        val (l, r) = if k == BracketKind.Indent then "INDENT" -> "DEDENT" else k.beg -> k.end
        array(Iterator(quote(l), quote(p.inside.get.name), quote(r)))
      case Terminal.Period => quote(".")
      case Terminal.Quote => quote("'")
      case Terminal.Spread => quote(".. or ...")
      case category => quote(category.toString.toLowerCase)
    val operator = p.terminal == Terminal.Operator
    val left = if operator && p.left > 0 then quote("L") else p.left.toString
    val tail = array(p.tail.steps.iterator.map: step =>
      val power = if operator then quote("R") else step.power.toString
      s"""{"marker":${step.marker.fold("null")(quote)},"optional":${step.optional},"kind":${quote(step.kind.name)},"power":$power}"""
    )
    s"""{"first":$first,"left":$left,"resume":${p.resume.fold("null")(kind => quote(kind.name))},"tail":$tail}"""

  def main(args: Array[Str]): Unit =
    val project = os.pwd / "hkmc2Bootstrap"
    val output = args.headOption.fold(project / "target" / "railways")(os.Path(_, os.pwd))
    val data = array(Grammar.syntax.kinds.map: kind =>
      val parent = kind.parent.fold("null")(k => quote(k.name))
      val rules = array((kind.prefixes ++ kind.continuations).map(production))
      s"""{"name":${quote(kind.name)},"parent":$parent,"adjacent":${kind.adjacent},"rules":$rules}"""
    )
    os.proc("node", project / "render.mjs", output).call(stdin = data)
    println(output / "index.html")
