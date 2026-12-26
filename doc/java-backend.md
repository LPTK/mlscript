# Java backend

The Java target of hkmc2 emits source files in the `mlscript.generated` package.
The generated code needs a JDK 17 or newer and the small `MlsRuntime.java` file
that accompanies each build. It has no Scala dependency.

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

## Signatures and representations

The backend keeps type parameters on classes, methods, constructors and fields
when their source type has the same erasure as the optimized MIR slot. An
unrepresentable type argument can become `?`, and a whole slot can use a raw type
or `Object`. The emitter needs no `@export` annotation. Type parameter bounds and
variance have no general translation in this prototype. The generic API describes
the intended use of values. It does not add runtime checks for type arguments.

Local storage and member access use erased Java types. A narrowing cast through
`Object` lets the JVM check the runtime class even if Java would reject the
direct conversion. An erased value returned as a type parameter needs a cast to
that parameter. Boxed numeric and Boolean slots can hold `null` for missing
arguments. Calls fill each parameter list's optional slots before flattening it.
The Wasm and Java backends share declaration discovery, preserved bindings,
parent constructor splitting, handling of bottom-typed operands and checks for
the fixed parameter layouts of overrides.

## Worksheets

Run the following in the SBT shell from the repository root.

```text
ctest
sdtest slop/java
```

The [Java worksheets](../hkmc2/shared/src/test/mlscript/slop/java) start with
`:.` to inherit `:java` and `#lang(0.3.x)` from the directory configuration.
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
