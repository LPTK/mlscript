package hkmc2
package syntax
package descent

import hkmc2.utils.*, shorthands.*
import semantics.Elaborator.State
import Parser.LTL
import mlscript.generated.DecentModule.Decent

/** Parse a complete compilation unit using the MLscript rule interpreter.
  * The resulting trees use the calling compilation unit's elaboration state.
  */
sealed class DecentParser extends DescentFrontend:
  def bangSelectors: Bool = false

  def parse(origin: Origin, tokens: LTL, report: Raise)(using State): Ls[Tree] =
    val context = new Context(report)
    new Decent(context).program(context.layout(tokens))

object DecentParser extends DecentParser
