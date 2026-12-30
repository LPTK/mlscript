# An experimental recursive descent grammar for MLscript

The JVM and Scala.js compilers share the same [generated Scala sources](../hkmc2/shared/src/main/scala/hkmc2/syntax/descent/generated).
`DecentParser` runs the grammar written in MLscript, including for nested
groups, malformed input and imported compilation units. It consumes the
compiler lexer's bracketed tokens and produces `hkmc2.syntax.Tree`.
The separate [Java bootstrap example](java-backend.md#bootstrap-the-compiler-parser)
also exercises the original handwritten grammar.

## Try the grammar

Both platforms use the generated parser by default for `0.4.x`.
Earlier versions use the handwritten parser.
Each imported file chooses its own version. The
[version examples](../hkmc2/shared/src/test/mlscript/slop/descent/Versions.mls)
show calls across both versions in one compiler session.

```mlscript
#lang(0.4.x)
fun pair(a, b) = [a, b]
pair of { 1, 2 }
```

To try the grammar on earlier versions as well, set the fallback for the
whole session explicitly.

```scala
import hkmc2.*
import hkmc2.syntax.descent.DecentParser

given CompilerCtx = CompilerCtx.fresh(fs, paths, defaults, parserFactory = DecentParser)
new MLsCompiler(report.mkRaise).compileModule(file)
```

From the repository root, use the SBT shell to run the examples and draw the
grammar. Rendering uses Node and the railway library vendored with the parsing
example.

```text
ctest
sdtest slop/descent
hkmc2Bootstrap/testOnly hkmc2.syntax.DecentParserTest
hkmc2Bootstrap/runMain hkmc2.syntax.descent.GrammarDiagrams
```

Open `hkmc2Bootstrap/target/railways/index.html`. Follow a green box to its rule
or use the SVG link to open an individual diagram. The renderer reads the same
production tables as the parser. An optional directory argument changes the
output location.

## Regenerate the parser

Both compilers build the checked-in files directly. You can open them in
the IDE and set breakpoints. Edit the MLscript grammar, interpreter or
declarations to change the parser. Then run the following in the SBT shell.

```text
hkmc2Bootstrap/testOnly hkmc2.syntax.BootstrapSourcesTest
```

[BootstrapSourcesTest](../hkmc2Bootstrap/src/test/scala/hkmc2/syntax/BootstrapSourcesTest.scala)
calls the compiler API with the Java and Scala targets. The parser entry
point leaves the target open so the same source compiles to both languages.
The Scala build uses the package `hkmc2.syntax.descent.generated` so the
parser can access package-private syntax definitions.

Review and commit the resulting Git diff. Run `hkmc2AllTests/test` to compile
and exercise the refreshed sources. CI runs the regeneration tests and
reports stale files in its usual diff check.

The [worksheets](../hkmc2/shared/src/test/mlscript/slop/descent) use this
frontend for each input block. `:parseOnly` shows the trees and `:java` runs the
compiled program. The [bootstrap test](../hkmc2Bootstrap/src/test/scala/hkmc2/syntax/DecentParserTest.scala)
goes through a fresh compiler session, including the prelude and runtime.
It regenerates the grammar and interpreter, then compiles them with `javac`
against the Scala classes. The bootstrap project builds the
[checked-in Java examples](../hkmc2Bootstrap/src/main/java/mlscript/generated)
as ordinary sources.

## Reading a rule

[Grammar.mls](../hkmc2Bootstrap/src/main/mlscript/descent/Grammar.mls)
defines a restricted form of the [generalized Pratt grammar in the paper's artifact](https://drops.dagstuhl.de/entities/document/10.4230/DARTS.12.1.17).
Each syntax kind has two tables. A start consumes a terminal and constructs a
tree. A continuation consumes a terminal and extends the tree on its left.
A derived kind can override either role independently. For example,
`statement` adds declarations to `term` and `branch` adds `then` and `do` as
continuations. An ordinary term used as the body of a branch stops before
the next branch delimiter.

A `bare` term can start without an argument list. After a symbolic operator,
`(…)` and `[…]` apply to that operator, so `~(0) => 42` transforms the result
of the negated pattern. A prefix operand like `42` in `-42` starts a bare term.

```mlscript
val split: Tail = branch.at(bottom).maybe("else", term, bottom)
bare.prefix("if", split, Build.conditional)
bare.prefix("try", value.need("finally", term, bottom), Build.tryFinally)
```

A tail lists the operands still to parse. `at` begins a reference, `ref`
appends one, `opt` makes a reference optional and `need` or `maybe` puts a
required or optional keyword before an operand. An optional clause commits
when its marker matches. A missing operand after that marker is an error.
The innermost unfinished rule gets the first opportunity to consume a marker.
For example, `if a then if b then x else y` attaches the default to the inner
conditional. Indenting the whole inner conditional in the next example closes
it before the outer default.

```mlscript
if a then
  if b then x
else y
```

[Decent.mls](../hkmc2Bootstrap/src/main/mlscript/descent/Decent.mls) interprets
these tables with one private cursor. Reading a group saves the outer suffix
in the calling frame and restores it when the group finishes. A reference at
power `p` repeatedly takes continuations whose left power exceeds `p`. The
right operand's reference sets its own threshold. Symbolic operators use
the compiler's character precedences. This keeps chains of calls and left
associative operators iterative. Every successful choice consumes its leading
terminal before it can recurse.

A `delimited` production also says which continuations can follow its closing
bracket. For `of` the empty `complete` rule returns control to the caller.
For a conditional block, `consequent` admits `then` and `do`. This gives
`if {ready} then run() else wait()` a block condition, while `+ 3` in
`if {true then 1, else 0} + 3` adds to the result of the whole conditional.

The [compiler declarations](../hkmc2Bootstrap/src/main/mlscript/descent/hkmc2.mls)
name the compiler-facing data and actions.
[Rules.scala](../hkmc2/shared/src/main/scala/hkmc2/syntax/descent/Rules.scala)
represents productions, including their operand kinds and binding powers.
[Build.scala](../hkmc2/shared/src/main/scala/hkmc2/syntax/descent/Build.scala)
constructs the compiler's trees, including the singleton keyword types and
declarations that need the compilation unit's elaboration state. These actions
receive completed operands and have no cursor access.

## Layout and alternatives

[Layout preprocessing](../hkmc2/shared/src/main/scala/hkmc2/syntax/descent/Context.scala)
uses the lexer's balanced indentation groups. It removes spaces and comments,
collapses runs of newlines and treats a final `...` followed by another line
as an implicit group containing the remaining siblings. Explicit brackets
allow one enclosing indent for their contents.

* **Aligned lines** normally begin siblings. A required operand, a matching
  pending clause or an unambiguous continuation may cross the newline.
  An aligned `- x` starts a new expression because `-` also has a prefix role.
* **A deeper group** supplies a requested operand. After a complete operand,
  an indent beginning with an available continuation extends the preceding
  expression. Its operators keep their ordinary binding powers. For example,
  `a + b` followed by an indented `* c` means `a + (b * c)`.
* **Commas** separate siblings even when the next word could introduce a clause.
  Within a braced or indented list, a sibling newline can replace a comma,
  including when the first items share the line with the opening brace.
  An indent immediately after a comma lays out the rest of the list. Use
  `if a then b else c` or place `else c` on the next aligned line. In a list
  of branches, `else` can itself begin the final sibling.

The [branch](../hkmc2/shared/src/test/mlscript/slop/descent/Branches.mls)
and [layout](../hkmc2/shared/src/test/mlscript/slop/descent/Layout.mls)
examples show how these rules interact, including recovery at a separator.
For several tests on the same operand, put the alternatives after the operator.

```mlscript
if n ===
  0 then "zero"
  1 then "one"
  else "many"
```

This prototype deliberately leaves out unrestricted whitespace juxtaposition.
Use `f(x)` for a call and `f(x, y)` for several arguments. After `of`,
braces or indentation delimit a list of arguments. Write `f of { a, b }`
for `f(a, b)`. The comma in `f of a, b` separates `f(a)` from its sibling `b`.
For code shared with the handwritten parser, use parentheses or put the arguments
on separate indented lines. The handwritten parser treats the braces as one
argument. The [argument examples](../hkmc2/shared/src/test/mlscript/slop/descent/Arguments.mls)
show where each call ends.

For receiver-first calls, write `x |. foo(a, b, c)` using Predef's `|.`.
A [declaration](../hkmc2/shared/src/test/mlscript/slop/descent/Declarations.mls)
can give an operator an ordinary name, as in `fun (<+>) add(a, b) = a + b`.
The optional name belongs to the declaration head. This rule does not
introduce juxtaposition in expressions.

## Operator groups

The first operator determines which expression to its left the group extends.
A closing brace keeps every operator inside the group, even a weaker one.
In a value expression the arms form a chain. Each one works on the preceding
result. In a conditional they are alternatives that share one evaluation of
the left operand.

```mlscript
2 + 2 {as Int} * 3       // 12
2 + 2 {+ 1, + 1} * 3    // 18

fun classify(x) =
  if x
    < 0 then "negative"
    == 0 then "zero"
    else "positive"
```

A single hanging line keeps ordinary precedence. With several aligned
operators, each starts a fresh arm. For example, two lines `+ 1` and
`* 2` under `2` produce `6`. Indenting `* 2` under `+ 1` produces `4`.
In a chain, a weaker operator on the final line can return to the enclosing
expression. At an earlier boundary use parentheses to identify the common
operand.

The same binding powers apply to a split inside an unfinished test.

```mlscript
if 1 + 2
  * 3 == 7 then "first"
  * 4 == 9 then "second"
  else "neither"
```

Here the first arm tests `1 + (2 * 3) == 7`. If necessary, the second tests
`1 + (2 * 4) == 9`. Each input to `+` is evaluated once, from left to right.
Each attempted arm applies `+` to its own product. To compute the sum once
and multiply that sum by 3 or 4, write `if (1 + 2)`. An arm starting with
`+ 4` among the `*` arms would start outside the shared operand. Parenthesize
the sum or write out those tests separately.

In a conditional, `let` and `do` between tests run only if the preceding
tests fail. An arm can itself split, including after `and`. See the
[expression chains](../hkmc2/shared/src/test/mlscript/slop/descent/Continuations.mls)
and [conditional splits](../hkmc2/shared/src/test/mlscript/slop/descent/Splits.mls)
for nested operators, shared evaluation, indexing, and `while`.

## Selection and indexing

A [projection](../hkmc2/shared/src/test/mlscript/slop/descent/Projections.mls)
`x.Cls#m` selects one member. Type arguments, calls and further selections
extend the projected member, as in `x.Cls#m[Int](42).value`.
Use `Cls::m` to take the unbound method and `Cls::m(x, arg)` to pass an
explicit receiver. A space after `::` leaves it available as an operator,
as in `head :: tail`.

Use `r.field` for a named member, `r.(key)` for a computed key and `xs.[i]`
for array indexing. An explicit `(xs as dyn).[i]` lets the runtime index an
unknown receiver after its own bounds check. This frontend asks the lexer
to keep `!` separate from a following name. Only earlier language versions
accept the `r!field`, `r!(key)` and `xs![i]` spellings.

## Patterns

A pattern uses the ordinary expression operators. A pattern definition or a
branch can also start with `|` or `&`. The first marker introduces the chain,
and subsequent aligned markers combine the arms at their normal precedence.
An attached argument list belongs to an annotation. A gap ends its path,
so `@compile (P | Q) as x` annotates the grouped alternatives and binds `x`
to the result. The [pattern examples](../hkmc2/shared/src/test/mlscript/slop/descent/Patterns.mls)
exercise these rules with guards, transformations, tuple spreads, records
and recursive string patterns.

## Effects

An arrow takes a result and an optional `!` clause. Both operands admit
unions and intersections. The lexer keeps `!` separate in `T!E` as well as
`T ! E`. Use a space before a symbolic operand, as in `! ~E`, because
consecutive operator characters form one token.

| Type | Interpretation |
| --- | --- |
| `S -> T \| U ! E \| F` | Result `T \| U` and effect `E \| F` |
| `(S -> T ! E) \| F` | Union of a function type and `F` |
| `A -> B -> C ! E` | The second call has effect `E` |
| `A -> (B -> C) ! E` | The first call has effect `E` |

The usual clause rule gives the nearest unfinished arrow the first chance
to consume `!`. Use `S -> T ! E` in this frontend and `S ->{E} T` in
the handwritten frontend. Both produce the same effect annotation for elaboration.
The [type examples](../hkmc2/shared/src/test/mlscript/slop/descent/Effects.mls)
include quantified and higher-order functions. The [handler examples](../hkmc2/shared/src/test/mlscript/slop/descent/Handlers.mls)
exercise resumption, early exit and a nested call to an outer handler.

The grammar is experimental and omits quasiquotation. A successful parse
alone does not guarantee the same tree or semantics as the handwritten parser.
The [initial readiness report](decent-parser-readiness.md) compares both
frontends before the shared library migrations. The
[UCS and library results](decent-parser-ucs.md) describe the follow-up run.
