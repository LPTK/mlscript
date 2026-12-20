package hkmc2
package semantics
package ups

import hkmc2.utils.*, shorthands.*
import Elaborator.State
import syntax.Tree.Ident
import ucs.{TermSynthesizer, safeRef}
import codegen.{ErasedFuncSignature, ErasedResult}
import Term.Blk

/** Synthesize JS generators for recursive matcher calls and suspended outputs.
  * Each yield requests one child iterator. Each return supplies the child's
  * value, which may itself be a function, false, null or an iterator.
  */
private[ups] trait Traversal(using State) extends TermSynthesizer:
  protected def generator(params: ParamList, body: Term): Term =
    val name: Ident = Ident("traverse")
    val member = BlockMemberSymbol(name.name, Nil, false)
    val signature = ErasedFuncSignature.Signature(params.params.map(_.sym.erasedType) :: Nil, ErasedResult.Generator(N))
    val symbol = new TermSymbol(syntax.Fun, N, name, S(signature))
    val definition = TermDefinition(syntax.Fun, member, symbol, params :: Nil, Nil, N, N, S(body),
      TermDefFlags.empty, Modulefulness.none, Annot.Generator()(N) :: Nil, N)(N, N, N)
    member.tsym = S(symbol)
    symbol.defn = S(definition)
    member.complete()
    Blk(definition :: Nil, ref(symbol))

  protected def awaitChild(iterator: Term): Term =
    app(State.builtinOpsMap("yield").safeRef, tup(fld(iterator)), "child result")

  protected def runTraversal(iterator: Term): Term =
    app(State.patternHelpers.runTraversalLoop.safeRef, tup(fld(iterator)), "pattern traversal")

  protected def readChild(output: Term): Term =
    awaitChild(app(State.patternHelpers.childIterator.safeRef, tup(fld(output)), "suspended child"))

  protected def delayTraversal(compute: Term): Term =
    app(State.patternHelpers.memoizeTraversal.safeRef,
      tup(fld(compute), fld(State.patternHelpers.runTraversalLoop.safeRef)), "suspend traversal")
