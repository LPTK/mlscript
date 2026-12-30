# Can the descent parser become the default?

This survey records the initial experiment. The
[versioned migration](decent-parser-ucs.md) describes the JVM and Scala.js default for
`0.4.x`, its regression tests and the cases that retain earlier versions.

**Initial recommendation** — keep the parser opt-in. At `d43530f577` the [parser can compile its own grammar and interpreter](../hkmc2Bootstrap/src/test/scala/hkmc2/syntax/DecentParserTest.scala)
and `javac` accepts the result. Switching the whole JVM compiler breaks
164 of 213 compilation tests and changes the output of all but one worksheet.
Shared imports explain much of that. With dependencies held fixed, 164 of 213
programs compile (77%) and 900 of 1,307 worksheets pass unchanged (69%).

The first priorities are to **prevent silent changes to working programs**,
support symbolic aliases in declarations, and migrate the shared libraries.
The [per-test inventory](decent-parser-readiness.csv) lists all 1,520 cases.

## Passing programs that changed meaning

Of the 164 programs that compiled in isolation, 139 produced the same syntax
tree as the Scala parser. I recompiled the other 25 individually and captured
their JavaScript before any dependent build could overwrite it. Twenty-three
matched the control byte for byte. Two exposed changes that also occur in
passing worksheets.

| Rule | Compilation example | Observed worksheet result | Migration |
| --- | --- | --- | --- |
| Commas separate siblings | [awards](../hkmc2/shared/src/test/mlscript-compile/nofib/awards.mls#L67) calls `list(35)` and puts the other five scores in the outer tuple. | [SimpleConjunction](../hkmc2/shared/src/test/mlscript/ups/SimpleConjunction.mls#L14) prints `0:` without `false`. | Write `list(35, 27, 40, i, 34, 21)` and `print("0:", test(0))`. |
| An aligned `+` can start a sibling | [Block](../hkmc2/shared/src/test/mlscript-compile/Block.mls#L184) discards the beginning of the string that describes a match. | [DisruptiveComments](../hkmc2/shared/src/test/mlscript/basics/DisruptiveComments.mls#L20) evaluates two aligned lines to `2` where it used to produce `3`. | Indent continuation lines. Parenthesize a conditional operand before continuing the sum. |

Keep the rules. During migration, flag old `of` calls whose argument list
shrinks and aligned operators that change from infix to prefix. Comparing
the two parses can distinguish these cases from intentional siblings.
Add result assertions to the affected tests before updating their output.

## How much breaks?

The control used the checked-in parser choices. **Full** used `DecentParser`
for modules, imports and worksheet blocks. **Bridge** restored the Scala parser
for eight shared modules, including when tested directly. **Isolated** changed
only the compilation root or the worksheet's own blocks, with the usual parser
and artifacts for dependencies. These were temporary experiments.

| Run | Compilation passes / 213 | Worksheet passes / 1,307 | Worksheets passing with identical output |
| --- | ---: | ---: | ---: |
| Control | 213 | 1,307 | 1,307 |
| Full | 49 | 127 | 1 |
| Bridge | 136 | 908 | 837 |
| Isolated | 164 | 970 | 900 |

Holding dependencies fixed clears 115 of 164 compilation failures and
843 of 1,180 worksheet failures. The full run's 49 compilation passes
all came from the WASM suite.
Every worksheet except [Prelude](../hkmc2/shared/src/test/mlscript/decls/Prelude.mls)
printed initialization errors, including 126 that passed. The
[worksheet runner](../hkmc2DiffTests/src/test/scala/hkmc2/MLsDiffMaker.scala#L336)
prints diagnostics from the implicit `Predef` import outside ordinary block
expectations. A green runner result alone misses these errors.

[Runtime](../hkmc2/shared/src/test/mlscript-compile/Runtime.mls#L5) itself compiles
in isolation. Its imports and [Predef's](../hkmc2/shared/src/test/mlscript-compile/Predef.mls#L5)
reach the eight modules used in the bridge run — `Predef`, `Rendering`, `Iter`,
`Stack`, `FingerTreeList`, `LazyFingerTree`, `StrOps` and `Term`. The bridge
shows how many tests can run once those modules work. The next shared blocker is
[NofibPrelude](../hkmc2/shared/src/test/mlscript-compile/nofib/NofibPrelude.mls#L29).
All 38 nofib worksheets pass unchanged in isolation and none pass in the bridge run.

| Suite | Compilation passes, full | Compilation passes, isolated | Worksheet passes, full | Worksheet passes, isolated | Identical in isolation |
| --- | ---: | ---: | ---: | ---: | ---: |
| Main | 0/95 | 73/95 | 77/835 | 579/835 | 535 |
| Applications | 0/20 | 2/20 | 0/17 | 7/17 | 6 |
| Handler benchmarks | 0/9 | 8/9 | 0/8 | 8/8 | 8 |
| nofib | 0/39 | 32/39 | 0/38 | 38/38 | 38 |
| WASM | 49/50 | 49/50 | 3/32 | 30/32 | 30 |
| slop | included in main | included in main | 47/377 | 308/377 | 283 |

## Which syntax earns its place?

**Compilation roots.** Scala parsed all 213 programs and descent parsed 177.
In the 36 rejections, the first obstacles were juxtaposition (22, including 15 files in `apps`),
declaration aliases (7), quasiquotation (4), bang selection (1), a handler
without `with` (1) and indentation (1). Of the 177 accepted programs, 13
produced diagnostics later. Five involved `of` and commas, five split several
operators over one left operand, and one each involved an aligned `+`,
a multiline pattern and a mutable record spread.

**Worksheets.** I classified the first failing block of each of the 337
isolated failures to limit cascading errors. Descent alone rejected 236.
Both parsers accepted 83 with different trees. The other 18 split between
Scala-only errors (8), errors from both (7) and equal trees (3).
Counts below refer to the first obstacle in each worksheet. A fix can
uncover more in the same file.

### Support in the grammar

| Construct | Evidence and recommendation |
| --- | --- |
| Declaration aliases | **63** worksheets and 7 compilation roots. [`fun (@) apply`](../hkmc2/shared/src/test/mlscript-compile/Predef.mls#L26) and [`data class (::) Cons`](../hkmc2/shared/src/test/mlscript-compile/Stack.mls#L11) expose two names for one declaration. Recognize the alias in a declaration head. This leaves expression juxtaposition out of the grammar. |
| Types and member paths | Preserve [`in A out B` bounds](../hkmc2/shared/src/test/mlscript/slop/TypeArgumentEndpoints.mls#L9) (17), [`module M` types](../hkmc2/shared/src/test/mlscript/basics/ModuleMethods.mls#L93) (13), [leading-dot names in patterns](../hkmc2/shared/src/test/mlscript/slop/ImplicitNamespacePatterns.mls#L15) and expressions (7), and [`T::member` projections](../hkmc2/shared/src/test/mlscript/newres/Projections.mls#L6) (2). Resolution needs these distinctions. |
| Records and binding groups | In **35** of the 83 failures where both parsers accepted the block, the trees first differ at braces. Check what the enclosing production expects, particularly [`mut {...original}`](../hkmc2/shared/src/test/mlscript-compile/RecordProducers.mls#L12), [keyword labels](../hkmc2/shared/src/test/mlscript/slop/StructuralClassField.mls#L7), [`let` groups](../hkmc2/shared/src/test/mlscript/basics/GroupedBindings.mls#L33) and [`set` groups](../hkmc2/shared/src/test/mlscript/parser/SetCurlyBraces.mls#L11). A different brace node alone does not establish the cause. |
| Patterns and layout | Preserve [annotations over a group of branches](../hkmc2/shared/src/test/mlscript/slop/CompiledRangeDispatch.mls#L161). Check where an indented lambda ends when a [method chain resumes](../hkmc2/shared/src/test/mlscript-compile/Rendering.mls#L118). Resolve both through the enclosing operand and indentation rules. |

### Migrate source or retire the spelling

* **Calls.** Replace [juxtaposition](../hkmc2/shared/src/test/mlscript-compile/apps/parsing/BasicExpr.mls#L30)
  (47 worksheets) with explicit calls such as `prettyPrint(left)`. Keep `of`
  for a single argument or a delimited group. Use `f(a, b)` for [inline lists](../hkmc2/shared/src/test/mlscript/basics/OfLambdaArgs.mls#L12)
  (17). Write `(f as Function)(x)` for [braced casts](../hkmc2/shared/src/test/mlscript/handlers/LeakingEffects.mls#L30) (7).
* **Effects and handlers.** Migrate [braced arrow effects](../hkmc2/shared/src/test/mlscript/invalml/InvalMLEffectAnnots.mls#L4)
  (30) to [`S -> T ! E`](decent-parser.md#effects). Unions stay inside
  both operands. Use `handle h = Ask() with { … }` for the [brace-only form](../hkmc2/shared/src/test/mlscript-compile/slop/HandlerClient.mls#L11).
* **Selection and staging.** Replace [bang selectors](../hkmc2/shared/src/test/mlscript/basics/DynamicSelection.mls#L11)
  (18) with `r.field`, `r.(key)` or `xs.[i]` as appropriate. Keep the [quotation examples](../hkmc2/shared/src/test/mlscript-compile/QuoteExample.mls#L6)
  (7 worksheets and 4 roots) on the Scala parser while staging remains out of scope.
* **Layout.** Keep the [indentation rules](decent-parser.md#layout-and-alternatives).
  For [branches with different operators](../hkmc2/shared/src/test/mlscript-compile/nofib/pretty.mls#L47),
  write `if` followed by `n === 0 then …` and `n >= 8 then …` on separate indented lines.
  Bind an effectful operand once. For [pattern alternatives](../hkmc2/shared/src/test/mlscript-compile/apps/parsing/Lexer.mls#L35)
  start every arm with `|`, including the first.

**Migration trial.** I edited temporary copies of 17 programs, including both
silent changes, the six failing nofib clients, the example lexer and `Rendering`.
All compiled in isolation. Sixteen reproduced the control JavaScript exactly.
Only a trace column changed in [generator](../hkmc2/shared/src/test/mlscript-compile/handlers-bench/generator.mls#L44).
In the lexer, adding the first `|` got past compilation, but [three `tuple of` calls](../hkmc2/shared/src/test/mlscript-compile/apps/parsing/Lexer.mls#L165)
also needed parentheses to preserve the returned pair. The trial covered
selected files, with no permanent source edits.

## What to require before switching

1. Migrate the shared modules and `NofibPrelude`. Rebuild from clean outputs
   with a single frontend. Require zero initialization errors.
2. Check changed results and negative tests before accepting any new goldens.
   Of 70 passing worksheets with changed output in isolation, 6 changed
   result or print lines, 25 changed diagnostic headings, 36 changed only
   diagnostic detail lines and 3 had other differences. Of 114 blocks marked
   `:pe`, 20 lost their parse error. Decide which gaps are legal in
   [`obj. a`](../hkmc2/shared/src/test/mlscript/basics/LiteralSelection.mls#L43)
   and [`y ?`](../hkmc2/shared/src/test/mlscript/slop/strictres/OptionalParams.mls#L280).
3. Require all retained cases to pass with reviewed output. Decide how to
   ship the frontend. The [JVM build](../build.sbt#L210) generates Java using
   the existing compiler, then builds `hkmc2Bootstrap` against it. A JVM
   entry point can choose that frontend. A shared default also needs a
   bootstrap path and a Scala.js implementation or fallback.

## Scope and evidence

The inventory covers [normal test discovery](../hkmc2/jvm/src/test/scala/hkmc2/TestFolders.scala#L71),
including the seven [opt-in worksheets](../hkmc2/shared/src/test/mlscript/slop/descent).
It excludes one ignored local worksheet and the disabled `ucs/staging` directory.
Paths start at `hkmc2/shared/src/test/`. Filter `isolated` to `fail` to work on source-level failures.
`line` identifies a representative compilation construct or the first failing
worksheet block, using the first new parse error when available. For passing
worksheets with changed result lines it points to an affected block.
`observation` is a clue. For example, [While](../hkmc2/shared/src/test/mlscript/codegen/While.mls#L330)
lost its Node stream in a tolerated block and first failed in the next one.

After `ctest`, I ran the five compilation and six diff-test suites on JVM
ScalaTest in temporary copies. I changed parser selection in copies of the
test harness, using the frontend's lexer settings. Full and bridge runs rebuilt
generated modules before running worksheets. Isolated compilations used fresh
compiler contexts. The tests kept their diagnostic and execution expectations.
I compared rewritten worksheets against the control separately.

A second pass parsed all 19,614 executed worksheet blocks with both frontends,
including expected errors. There were 17,232 equal trees, 1,347 different trees,
902 errors only with descent, 31 only with Scala and 102 with both.
Tree equality compares structure before elaboration. It cannot establish
equivalent behavior or diagnostic locations.
