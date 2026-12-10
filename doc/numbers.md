# Numbers

MLscript has two classes of general-purpose numbers: `Int`, whose values are the unbounded integers,
and `Num`, which extends it with the values of IEEE 754 double-precision floats (`Float64`s) that
are not `Int`s. Their semantics are the same on every backend, except that errors throw exceptions
on JavaScript and trap on WebAssembly (Wasm). This document describes those
semantics, how the JavaScript and WebAssembly backends represent the numbers, and why the design is
the way it is, including the alternatives that were considered and set aside.

The fixed-size number types (`Int31`, `Int32`, `Int64`, `UInt32`, `UInt64`, `Float32`, `Float64`)
are separate: their values are unboxed machine numbers on Wasm, and this document mentions them only
where they meet `Int` and `Num`.


## Semantics

### The values

An `Int` is an integer of any size. A `Num` is an `Int` or one of the following `Float64` values:

* a number that is not integral, such as `0.5`;
* an integral number beyond the *safe integers*, the integers of magnitude at most 2^53 - 1, such as
  `1e20`;
* an infinity, or NaN;
* the negative zero (see [The negative zero](#the-negative-zero)).

So a `Float64` that is a safe integer other than the negative zero *is* an `Int`: `4 / 2` gives the
`Int` 2, and `2.0 is Int` holds. As in JavaScript, each number has a single value: there is no
floating-point 2 distinct from the `Int` 2.

An integral `Float64` beyond the safe integers is not an `Int`, because it differs from the `Int` of
the same integer. `1e20` and `100000000000000000000` are different values, and
`1e20 === 100000000000000000000` is false, as `1e20 === 100000000000000000000n` is in JavaScript.

### The operators

| Expression | Result |
|---|---|
| `a + b`, `a - b`, `a * b` on two `Int`s | The exact `Int`. |
| `-a`, `+a` on an `Int` | The exact `Int`. |
| `a / b` | The `Num` of the quotient of the `Float64`s of `a` and `b`: `7 / 2` is `3.5`, `6 / 3` is the `Int` 2. |
| `a % b` | The remainder, with the sign of the dividend; exact, and NaN for a zero divisor. |
| `Int.div(a, b)` | The exact quotient of two `Int`s, rounded toward zero (see below). |
| Arithmetic with an operand that is a `Num` but not an `Int` | The `Num` of the result on `Float64`s, where an `Int` operand is rounded to its nearest `Float64`, with ties to even. |
| `<`, `<=`, `>`, `>=` | The exact comparison, including between a large `Int` and a `Float64`. Every comparison with NaN fails. |
| `===`, `!==` | Equality of numbers: `Int`s are equal when they are the same integer, and `Num`s when their `Float64`s are equal, so NaN differs from itself and `0 === -0`. An `Int` beyond the safe integers never equals a `Float64`. |

`Int.div(a, b)` satisfies `Int.div(a, b) * b + a % b === a`. On JavaScript, it throws a `RangeError`
when the divisor is zero, and a `TypeError` when an operand is not an `Int`; on Wasm, it traps in both
cases. It can only be called, not used as a function value, like the other functions that the
compiler maps to the runtime (such as `js.bitand`).

The arithmetic operators reject strings, except that `+` concatenates two strings: `"a" + 1` throws a
`TypeError` on JavaScript and traps on Wasm, and code that builds a string writes
`"a" + String(1)`.

The type checker's view of the operators follows these rules (see `BuiltinOperatorResults.scala`):
`+`, `-`, `*` and unary `-` on `Int`s give `Int`s, while `/` and `%` give `Num`s, because division
produces fractions and a remainder by zero is NaN.

### Literals

An `Int` literal denotes its integer, of any size.

A decimal literal, such as `0.5` or `1e300`, denotes the `Float64` nearest to it, which is an `Int`
when it is a safe integer. No literal denotes the negative zero: `-0.0` is the negation of the `Int`
0, which is 0.

The compiler compares number literals by the numbers they denote (`Literal.sameValue` and
`Literal.decimalInt` in `syntax/Tree.scala`). Constant folding gives `2.0 === 2` and
`0.1 === 0.10000000000000001` as true, and the pattern `2.0` matches the `Int` 2.

The literals of the fixed-size types are written as applications, such as `Int32(42)` and
`Float64(0.5)`. Their `value` field converts them to an `Int` or a `Num`.

### Patterns

* `x is Int` and `x is Num` test the classes above. A `Num` that is not an `Int` is not an `Object`.
* On Wasm, `x is Int31` tests for an `Int` that fits in 31 bits, which is an `i31ref`.
* A number literal pattern matches the number that the literal denotes, as `===` does, so the
  pattern `0` also matches the negative zero.

Pattern normalization (`compareCasePattern` and `areProvablyDisjoint` in
`semantics/ucs/Normalization.scala`) relies on these rules to drop branches. A number literal pattern
implies `Num`, implies `Int` when the literal denotes a safe integer other than zero, and implies
`Int31` when that integer also fits in 31 bits. A zero literal pattern overlaps `Int` and `Int31`
without implying them, because the negative zero matches it.


## Representations

Both backends give each number a single representation, so equality and the comparisons need no
normalization: on JavaScript, they are the native operators, and on Wasm, two `i31ref`s compare with
`ref.eq` and `Int32` comparisons.

### JavaScript

* An `Int` is a JavaScript number when it is a safe integer, and a BigInt otherwise.
* A `Num` that is not an `Int` is a JavaScript number.
* `Int` literals beyond the safe integers compile to BigInt literals, such as `100000000000000000000n`.

The arithmetic operators compile to functions of the runtime (`runtime.plus`, `minus`, `times`,
`div`, `mod`, `neg` and `pos`, in `RuntimeJS.mjs`), which align their operands, and `Int.div`
compiles to `runtime.intDiv`:

* On two numbers, an operator applies the JavaScript operator, and recomputes on BigInts only when
  both operands are `Int`s and the result leaves the safe integers. It gives the `Int` zero where the
  JavaScript operator gives the negative zero for `Int` operands (see
  [The negative zero](#the-negative-zero)).
* An `Int` operation whose result reenters the safe integers converts it back to a number
  (`intOfBigInt`), so the representation stays canonical.
* An operation of a BigInt `Int` with a number that is not an `Int` converts the BigInt to a number.

`is Int` and `is Num` compile to `runtime.isInt` and `runtime.isNum`.

`JSBuilder.arithmeticFunction` keeps the JavaScript operators in three cases:

* where an operand is statically of a fixed-size number type;
* where an operand is statically of the `BigInt` type;
* for `+` on two operands that are statically `Str`s.

### WebAssembly

* An `Int` is an `i31ref` when it fits in 31 bits.
* Otherwise, it is an instance of the runtime class `BoxedInt`, which holds a sign and a magnitude:
  an `Int32Array` of unsigned 32-bit digits, least significant first.
* A `Num` that is not an `Int` is an instance of the runtime class `BoxedFloat`, which holds its
  `Float64`.
* The function `numOfFloat` converts a `Float64` to its `Num`, choosing the `Int` representation for
  a safe integer. So a `BoxedFloat` never holds a safe integer, except the negative zero.
* The unboxed forms of floats are the fixed-size types: `Float64(0.5)` is an `f64`, and its `value`
  is its `Num`.

The operators are functions of the runtime module, `RuntimeWasmCore.mls` (`plus_impl`, `div_impl`,
`intDiv`, and so on):

* Their fast path handles two `i31ref`s with an `Int32` operation, which cannot overflow on 31-bit
  operands, and boxes a result outside the `i31ref` range.
* Otherwise, they compute on magnitudes, or on `Float64`s when an operand is a `BoxedFloat`.
* Converting a `BoxedInt` to a `Float64` (`floatOfMagnitude`) rounds correctly, with ties to even,
  as JavaScript converts a BigInt.
* Comparisons of a `BoxedInt` with a `Float64` are exact (`compareNums`, `compareIntWithFloat`).
* The remainder of `Float64`s is exact (`floatRemainder`).

The host sees the JavaScript representation. `hostValue` in `RuntimeWasm.mls` converts a `BoxedInt`
to a number or a BigInt, and a `BoxedFloat` to a number.


## The negative zero

The negative zero is a `Num` but not an `Int`, on both backends:

* **Operations on `Float64`s produce it** as IEEE 754 specifies: `0 / -3`, `(-1.5) % 0.5`,
  `0.5 * (0 / -1)`. So `1 / (0 / -3)` is `-Infinity` on both backends.
* **Operations on `Int`s never produce it:** `0 * -1`, `(0 - 4) % 2`, `-0` and `Int.div(0, -5)` all
  give the `Int` 0, and so does negating the negative zero.
* **It is not an `Int`:** `(0 / -1) is Int` is false, and `Int.div` rejects it.
* **It equals zero:** `0 === -0` holds, the comparisons treat it as zero, and the pattern `0` matches
  it.
* **It renders as `-0`.**

### Why

JavaScript numbers distinguish the two zeros, and an `i31ref` cannot hold the negative one. If Wasm
turned every zero into the `Int` 0, the results of float operations would differ between the
backends, as with `1 / (0 / -3)`. Three designs were considered:

* **Erase the negative zero everywhere.** JavaScript would have to normalize the result of every
  float operation, and values from JavaScript APIs (such as `Math.round(-0.2)`) would still bring it
  in. It also breaks IEEE 754 semantics that some numeric code relies on, such as the sign of
  `1 / x` and the result of `Math.atan2`.
* **Make it an `Int`.** On Wasm, it would have to be a boxed float that every exact-integer path
  accepts: the `Int` test, the narrowing of values to `Int`, `Int.div`, and the magnitude arithmetic
  of `BoxedInt`s.
* **Make it a `Num` that is not an `Int`.** This was chosen. It fits the Wasm invariant that a
  `BoxedFloat` holds no `Int`, and it keeps the result types of the operators, provided that no
  operation on `Int`s produces it. On JavaScript, the only operations that can produce it from
  `Int`s are `*`, `%`, unary minus and the division in `Int.div`, and the runtime functions give the
  `Int` zero instead. On Wasm, the `Int` operations compute on `Int32`s and magnitudes, which have a
  single zero.

### Costs

* On JavaScript:
  * `runtime.times` and `runtime.mod` check their operands when the result is zero.
  * Unary minus calls `runtime.neg`, which computes `0 - x` on numbers, instead of using the native
    operator.
  * `is Int` adds a check for zero.
* On Wasm:
  * The zero literal pattern also tests for a `BoxedFloat`, after the `i31ref` test fails.
  * `eq_impl` compares a `BoxedFloat` with an `i31ref` numerically.
* Pattern normalization cannot drop an `Int` test after a `0` pattern, nor a `0` branch after an
  `Int` branch.


## Design decisions

### A hybrid representation on JavaScript

Representing every `Int` as a BigInt would make arithmetic much slower. It would also require
conversions at most calls of JavaScript APIs, which take numbers for indices, lengths and `Math`
functions. With the hybrid representation, the `Int`s that fit in a number, which are most of them
in practice, are numbers, and pass to JavaScript APIs without conversion. A large `Int` must be
converted explicitly, with `Number(x)`, which gives the nearest number, and calling `Math.sqrt` on a
BigInt throws a `TypeError`.

### One representation per value

Equality on JavaScript is `===`, which distinguishes `2` from `2n`, so a canonical representation
makes `===` and the comparisons native. The same holds on Wasm, where two `i31ref`s compare with
`ref.eq` and only two `BoxedInt`s need a comparison of magnitudes. Because of this rule, operators
convert their results back to the smaller representation when it can hold them. It is also why
decimal literals and `Float64` values that are safe integers are `Int`s.

### `Int` extends `Num`

Making `Int` unrelated to `Num` could only pay off if arithmetic on `Num`s could use the native
JavaScript operators. But a `Num` can be an `Int`, which may be a BigInt that the JavaScript
operators reject in a mix with numbers, so the operators need the aligning runtime functions either
way. `Int extends Num` keeps the usual subtyping of integers in arithmetic code at no extra cost.

### `/` gives a `Num`

Division gives the `Float64` quotient, as in JavaScript, so `7 / 2` is `3.5`. An exact `Rat`
(rational) type, declared in the prelude and implemented by each runtime, was considered for the
result of `/`, and set aside as a possible extension. Exact integer division is `Int.div`. Its
quotient rounds toward zero, consistently with `%`, whose remainder has the sign of the dividend.

Because `/` converts its operands to `Float64`s, it is inexact on `Int`s beyond 2^53, and gives an
infinity or NaN for `Int`s beyond the range of `Float64`s. `Int.div` is exact on all `Int`s.

### A remainder by zero is NaN

JavaScript gives NaN for a remainder of numbers by zero, and throws for a remainder of BigInts by
zero. Both backends give NaN for every remainder by zero, so the result does not depend on the size
of the dividend.

### Strings are rejected

All arithmetic operators go through runtime functions anyway, so rejecting strings costs nothing on
the fast path of numbers, and catches implicit conversions in concatenations. Concatenating two
strings with `+` remains allowed.

### No higher-order functions in the runtime

The runtime's arithmetic functions run on every operation, so they avoid closures and higher-order
functions, and handle each case with plain branches.


## Limitations and possible follow-ups

* **Values of type `BigInt`.** The `BigInt` type has JavaScript semantics. A BigInt within the safe
  integers is a value of type `BigInt` but not an `Int`, and the runtime functions apply the
  JavaScript operators to it, which reject a mix with numbers. A large `Int` is a BigInt, so it
  matches `is BigInt` on JavaScript. Where an operand is statically known to be a `BigInt`, the
  compiler keeps the JavaScript operator. So the result of an operation on a BigInt beyond the safe
  integers depends on whether its type is known statically, which can change with inlining.
* **`Int.div` is not a function value.** `let f = Int.div` is a compile-time error; write
  `(a, b) => Int.div(a, b)`.
* **Division of `BoxedInt`s on Wasm** uses binary long division (`magnitudeDivide`), in time
  proportional to the product of the lengths of the operands times 32. Knuth's algorithm D would
  divide one digit at a time.
* **Resolution in the Wasm runtime.** `RuntimeWasmCore.mls` defines no module named after the file,
  so the resolver infers the representations of the variables of its functions only from the calls
  in that file. Compiled code and the host call the operators, so the operators cannot destructure an
  unboxed `Float64` field from an untyped parameter. They read it with `floatOf` or from a parameter
  of type `BoxedFloat` instead.


## Where things are

| What | Where |
|---|---|
| Declarations of `Int`, `Num`, `Int.div` and the fixed-size types | `hkmc2/shared/src/test/mlscript/decls/Prelude.mls` |
| JavaScript runtime functions | `hkmc2/shared/src/test/mlscript-compile/RuntimeJS.mjs`, re-exported by `Runtime.mls` |
| JavaScript operator lowering and literals | `JSBuilder.arithmeticFunction` and `JSBuilder.literal` |
| Wasm runtime | `hkmc2/shared/src/test/mlscript-compile/RuntimeWasmCore.mls` |
| Wasm host conversions | `hostValue` in `hkmc2/shared/src/test/mlscript-compile/RuntimeWasm.mls` |
| Wasm runtime symbols, operators and intrinsics | `WasmRuntimeSymbols` in `codegen/wasm/text/FileModule.scala` |
| Wasm literals and number patterns | `WatBuilder` (`decLiteral`, `intLiteral`, `Case.Lit` and class patterns) |
| Runtime intrinsics such as `Int.div` | `SpecialBuiltin.RuntimeIntrinsic` in `codegen/Lowering.scala` |
| Literal comparison and the safe integers | `object Literal` in `syntax/Tree.scala` |
| Constant folding | `Call.evalBuiltin` in `codegen/Block.scala` |
| Pattern normalization | `compareCasePattern` and `areProvablyDisjoint` in `semantics/ucs/Normalization.scala` |
| Result types of the operators | `semantics/BuiltinOperatorResults.scala` |
| Rendering of numbers | `hkmc2/shared/src/test/mlscript-compile/Rendering.mls` |
| Tests on JavaScript | `hkmc2/shared/src/test/mlscript/slop/UnboundedInts.mls` |
| Tests on Wasm | `hkmc2/shared/src/test/mlscript/slop/wasm/UnboundedInts.mls` and `slop/wasm/MachineNumLiterals.mls` |
