# UCS and library migration

The [descent parser](decent-parser.md) can compile the shared libraries and
run all the Nofib worksheets. It remains opt-in. This focused run follows the
[initial readiness survey](decent-parser-readiness.md). It covers the migrated
sources and does not replace the survey's full-suite measurements.

## What ran

At `add0c3d5a1` I ran the compilation and diff-test runners in a temporary
copy of the test tree, selecting `DecentParser` for worksheet blocks, compilation
units and imports. I compared the emitted JavaScript with a separate build
using the default parser, and compared the rewritten worksheets with the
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
compiled with both parsers even when the new comma rule moved scores out of
the inner list. Parenthesized calls keep every score in that list.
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

The four remaining failures suggest the following migration choices.

| Worksheet | Difference | Recommendation |
| --- | --- | --- |
| [IfOpSplit](../hkmc2/shared/src/test/mlscript/ucs/syntax/IfOpSplit.mls#L27) | In `if 1 + 2` followed by arms starting with `*`, multiplication binds to `2`. The conditional needs a shared test operand. The old parser accepts some such groups and rejects others. | Require `if (1 + 2)` to share the sum. For a split inside the sum, write the full tests explicitly. |
| [Else](../hkmc2/shared/src/test/mlscript/ucs/syntax/Else.mls#L44) | A deeper group starting with `else` alone cannot extend the preceding result. | Align `else` with the conditional, keep it inline, or indent `then` and `else` together. This avoids guessing which nested conditional owns a fallback. |
| [BadUCSSyntax](../hkmc2/shared/src/test/mlscript/ucs/syntax/BadUCSSyntax.mls#L18) | `if x` followed by a deeper `else z` has no successful arm. The new parser also reports the misplaced group during parsing. | Keep rejecting it. A negative test can expect a parse error here. |
| [Split](../hkmc2/shared/src/test/mlscript/ucs/syntax/Split.mls#L101) | An aligned `is` after `x` continues the test. The worksheet expects rejection. | Accept it. In this grammar `is` has no prefix interpretation, so the ordinary aligned-continuation rule is sufficient. |

Outside `ucs/`, [CurlyOpBlocks](../hkmc2/shared/src/test/mlscript/basics/CurlyOpBlocks.mls),
[BraceIndentation](../hkmc2/shared/src/test/mlscript/slop/syntax/BraceIndentation.mls),
[ConditionalBlocks](../hkmc2/shared/src/test/mlscript/slop/syntax/ConditionalBlocks.mls)
and [CompiledRangeDispatch](../hkmc2/shared/src/test/mlscript/slop/CompiledRangeDispatch.mls)
pass. [ConditionalBlockEdges](../hkmc2/shared/src/test/mlscript/slop/syntax/ConditionalBlockEdges.mls#L121)
also exercises uneven fallback indentation and expects some invalid arms to
reach elaboration. It fails those expectations and the form
`if {false} {then x else y} + 2`. Prefer `if {false then x, else y} + 2`
or `(if false then x else y) + 2`. Both identify the end of the conditional
without separate braces around the clause keywords.

The existing [application split](../hkmc2/shared/src/test/mlscript/ucs/future/AppSplits.mls)
and [alternative binding](../hkmc2/shared/src/test/mlscript/ucs/future/Or.mls)
experiments remain open. Application splits compete with the meaning of an
argument list, and `or` branches need a rule for variables bound on only one
side. Neither experiment counts as implemented here.
