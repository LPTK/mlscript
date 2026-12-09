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

Lowering also snapshots mutable receiver bindings, including live JavaScript
imports. The JS emitter can remove `tmp = x` when every use of `tmp` can
read the captured value directly from `x`. For an ordinary local, this can
produce `[x, x]` or a conditional read such as `flag && x`. If a call can
reassign `x` between two uses, the temporary preserves its earlier value.
The emitter only folds an import snapshot into a single eager read because
an import can throw during cyclic module initialization. A getter, spread,
or write to the source binding can also require a snapshot. This gives
`Rendering.render(l.value)` its native evaluation order. In
`[Foreign, Foreign.swap(), Foreign]`, the first element keeps its snapshot
because the call can rebind the export before the array is built.

For `super.run(arg)`, the IR records the original receiver and the parent
where lookup starts. The JS emitter uses native `super` when both operands
match the enclosing method. In a local function or an inlined body with a
different lexical context, it reads `Reflect.get(parent.prototype, key, receiver)`
and invokes the result with that receiver using the same built-in. This
fallback uses the declared parent if host code reparents the prototype.
