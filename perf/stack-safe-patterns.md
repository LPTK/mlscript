# Stack-safe compiled pattern experiments

The JS compiler groups mutually recursive matchers. In each group the iterative
version yields child iterators to a loop, which sends each completed result to
its suspended parent. A delayed transformation or rebuild can suspend in the
same way. The ordinary nullary thunk and the iterator share one cache. A failed
guard can leave a subtree entirely unforced.

The original bounded version emits a second copy of the recursive bodies.
Each branch can make 64 direct calls before passing the next input to the loop. A suspended
test captures the remaining budget. This keeps direct calls on balanced trees
and avoids retrying work or replaying effects at the transition. Both versions
use heap space proportional to the active depth in the loop, in addition to
the match results. Neither changes fixed-point machines, Wasm, or recursion in
user code.

## Reproducing the comparison

Use `04805682c2` as the direct compiler baseline. For the original
comparison, use the prototype at `bed18263d0` and set
`directDepth` in `ups/Compiler.scala` to zero for fully iterative traversal
or 64 for bounded recursion. Rebuild the modules for each compiler. From
the repository root, with the usual project dependencies installed, run

```sh
sbt -batch ctest hkmc2PerfJVM/compile
python3 -c 'import sys; sys.path.insert(0, "perf"); import patterns; patterns.prepare(".", "compiled")'
cp_jvm=$(sbt -batch -error -Dsbt.supershell=false -Dsbt.color=false 'export hkmc2PerfJVM/Runtime/fullClasspath' | tail -1)
dir=hkmc2Perf/bench/patterns/generated/compiled
java -Xss8M -Xmx4G -cp "$cp_jvm" hkmc2.perf.PerfMain compile 1 "$dir"/*.mls
node perf/run-patterns.mjs "$dir" 10 9 4 32 256 8192
node perf/run-pattern-spines.mjs "$dir" 10 9 8192
node perf/run-pattern-spines.mjs "$dir" 0 1 100000
```

The two spine commands use the prototype's standalone runner. It builds and
checks the trees iteratively, outside the timed region. Parity tests one odd
and one even tree with long left branches. Rewriting follows a long right
branch and checks identity for the unchanged root and every untouched sibling.
The direct compiler overflows the default Node stack on deep inputs.

## Local measurements

Node 26.13.0 on macOS arm64, default JS stack. Each time below is the median
of five fresh processes, each taking the median of nine samples after ten
warmups. The processes rotated through the implementations. Times are in
microseconds for a pair of parity checks or a single rewrite. Balanced inputs
have 8,192 leaves. Spines have depth 8,192.

| Workload | Direct | Iterative | Bounded |
| --- | ---: | ---: | ---: |
| Balanced parity | 284 | 1,384 | 281 |
| Balanced unchanged | 658 | 3,480 | 673 |
| Balanced one edit | 653 | 3,513 | 645 |
| Balanced all edited | 1,092 | 3,546 | 1,085 |
| Spine parity | overflow | 1,916 | 1,641 |
| Spine unchanged | overflow | 4,262 | 5,198 |
| Spine one edit | overflow | 4,326 | 4,347 |
| Spine all edited | overflow | 4,586 | 4,975 |

Both prototypes also passed the four spine checks at depth 100,000.
Deep timings varied across processes. For example, the bounded unchanged
rewrite ranged from 4.3 to 5.7 ms. The balanced results make a stronger
case for the bounded version, which stayed within 3% of direct recursion
on these four large balanced inputs.

The five generated benchmark modules totalled 322,203 bytes for direct
recursion, 345,937 for iterative traversal (+7%) and 436,822 for bounded
recursion (+36%). The bounded version also builds the matcher bodies three
times during compilation, once to discover calls and once per execution
mode. The 64-call budget is a prototype choice. JS stack capacity varies
with the engine, generated frame size and the caller's own stack use.


## Sharing matcher code

The original bounded compiler (`bed18263d0`) emits separate recursive
workers for shallow and deep calls. Each worker can contain its own copy
of a source transformation. Only one path executes per visit. Separate
entry points and result layouts can also duplicate code, even with the
direct compiler.

The shared-helper prototype (`c3fbf7923c`) keeps both workers. It shares
the code that transforms forced arguments, invokes pattern parameters,
combines eager Boolean labels and checks whether to reuse immutable nodes.
It keys transformations and constructor references by source identity.
Each worker decides when to force each argument. A shared function captures
no per-visit state, so sharing its code does not share the results of
different matches.

For a small example, compile the following module and count occurrences
of `1234567` in its JS output.

```mlscript
#lang(0.3.x)
open annotations.{ compile }
module Transform {
  data class Pair(first, second)
  pattern Sum = 0 => 0 | Pair(1, Sum as n) => n + 1234567
  fun sum(input) = if input is @compile Sum as n then n else -1
}
```

The direct and iterative builds each emitted four copies. Bounded recursion
emitted six. The shared helpers left two, one per compilation entry point.
In this small module the extra wrappers cost more than they saved. Its JS
grew from 23,076 bytes with bounded recursion to 27,377 bytes with sharing.
On the five benchmark modules, sharing eliminated 57,111 bytes, about half
the overhead of bounded recursion. Most of the savings came from Evaluator
and Parity. Rewrite grew by 32 bytes.

The [deferred sum](../hkmc2/shared/src/test/mlscript/slop/PatternApply.mls)
checks deep accumulation. The [guard tests](../hkmc2/shared/src/test/mlscript/slop/CompiledPatternEffects.mls)
check demand and evaluation counts, and the [rewrite tests](../hkmc2/shared/src/test/mlscript/slop/CompiledPatternReuse.mls)
check that untouched nodes keep their identity.

### Single-body alternatives

The standalone experiments used a single matcher body for eager class
patterns. Each branch could invoke a common continuation with its children's
results. Shallow branches called children directly. Deep branches either used
a generator to collect results or returned explicit child requests with
continuations to a loop. Both experiments kept generator-based forcing for
deep outputs. Groups with order-sensitive tests or unsupported field shapes
used the fully iterative matcher at every depth.

A control build kept the two workers for eager class groups and made the
same fallback choice for other groups. It shows how much of the apparent
saving came from giving up the direct path in those groups. All three
experiments shared source transformations. Factoring only transformations
out of the bounded workers saved zero bytes on these five modules.

### Compilation

Each JVM compiled the five files together ten times using fresh compiler
contexts. The warm figures take the median of the last five iterations and
then the median across three JVMs. CPU time and allocation cover the compiler
thread. The first compilation includes initialization inside the JVM. The two
batches ran under different machine loads, so compare each experiment with
the baselines from its own batch.

| Batch | Build | JS bytes | Overhead | First ms | Warm ms | Warm CPU ms | Warm MB |
| --- | --- | ---: | ---: | ---: | ---: | ---: | ---: |
| 1 | Direct | 322,203 | — | 2,309 | 397 | 375 | 893 |
| 1 | Bounded | 436,822 | 35.6% | 2,406 | 469 | 453 | 1,180 |
| 1 | Iterative | 345,937 | 7.4% | 2,347 | 431 | 395 | 946 |
| 1 | Control | 368,107 | 14.2% | 2,746 | 463 | 443 | 1,012 |
| 1 | One body with generators | 355,197 | 10.2% | 2,268 | 405 | 394 | 957 |
| 1 | One body with explicit continuations | 362,924 | 12.6% | 2,302 | 411 | 399 | 966 |
| 2 | Direct | 322,203 | — | 2,951 | 472 | 449 | 898 |
| 2 | Bounded | 436,822 | 35.6% | 3,271 | 674 | 645 | 1,186 |
| 2 | Shared helpers | 379,711 | 17.8% | 3,380 | 538 | 503 | 1,009 |

The shared build had lower median warm time and allocated about 15% less
than bounded recursion. Elapsed time was noisy. In batch 2 the three warm
process medians ranged from 491 to 1,039 ms for shared helpers and from
544 to 760 ms for bounded recursion.

### Runtime

The Node runs rotated through all seven variants. Sampling used the same
five-process protocol as above. Times are microseconds. The guard reads
a transformed recursive child, then the outer transformation uses it again.
The harness checks one transformation per level and none for a rejected
first field. The guard column uses depth 32 to exercise the shallow path.

| Build | Balanced parity | Balanced one edit | Guard | Spine parity | Spine one edit |
| --- | ---: | ---: | ---: | ---: | ---: |
| Direct | 307 | 783 | 4.39 | overflow | overflow |
| Bounded | 314 | 897 | 4.31 | 2,845 | 6,101 |
| Iterative | 1,519 | 4,584 | 11.88 | 2,842 | 5,523 |
| Control | 308 | 854 | 13.20 | 2,843 | 5,983 |
| One body with generators | 320 | 1,250 | 13.37 | 1,524 | 6,261 |
| One body with explicit continuations | 336 | 1,153 | 13.65 | 1,171 | 5,794 |
| Shared helpers | 318 | 819 | 3.55 | 1,330 | 6,061 |

Both single-body prototypes retained a fast path for eager class patterns
and completed the 100,000-level tree checks. Their shallow guarded matches
took about three times as long as bounded recursion, as did the control.
That cost comes from the fallback policy. These experiments do not establish
that continuations themselves require the slowdown. The shared helpers
preserve the direct path for every recursive group. They leave two copies
of the control flow and reduce the duplication of the work between calls.
