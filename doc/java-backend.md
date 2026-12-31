# Java backend

The Java target of hkmc2 emits source files in the `mlscript.generated` package.
The generated code needs a JDK 17 or newer and the small `MlsRuntime.java` file
that accompanies each build. The runtime itself has no Scala dependency.

## Compile a module

Select the target on the entry point. For example, save this as `Example.mls`.

```mlscript
#lang(0.3.x)
#config(target: Java)

class Box[T](val value: T) {
  fun get(): T = value
}

fun unbox[T](b: Box[T]): T = b.get()
```

Call `MLsCompiler.compileModule` with the source path. A successful request writes
`ExampleModule.java`, the runtime, and the transitive MLscript source dependencies
under `.mls-build/<profile>/Example/` in the output directory. A cached request
also restores missing outputs. The return value indicates whether source generation
succeeded. Compile the generated files together with `javac -d <classes>`.
Use a separate output directory per entry point. The backend rejects inputs in
one graph whose names would map to the same Java file.

A Java caller can use the exported generic types directly.

```java
import mlscript.generated.ExampleModule;
import mlscript.generated.ExampleModule.Box;

class Consumer {
  static int answer() {
    Box<Integer> box = new Box<>(42);
    return ExampleModule.unbox(box);
  }
}
```

The outer class holds the top-level functions and values. Classes and standalone
modules become nested static classes. Using a nested class also initializes the
enclosing module, including side-effecting imports. A graph shares one class per
imported source, even when several paths reach it.

## Emit Scala 3

To emit Scala for the JVM or Scala.js, select the Scala target in
`Example.mls` and call `MLsCompiler.compileModule` as above.

```mlscript
#config(target: Scala)
```

The Java and Scala targets share lowering, declaration processing and the
walk over the optimized IR. Each target has its own cache profile and
output directory. Compile the resulting `.scala` files together, including
`MlsRuntime.scala`. The default package is `mlscript.scalagen`. A host
compiling an unpinned entry point can choose the package by setting
`target = CompilationTarget.Scala("my.generated.code")` in its `Config`.

A Scala caller can use the generic interface of the example above.

```scala
import mlscript.scalagen.ExampleModule
val box = new ExampleModule.Box("hello")
val value: String = ExampleModule.unbox(box)
```

Public signatures keep representable type arguments. For erased locals
of both generated and external classes, Scala uses a private type member `??` with
bounds `>: Any <: Nothing`. These contradictory bounds let Scala accept
any element type in either direction, even under an invariant constructor.
For example, the generated code can pass two cells to each other's setters.

```scala
import mlsErasure.??
val a: Cell[??] = new Cell(42)
val b: Cell[??] = new Cell("text")
a.put(b)
b.put(a)
```

The emitter uses `??` only as a type argument inside generated code.
The stable path `mlsErasure` has a null value and must never be evaluated.
This technique relies on scalac accepting those bounds. It provides the
same unchecked access as a Java raw type. A field write or method call on
a typed receiver can use a type ascription such as `(c: Cell[??]).put(x)`.
A value arriving as `Any` needs a runtime cast to the outer class.

Missing public type arguments and type tests use `?`.

Use `F: [Type] -> Type` in a class or function header to declare a unary
type constructor. Plain parameters such as `A` have kind `Type`. The
[Scala declarations](../hkmc2Bootstrap/src/main/mlscript/scala.mls)
use this distinction for the collection constructor in `SeqOps`.

```mlscript
open class SeqOps[A, CC: [Type] -> Type, C] extends IterableOnce[A]
fun keep[F: [Type] -> Type, A](value: F[A]): F[A] = value
```

Scala emits `def keep[F[_], A](value: F[A]): F[A]`. In a signature such
as `SeqOps[A, List, List[A]]`, the second argument stays unapplied.
An erased local has type `SeqOps[??, [_] =>> ??, ??]`. The type lambda
accepts one argument and returns the erasure witness. Java approximates
an abstract application `F[A]` by its erased type, usually `Object`.

A constructor can take several arguments or other constructors. Its
parameters can specify variance and bounds. For example, the Scala
emitter translates the following declarations to `F[-_, +_]`,
`H[_[_], _]` and `C >: B <: A` respectively.

```mlscript
class Transform[F: [in Type, out Type] -> Type]
class Family[H: [[Type] -> Type, Type] -> Type]
class Between[A, B extends A, C restricts B extends A]
```

The inputs in `F: [Type, Int] -> Int` are signatures. Each name,
including the result `Int`, resolves in the surrounding scope. Signatures
and bounds can refer to later parameters in the same list. `Type` is a
virtual abstract class declared in the Prelude. Local declarations can
shadow it. It has no runtime value.

The elaborator records the declared signatures. The MLscript type checker
does not yet infer kinds or check type arguments against their declared
signatures and bounds.

The Scala emitter preserves the arity, variance and bounds it can express.
For example, it translates `F: [Type, Int] -> Int` to `F[_, _]`. Scala
checks the constraints in that generated interface.

The [interop example](../hkmc2Bootstrap/src/test/mlscript/Interop.mls)
and its [Scala caller](../hkmc2Bootstrap/src/test/scala/hkmc2/ScalaInteropTest.scala)
exercise these boundaries in `hkmc2Bootstrap/test`. To update the compiler's
checked-in Scala sources, follow the [parser regeneration instructions](decent-parser.md#regenerate-the-parser).

Host declarations must match the Scala API on the target platform. Use
`fun empty[A]: Option[A]` for a parameterless method and preserve separate
argument lists for curried methods. The Java emitter calls the corresponding
JVM methods with parentheses and flattens their argument lists.

## Signatures and representations

The backend keeps type parameters on classes, methods, constructors and fields
when their source type has the same erasure as the optimized MIR slot. An
unrepresentable type argument can become `?`, and a whole slot can use a raw type
or `Object`. The emitter needs no `@export` annotation. Type parameter bounds and
variance have no general translation in this prototype. The generic API describes
the intended use of values. It does not add runtime checks for type arguments.

Locals use erased Java types. The emitter uses the types visible to `javac` for
parameters, `this` and member reads. For example, `b.get()` on a `Box<T>` already
returns `T`. On a raw `Box` the same call returns `Object` and may need a cast.
Writing an erased value through a parameterized receiver can require a cast
of the receiver to its raw class. The [cast worksheet](../hkmc2/shared/src/test/mlscript/slop/java/Casts.mls)
shows both reads and writes.

The emitter uses a direct narrowing cast where Java allows one. A conversion
through `Object` preserves the runtime check between unrelated classes. Boxed
numeric and Boolean slots can hold `null` for missing arguments. Calls fill
each parameter list's optional slots before flattening it.
The Wasm and Java backends share declaration discovery, preserved bindings,
parent constructor splitting, handling of bottom-typed operands and checks for
the fixed parameter layouts of overrides.

## Use existing JVM classes

Describe the Java-visible members in a separate MLscript file. For example,
the [JDK declarations](../hkmc2/shared/src/test-fixtures/java/java.mls) include
the following subset of `java.lang`.

```mlscript
#lang(0.3.x)

declare module java {
  module lang {
    module Integer {
      fun parseInt(value: Str): Int
      val SIZE: Int
    }
    class StringBuilder {
      constructor(text: Str)
      fun length: Int
      fun toString(): Str
    }
  }
}
```

Import the file by its MLscript path. A local alias does not change the
qualified names in the Java output.

```mlscript
import "./java.mls" as jdk
open jdk.lang.{ Integer, StringBuilder }
fun parse(s: StringBuilder): Int = Integer.parseInt(s.toString())
```

Within a `declare module`, nested modules name packages or static members,
classes name JVM types, and an `object` denotes a Scala singleton accessed
through `MODULE$`. Declare a field with `val` and a zero-argument accessor
with a parameterless `fun`. Call methods returning `void` as statements.
A declarations-only file with no runtime dependencies needs no Java wrapper.

The declarations describe the interface visible to MLscript. Put the actual
classes on the class path for both `javac` and the JVM. The backend uses
ordinary Java calls and relies on `javac` to check that the members exist
and the calls type-check. See the [declaration worksheet](../hkmc2/shared/src/test/mlscript/slop/java/Declarations.mls)
for the resulting Java, including a type alias for `ArrayList<Integer>`.

## Worksheets

Run the following in the SBT shell from the repository root.

```text
ctest
sdtest slop/java
```

The [Java worksheets](../hkmc2/shared/src/test/mlscript/slop/java) start with
`:.` to inherit `:java` and `#lang(0.4.x)` from the directory configuration.
Use `:sjava` to inspect the generated source for a block. The runner calls the
JDK compiler, loads new classes in the same worksheet class loader, and checks
`:expect`, `:ge` and `:re`. Earlier blocks retain their objects and mutations.
Each worksheet gets an isolated class loader and temporary directory.

## Scope

This is a prototype for resolved, statically named code. It supports classes,
abstract and virtual methods, simple parent constructor calls, modules, tuples,
pattern tests, loops, exceptions and calls to named functions. Ordinary integer
literals must fit in a signed 32-bit integer. Integer arithmetic has limited range
and integer division truncates. Numeric operations and the standard library have
partial coverage.

The backend cannot yet translate arbitrary closures, records, variadic or spread
arguments, class companions, virtual fields, computed member names, asynchronous
functions or JavaScript imports. Some unsupported programs produce a backend
diagnostic, while others fail at Java compilation. Check both results before
loading generated classes.

## Bootstrap the compiler parser

The [experimental grammar](decent-parser.md) provides a second frontend with
its own MLscript cursor and syntax rules. The compatibility frontend below
shares the Scala parser's existing grammar.

Run `hkmc2Bootstrap/test` in SBT. The project compiles the
[checked-in Java sources](../hkmc2Bootstrap/src/main/java/mlscript/generated) alongside
[BootstrapParser.scala](../hkmc2Bootstrap/src/main/scala/hkmc2/syntax/BootstrapParser.scala).
The generated Java calls Scala APIs in
[hkmc2ParserSupport](../hkmc2ParserSupport/src/main/scala/hkmc2/syntax).
Building those APIs first keeps them visible to incremental Java compilation.
Bloop can otherwise put empty files for invalidated Scala classes ahead of
their replacements on the classpath of a forked `javac`.

The MLscript parser imports [hkmc2.mls](../hkmc2Bootstrap/src/main/mlscript/hkmc2.mls)
and [scala.mls](../hkmc2Bootstrap/src/main/mlscript/scala.mls). These files
declare the compiler and Scala library types that the grammar uses. For example,
`parseRule[A]` consumes the compiler's `ParseRule[A]` and returns `scala.Option[A]`.
The grammar matches tokens such as `IDENT` and `BRACKETS` directly, inspects
`BracketKind` and builds trees through Scala's `Tree` factories. The Scala
adapter imports `mlscript.generated.DescentModule.Descent` and constructs
`new Descent(this)`.

The [regeneration tests](decent-parser.md#regenerate-the-parser) compile
[Descent.mls](../hkmc2Bootstrap/src/main/mlscript/Descent.mls) and
[Decent.mls](../hkmc2Bootstrap/src/main/mlscript/descent/Decent.mls) to Java.
They also regenerate the shared Scala parser and the Scala interoperability
example. Review the changes in Git and include them with the MLscript or
emitter changes that caused them.

A JVM client with `hkmc2Bootstrap` on its class path selects the parser when
creating a new compiler session.

```scala
import hkmc2.*
import hkmc2.syntax.BootstrapParser

given CompilerCtx = CompilerCtx.fresh(fs, paths, defaults, parserFactory = BootstrapParser)
val compiler = new MLsCompiler(report.mkRaise)
compiler.compileModule(file)
```

The fallback applies to the prelude, imports and nested token streams for
versions before `0.4.x`. Omit `parserFactory` for the handwritten fallback.
A session has its own cache, so switching parsers cannot reuse another
parser's trees.

The MLscript code controls recursive descent through grammar alternatives,
statements, definitions, annotations, primary expressions and precedence climbing.
The host provides the existing lexer, token cursor, grammar table, diagnostics
and callbacks for alternatives with existential result types. The Scala parser
handles specialized syntax such as quotation, arrows, dynamic access and
layout-sensitive operator splits. Recursive calls from these handlers re-enter
the generated code.
The parser therefore accepts the compiler's own tokens and produces its existing
trees without a conversion pass. It depends on the Scala host.

[BootstrapParserTest](../hkmc2Bootstrap/src/test/scala/hkmc2/syntax/BootstrapParserTest.scala)
compares trees, source spans and diagnostics on the compilation fixtures, parser
worksheets and malformed inputs. It compiles the parser's own source with both
implementations, compares the generated Java text and checks that a cached build
can reproduce a missing file.
