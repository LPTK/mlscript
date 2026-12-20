# Stack-safe compiled pattern experiments

The JS compiler groups mutually recursive matchers. In each group the iterative
version yields child iterators to a loop, which sends each completed result to
its suspended parent. A delayed transformation or rebuild can suspend in the
same way. The ordinary nullary thunk and the iterator share one cache. A failed
guard can leave a subtree entirely unforced.

The bounded version emits a second copy of the recursive bodies. Each branch
can make 64 direct calls before passing the next input to the loop. A suspended
test captures the remaining budget. This keeps direct calls on balanced trees
and avoids retrying work or replaying effects at the transition. Both versions
use heap space proportional to the active depth in the loop, in addition to
the match results. Neither changes fixed-point machines, Wasm, or recursion in
user code.

## Reproducing the comparison

Use `04805682c2` as the direct compiler baseline. On the prototype, set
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
