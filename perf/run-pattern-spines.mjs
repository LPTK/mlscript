// node perf/run-pattern-spines.mjs <compiled module directory> <warmup> <samples> <depth>
// Use the same compiled modules as run-patterns.mjs. Time only the matches.
// Keep construction and checks iterative so the harness has no depth limit.
import assert from "node:assert/strict";
import { resolve } from "node:path";
import { pathToFileURL } from "node:url";

const [dir, warmup, samples, depth] = process.argv.slice(2);
const n = Number(depth);
assert(Number.isSafeInteger(n) && n > 0);
assert(Number.isSafeInteger(Number(warmup)) && Number(warmup) >= 0);
assert(Number.isSafeInteger(Number(samples)) && Number(samples) > 0);
const load = async name => (await import(pathToFileURL(resolve(dir, name + ".mjs")))).default;
const parity = await load("Parity");
const rewrite = await load("Rewrite");

let odd = parity.A, even = parity.B;
const kept = rewrite.Leaf(2), edit = rewrite.Leaf(0);
let sparse = edit, unchanged = kept, dense = edit;
for (let i = 0; i < n; ++i) {
  odd = parity.Node(odd, parity.B, parity.B);
  even = parity.Node(even, parity.B, parity.B);
  sparse = rewrite.Fork(kept, sparse);
  unchanged = rewrite.Fork(kept, unchanged);
  dense = rewrite.Fork(edit, dense);
}

function measure(run, check) {
  const times = [];
  for (let i = -Number(warmup); i < Number(samples); ++i) {
    const start = performance.now();
    const result = run();
    const elapsed = performance.now() - start;
    check(result);
    if (i >= 0) times.push(elapsed * 1000);
  }
  return times;
}

function checkRewrite(root, all) {
  for (let i = 0; i < n; ++i) {
    if (all) assert.equal(root.left.value, 1);
    else assert.equal(root.left === kept, true);
    root = root.right;
  }
  assert.equal(root.value, 1);
}

console.log(JSON.stringify({
  parity: measure(() => Number(parity.odd(odd)) - Number(parity.odd(even)),
    difference => assert.equal(difference, 1)),
  unchanged: measure(() => rewrite.normalize(unchanged), root => assert.equal(root === unchanged, true)),
  sparse: measure(() => rewrite.normalize(sparse), root => checkRewrite(root, false)),
  dense: measure(() => rewrite.normalize(dense), root => checkRewrite(root, true)),
}));
