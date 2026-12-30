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

The same generator can write a Scala source tree for the JVM or Scala.js.
It uses `#config(target: Java)` for lowering and selects the output syntax
when rendering the sources. Run this in the SBT shell.

```text
hkmc2JVM/Test/runMain hkmc2.GenerateJava --scala Example.mls target/example-scala
```

Compile the resulting `.scala` files together, including `MlsRuntime.scala`.
The default package is `mlscript.scalagen`. An optional `--package` immediately
after `--scala` selects a different package. For example, a Scala caller can
use the generic interface of the example above.

```scala
import mlscript.scalagen.ExampleModule
val box = new ExampleModule.Box("hello")
val value: String = ExampleModule.unbox(box)
```

Public signatures keep the representable type arguments. An erased local
of a generated class uses `Box[Any]`. The body can read and write that box
without casting it at each operation. Passing it back through an invariant
`Box[T]` interface can require a cast. For external classes, the generator
uses `?` because a parameter can have bounds or require a type constructor.

A field write and a call that consumes a class parameter follow the same
rule. If the receiver's declared type cannot accept the operand directly,
the emitter uses an erased receiver at the call site. For a method taking
`Box[T]`, this can also require a `Box[Any]` view of the operand. These
unchecked casts preserve the object and do not validate its type arguments.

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

Run `hkmc2Bootstrap/test` in SBT. The `hkmc2Bootstrap` project uses the existing
Scala compiler to compile [Descent.mls](../hkmc2Bootstrap/src/main/mlscript/Descent.mls).
SBT compiles the resulting Java sources alongside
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

SBT compiles fresh Java sources from
`hkmc2Bootstrap/target/scala-*/src_managed/main/mlscript/`. To review changes to
code generation, run `hkmc2Bootstrap/updateBootstrapJava` in SBT and inspect
the Git diff of
[DescentModule.java](../hkmc2Bootstrap/src/test/golden/mlscript/generated/DescentModule.java)
and [MlsRuntime.java](../hkmc2Bootstrap/src/test/golden/mlscript/generated/MlsRuntime.java).

For another entry point, run the same generator from the SBT shell. Pass the
input path and an output directory dedicated to generated sources.

```text
hkmc2JVM/Test/runMain hkmc2.GenerateJava Example.mls target/example-java
```

The generator resolves the compiler's test libraries and writes a `sources.txt`
manifest listing the Java files for the current graph. SBT consumes exactly those
files so a removed import cannot leave a stale source in the build.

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
