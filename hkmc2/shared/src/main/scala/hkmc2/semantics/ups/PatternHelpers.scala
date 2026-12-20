package hkmc2
package semantics
package ups

import hkmc2.utils.*, shorthands.*
import Elaborator.{Ctx, State, ctx}
import syntax.Tree.{Ident, BoolLit, UnitLit}
import ucs.{FlatPattern, safeRef}

/** A compiler-generated binding shared by the matchers in a compilation unit.
  * Lowering gives each unit its own local for each helper that it uses.
  */
final class PatternHelper(name: Str, val definition: (Ctx, Config) ?=> Term)(using State)
    extends VarSymbol(Ident(name), mut = false):
  erasedType = N

/** The keys for nested matcher calls and the functions that suspend or cache
  * outputs. Each definition is closed and independent of the other helpers.
  */
final class PatternHelpers(using State) extends Traversal:
  private def symbol(name: Str) = PatternHelper(name, {
    val symbols = ctx.builtins.SymbolModule
    val symbolFor = symbols.`for`.asTrm.getOrElse(lastWords("Expected the builtin Symbol.for method"))
    app(sel(ref(symbols.module), symbolFor), tup(fld(str("mlscript." + name))), "pattern worker key")
  })
  private lazy val whole = symbol("matchPattern")
  private lazy val prefix = symbol("matchPrefix")
  def key(isPrefix: Bool): PatternHelper = if isPrefix then prefix else whole

  // A direct step can return any user value. Only this private object
  // denotes failure, and all calls in a compilation unit share it.
  lazy val noStep = PatternHelper("noStep", Term.Rcd(true, Nil))

  /** Wrap an already evaluated input in a nullary function that returns it. */
  lazy val suspendInput = PatternHelper("suspendPatternInput", {
    val input = VarSymbol(Ident("input"), erasedType = N, mut = false)
    Term.erasedLambda(paramList(param(input)), thunk(input.safeRef), N)
  })

  lazy val memoize = PatternHelper("memoizePattern", {
    val compute = VarSymbol(Ident("compute"), erasedType = N, mut = false)
    memoizer(paramList(param(compute)), force(compute.safeRef))(thunk)
  })

  /** Cache a transformation of a suspended bindings record. The record
    * and the transformation are both evaluated only on the first demand.
    */
  lazy val memoizeTransform = PatternHelper("memoizeTransform", {
    val transform = VarSymbol(Ident("transform"), erasedType = N, mut = false)
    val bindings = VarSymbol(Ident("bindings"), erasedType = N, mut = false)
    // Finish building the bindings before calling the transformation. A
    // thunk around the entire call would keep an extra frame on the stack
    // while the transformation forces the results of recursive matches.
    val call = app(transform.safeRef, tup(fld(force(bindings.safeRef))), "the transform's result")
    memoizer(paramList(param(transform), param(bindings)), call)(thunk)
  })

  private def memoizer(params: ParamList, computation: Term)(suspend: Term => Term): Term =
    // A transformation can return any value, including null and a function.
    // Keep the flag separate and set it only after the computation completes.
    val ready = VarSymbol(Ident("ready"), erasedType = S(codegen.ErasedType.Bool), mut = true)
    val value = VarSymbol(Ident("value"), erasedType = N, mut = true)
    val compute = Term.Blk(
      Term.Assgn(value.safeRef, computation) :: Term.Assgn(ready.safeRef, Term.Lit(BoolLit(true))) :: Nil,
      value.safeRef)
    val read = Term.SynthIf(Branch(ready.safeRef, Split.Else(value.safeRef)) ~: Split.Else(compute))
    val body = Term.Blk(
      LetDecl(ready, Nil)(N) :: DefineVar(ready, Term.Lit(BoolLit(false)))(N) ::
      LetDecl(value, Nil)(N) :: DefineVar(value, `null`)(N) :: Nil,
      suspend(read))
    Term.erasedLambda(params, body, N)

  // These thunks belong to generated matchers. A shallow caller invokes
  // the nullary function as usual. A generator asks for the iterator that
  // fills the same cache, so forcing a child never nests traversal loops.
  private val step = "patternStep"
  lazy val memoizeTraversal = PatternHelper("memoizeTraversal", {
    val compute = VarSymbol(Ident("compute"), erasedType = N, mut = false)
    val run = VarSymbol(Ident("run"), erasedType = N, mut = false)
    memoizer(paramList(param(compute), param(run)), awaitChild(force(compute.safeRef))): read =>
      val start = VarSymbol(Ident("start"), erasedType = N, mut = false)
      val direct = app(run.safeRef, tup(fld(force(start.safeRef))), "force pattern output")
      val attach =
        if config.funcToCls then
          // Function objects are frozen. Define both entry points as
          // methods of the same object so they share the memoized value.
          def methods(owner: ClassSymbol) =
            val signature = codegen.ErasedFuncSignature.Signature(Nil :: Nil, codegen.ErasedResult.Direct(N))
            methodDefinition(owner, "call", paramList(), direct, signature, Nil, N) ::
              methodDefinition(owner, step, paramList(), force(start.safeRef), signature, Nil, N) :: Nil
          newSubclass(ref(ctx.builtins.Function), methods, N)
        else
          val methods = Term.Rcd(true, RcdField(str(step), start.safeRef) :: Nil)
          app(jsMethod(ref(ctx.builtins.Object), "assign", 2), tup(fld(thunk(direct)), fld(methods)), "suspend output")
      Term.Blk(LetDecl(start, Nil)(N) :: DefineVar(start, generator(paramList(), read))(N) :: Nil, attach)
  })

  lazy val childIterator = PatternHelper("childIterator", {
    val output = VarSymbol(Ident("output"), erasedType = N, mut = false)
    val owner = if config.funcToCls then
      app(jsMethod(ref(ctx.builtins.Object), "getPrototypeOf", 1), tup(fld(output.safeRef)), "function prototype")
    else output.safeRef
    val deep = app(jsMethod(ref(ctx.builtins.Object), "hasOwn", 2), tup(fld(owner), fld(str(step))), "has iterator")
    val resume = force(jsMethod(output.safeRef, step, 0))
    // Acyclic helpers and input-preserving patterns return ordinary thunks.
    val leaf = force(generator(paramList(), force(output.safeRef)))
    Term.erasedLambda(paramList(param(output)), Term.SynthIf(
      tempLet("suspended", deep)(test => Branch(test.safeRef, Split.Else(resume)) ~: Split.Else(leaf))), N)
  })

  /** Run a depth-first traversal, suspending the parent after each yield.
    * The stack belongs to one invocation, including across nested matches
    * and exceptions raised by guards or transformations.
    */
  lazy val runTraversalLoop = PatternHelper("runTraversal", {
    val input = VarSymbol(Ident("input"), erasedType = N, mut = false)
    val current = VarSymbol(Ident("current"), erasedType = N, mut = true)
    val parents = VarSymbol(Ident("parents"), erasedType = N, mut = true)
    val value = VarSymbol(Ident("value"), erasedType = N, mut = true)
    def perform(stmts: Statement*) = Split.Else(Term.Blk(stmts.toList, Term.OmittedResult()))
    val next = app(jsMethod(current.safeRef, "next", 1), tup(fld(value.safeRef)), "resume matcher")
    val loop = tempLet("result", next): result =>
      val finish = perform(Term.Assgn(current.safeRef, `null`))
      val pop = perform(
        Term.Assgn(current.safeRef, entry(parents.safeRef, "iterator")),
        Term.Assgn(parents.safeRef, entry(parents.safeRef, "tail")))
      val resume = Branch(parents.safeRef, FlatPattern.Lit(UnitLit(true)), finish) ~: pop
      val push = perform(
        Term.Assgn(parents.safeRef, Term.Rcd(true,
          RcdField(str("iterator"), current.safeRef) :: RcdField(str("tail"), parents.safeRef) :: Nil)),
        Term.Assgn(current.safeRef, value.safeRef),
        Term.Assgn(value.safeRef, `null`))
      val update = Term.Assgn(value.safeRef, entry(result.safeRef, "value"))
      val branch = tempLet("done", entry(result.safeRef, "done"))(done => Branch(done.safeRef, resume) ~: push)
      Split.Else(Term.Blk(update :: Nil, Term.SynthIf(branch)))
    val active = app(State.builtinOpsMap("!==").safeRef, tup(fld(current.safeRef), fld(`null`)), "has matcher")
    val body = Term.Blk(
      LetDecl(current, Nil)(N) :: DefineVar(current, input.safeRef)(N) ::
      LetDecl(parents, Nil)(N) :: DefineVar(parents, `null`)(N) ::
      LetDecl(value, Nil)(N) :: DefineVar(value, `null`)(N) ::
      Term.SynthWhile(plainTest(active, "active")(loop)) :: Nil, value.safeRef)
    Term.erasedLambda(paramList(param(input)), body, N)
  })
