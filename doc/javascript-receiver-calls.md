# JavaScript receiver calls

In `obj.run(effect())`, JavaScript reads `obj.run` before it evaluates
`effect()`, then calls the function it read with `obj` as `this`. A getter
can observe the order, and the argument can replace the property. HKMC2's
`Lowering.lowerReceiverCall` keeps `obj.run(arg)` when the lookup can stay
on the call. When argument preparation must follow the lookup, the generated
JavaScript has this shape.

```js
const method = obj.run;
const arg = effect();
globalThis.Function.prototype.call.call(method, obj, arg);
```

The outer `call` invokes the built-in `Function.prototype.call` with
`method` as its own `this`. The built-in then invokes `method` with
`obj` as the receiver. This preserves two properties of a source call.
A function can have its own property named `call`, and an ordinary object
with a method named `call` still raises a `TypeError` when used as the
callee. Emitting `method.call(obj, arg)` would dispatch to that property.
`Reflect.apply(method, obj, [arg])` also preserves both properties, but
requires building an argument array in the generated code. The built-in
`call` takes positional and spread arguments directly. Generated code
assumes the standard JavaScript intrinsics are intact.

Lowering snapshots mutable receiver bindings, including live JavaScript
imports. `BlockSimplifier` can substitute the source binding at a use where
it still holds the captured value. For an ordinary local, this can produce
`[x, x]` or a conditional read such as `flag && x`. An import read can
throw during cyclic module initialization, so it must occur eagerly.
A getter, spread, or write to the source binding can end the substitution.
This gives `Rendering.render(l.value)` its native evaluation order. In
`[Foreign, Foreign.swap(), Foreign]`, the first element keeps its snapshot
because the call can rebind the export before the array is built.

For a checked `obj.tag`, `runtime.checkSelect(tmp.tag, "tag", tmp)` uses
the same receiver for the field read and the subsequent method-marker check.
Lowering evaluates a compound receiver once. Copy propagation keeps the
temporary if the getter could reassign the original binding. The selection
carries its definition's check setting through inlining.

Array reads use ordinary operand lowering. For `xs.[i]`, if the getter for
`xs.at` could reassign `i`, copy propagation keeps the index temporary
and the emitter produces `xs.at(tmp)`. A stable field can stay on the call
as in `xs.at(key.index)`, where JavaScript looks up `at` first. A stable
receiver field can likewise stay on the call. In `holder.xs.[key.index]`,
if `index` is a getter, it runs before the read of the stable `holder.xs`.

For `super.run(arg)`, the IR records the original receiver and the parent
where lookup starts. The JS emitter uses native `super` when both operands
match the enclosing method. In a local function or an inlined body with a
different lexical context, it reads `Reflect.get(parent.prototype, key, receiver)`
and invokes the result with that receiver using the same built-in. This
fallback uses the declared parent if host code reparents the prototype.
