# UCS and library migration

The JVM and Scala.js compilers select the [descent parser](decent-parser.md) for
`#lang(0.4.x)`. A source file or worksheet block can select an earlier
version, even when its importer uses the new grammar. The
[version tests](../hkmc2/shared/src/test/mlscript/slop/descent/Versions.mls)
exercise this in both directions.

## The 0.4.x migration

The compilation suites select `0.4.x` for **196 of 215** inputs, including
the shared runtime sources and the parser fixture compiled by the
[Scala.js smoke test](../hkmc2/js/src/test/support/compile-smoke.mjs).
That test also compiles a `0.4.x` module importing a `0.3.x` module. Each
uses the comma after `of` differently. Earlier versions cover quasiquotation,
older language examples and the pre-0.4 half of that import.

The main [worksheet preset](../hkmc2/shared/src/test/mlscript/.mls) and
the independent Java, type-checking and syntax presets select `0.4.x`.
Worksheets that omit the directory preset retain their own defaults.
The suites also preserve examples specific to older syntax, including
[juxtaposition](../hkmc2/shared/src/test/mlscript/codegen/Juxtapositions.mls),
[bang selections](../hkmc2/shared/src/test/mlscript/basics/DynamicSelection.mls)
and [quasiquotation](../hkmc2/shared/src/test/mlscript/codegen/QQImport.mls).
Retaining these examples keeps the earlier versions testable.

All 215 compilation inputs and all 1,317 worksheets passed. A separate
run of the six diff-test runners counted 14,997 input blocks using the
generated parser. The count excludes shared imports, so importing a
`0.4.x` module alone does not count a worksheet as migrated.

| Worksheet inputs | Files |
| --- | ---: |
| Only the generated parser | 1,057 |
| Both parsers in different blocks | 6 |
| Only the handwritten parser | 248 |
| No input blocks | 6 |
| Total | 1,317 |

The 1,063 worksheets using the generated parser include all 38 Nofib,
17 application and 7 Java worksheets, and 68 of 71 UCS worksheets.
Most of the earlier-version files omit the directory preset. In UCS,
[ScrutineeIdentity](../hkmc2/shared/src/test/mlscript/ucs/normalization/ScrutineeIdentity.mls)
does so, and the two experiments below explicitly select `0.3.x`.

Most ports change calls. A receiver-first call becomes a
[`|.` pipeline](../hkmc2/shared/src/test/mlscript/apps/IterTest.mls).
Parentheses or an explicit list after `of` keep
[several lambda arguments](../hkmc2/shared/src/test/mlscript/basics/OfLambdaArgs.mls)
in the same call. To pass a block as a single argument, use
[`scope.locally({ ... })`](../hkmc2/shared/src/test/mlscript/codegen/NestedScoped.mls).
The [effect tests](../hkmc2/shared/src/test/mlscript/slop/logicsub/ResultAnnotations.mls)
put effects after the result, as in `Int -> Int ! Bool`.

## Earlier comparison on shared sources

This run followed the [initial readiness survey](decent-parser-readiness.md).

At `add0c3d5a1` I ran the compilation and diff-test runners in a temporary
copy of the test tree, selecting `DecentParser` for worksheet blocks, compilation
units and imports. I compared the emitted JavaScript with a separate build
using the handwritten parser, and compared the rewritten worksheets with the
checked-in ones. The comparison uses the same sources for both parsers.
The regular `hkmc2AllTests/test` run passed with the repository's usual parser
choices and the CI limit of one SBT test task at a time.

| Scope | Descent result | Comparison |
| --- | ---: | --- |
| Eight shared libraries and NofibPrelude | 9/9 compile | Identical JavaScript |
| Nofib, including NofibPrelude | 39/39 compile | Identical JavaScript |
| Nofib runtime worksheets | 38/38 pass | Identical output |
| Active `ucs/` worksheets | 67/71 pass | 60 identical, 7 with different output, 4 failing |

A passing worksheet honors its error expectations, including any existing
`:todo` or `:fixme` allowances. Four UCS examples use explicit calls or
`|.` pipelines after migration. The seven passing files with changed output
differ in tree display, diagnostic locations or error recovery. They are
`patterns/Compilation`, `syntax/And`, `syntax/Do`, `syntax/Is`,
`syntax/SimpleUCS`, `future/AppSplits` and `future/Or`.

The shared modules are `Predef`, `Rendering`, `Iter`, `Stack`, `FingerTreeList`,
`LazyFingerTree`, `StrOps` and `Term`. Declaration aliases were sufficient
for `StrOps` and `NofibPrelude`. The other seven needed source changes.
`Rendering` uses the pipeline from `Predef`. To avoid reading `Rendering.fold`
while the modules initialize each other, `Predef` defines `fold` next to
`foldl` and `Rendering` forwards to it.

Two Nofib programs illustrate why the comparison matters.
[awards](../hkmc2/shared/src/test/mlscript-compile/nofib/awards.mls#L66)
uses parenthesized calls so every score belongs to the inner list.
In `0.4.x`, an ungrouped `list of a, b` ends the call at the comma.
Inside braces or an indented argument list, commas and sibling newlines
separate elements of the same call. They can alternate, including when the
first scores sit beside the opening brace. The
[regression](../hkmc2/shared/src/test/mlscript/slop/descent/Arguments.mls)
checks the complete nested result for each layout.
[mate](../hkmc2/shared/src/test/mlscript-compile/nofib/mate.mls#L222)
puts the conditional on its own line inside parentheses so that `else`
aligns with `if`.

## Which forms to keep

The [executable split examples](../hkmc2/shared/src/test/mlscript/slop/descent/Splits.mls)
cover shared evaluation, nested pipelines, repeated matches after `and`,
interleaved `let` and `do`, loops, indexing and continuations of a completed
conditional. The [pattern examples](../hkmc2/shared/src/test/mlscript/slop/descent/Patterns.mls)
cover annotated alternatives and guard-local definitions. The
[operator split from the UCS paper](../hkmc2/shared/src/test/mlscript/ucs/papers/OperatorSplit.mls)
runs unchanged.

These four worksheets now exercise the following rules in `0.4.x`.

| Worksheet | Rule | Example or rationale |
| --- | --- | --- |
| [IfOpSplit](../hkmc2/shared/src/test/mlscript/ucs/syntax/IfOpSplit.mls#L27) | In `if 1 + 2` followed by `* 3` and `* 4` arms, the tests use 7 and 9. The inputs to `+` are evaluated once. | Write `if (1 + 2)` to share the sum and get 9 and 12. A later `+ 4` arm after `* 3` would start on a different operand, so that mixture needs parentheses. |
| [Else](../hkmc2/shared/src/test/mlscript/ucs/syntax/Else.mls#L44) | A deeper group starting with `else` alone cannot extend the preceding result. | Align `else` with the conditional, keep it inline, or indent `then` and `else` together. This avoids guessing which nested conditional owns a fallback. |
| [BadUCSSyntax](../hkmc2/shared/src/test/mlscript/ucs/syntax/BadUCSSyntax.mls#L18) | `if x` followed by a deeper `else z` has no successful arm. The new parser also reports the misplaced group during parsing. | The test expects a parse error at the misplaced group. |
| [Split](../hkmc2/shared/src/test/mlscript/ucs/syntax/Split.mls#L101) | An aligned `is` after `x` continues the test. | `is` has no prefix interpretation, so the ordinary aligned-continuation rule applies. |

Outside `ucs/`, [CurlyOpBlocks](../hkmc2/shared/src/test/mlscript/basics/CurlyOpBlocks.mls),
[BraceIndentation](../hkmc2/shared/src/test/mlscript/slop/syntax/BraceIndentation.mls),
[ConditionalBlocks](../hkmc2/shared/src/test/mlscript/slop/syntax/ConditionalBlocks.mls)
and [CompiledRangeDispatch](../hkmc2/shared/src/test/mlscript/slop/CompiledRangeDispatch.mls)
pass. [ConditionalBlockEdges](../hkmc2/shared/src/test/mlscript/slop/syntax/ConditionalBlockEdges.mls#L123)
remains on `0.3.x`. It exercises uneven fallback indentation, expects some
invalid arms to reach elaboration and uses the form
`if {false} {then x else y} + 2`. Prefer `if {false then x, else y} + 2`
or `(if false then x else y) + 2`. Both identify the end of the conditional
without separate braces around the clause keywords.

The existing [application split](../hkmc2/shared/src/test/mlscript/ucs/future/AppSplits.mls)
and [alternative binding](../hkmc2/shared/src/test/mlscript/ucs/future/Or.mls)
experiments remain open. Application splits compete with the meaning of an
argument list, and `or` branches need a rule for variables bound on only one
side. Neither experiment counts as implemented here.
