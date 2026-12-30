package hkmc2
package codegen
package javabackend

import hkmc2.utils.*, shorthands.*
import semantics.*, Elaborator.{Ctx, State}
import CompilerCache.Artifact
import Message.MessageContext
import scala.collection.mutable
import scala.util.boundary, boundary.break

object JavaCompiler:
  /** Both source languages consume the Java target's typed MIR. Choosing
    * the source syntax does not change resolution, lowering or the cache. */
  enum Language(val extension: Str, val namespace: Str):
    case Java extends Language(".java", "mlscript.generated")
    case Scala(pkg: Str) extends Language(".scala", pkg)

    private[javabackend] def typeArgs(args: Iterator[Str]): Str =
      if !args.hasNext then ""
      else if this != Java then args.mkString("[", ", ", "]")
      else args.mkString("<", ", ", ">")

  val packageName = Language.Java.namespace
  final case class Source(name: Str, text: Str)

  /** Emit Java sources for this entry point and its MLscript dependencies. Keep generated
    * files in the build tree so a hand-written Java file beside an input is safe. */
  def compile(file: io.Path, artifact: Artifact, report: io.Path => Raise)(using CompilerCtx): Bool =
    val session = new Session(Language.Java)
    val dir = artifact.compilationUnit.outputPath.up / ".mls-build" / artifact.profile.directory / file.baseName
    session.module(file, artifact, report) match
      case N => false
      case S(_) =>
        artifact.materialize(session.sources.iterator.map(s => dir / (s.name + ".java") -> s.text).toList)
        true

  /** A compilation graph or worksheet. References use the original MIR symbols, so aliases
    * and diamond imports share one Java class and one initialization. */
  final class Session(language: Language):
    private val names = mutable.HashMap.empty[Symbol, Str]
    private val compiled = mutable.HashMap.empty[Artifact, Ls[Str]]
    private val runtime = language match
      case Language.Java => JavaRuntime.source
      case Language.Scala(pkg) => ScalaRuntime.source(pkg)
    private val outputs = mutable.ArrayBuffer(runtime)
    // The output directory may be on a case-insensitive filesystem.
    private val filenames = mutable.HashSet(runtime.name.toLowerCase)
    def sources: collection.IndexedSeq[Source] = outputs

    /** Return the class to initialize, or an empty list for a declaration file
      * with no runtime dependencies. A failed compilation returns None. */
    def module(file: io.Path, art: Artifact, report: io.Path => Raise): Opt[Ls[Str]] =
      if art.hasErrors || art.profile.backend != Backend.Java then N
      else compiled.get(art).orElse:
        given Ctx = art.ctx
        given State = art.state
        given Raise = report(file)
        dependencies(art.ir, art.sourceImports, report).flatMap: deps =>
          val (preserved, body) = art.ir.main match
            case Scoped(syms, body) => (syms.toSet, body)
            case body => (Set.empty[ScopedSymbol], body)
          // Keep an initializer for side-effecting imports, even if the importing
          // file contains only declarations. This keeps one edge per direct import.
          val result = if body.isEmpty && deps.isEmpty then S(Nil)
            else
              val name = JavaNames.identifier(file.baseName, language) + "Module"
              emit(name, art.ir, preserved, deps).map(_ => name :: Nil)
          result.foreach(compiled(art) = _)
          result

    private def dependencies(program: Program, imports: Ls[CompilerCache.SourceImport], report: io.Path => Raise)
        (using State, Raise): Opt[Ls[Str]] =
      val symbols = imports.iterator.map(_.sym).toSet
      program.imports.find(i => i.local != State.runtimeSymbol && !symbols(i.local)) match
        case S(imp) =>
          raise(ErrorReport(msg"The Java backend requires an MLscript source import" -> imp.local.toLoc :: Nil,
            source = Diagnostic.Source.Compilation))
          N
        case N =>
          val linked = imports.map(d => module(d.path, d.artifact, report))
          Option.when(linked.forall(_.nonEmpty))(linked.iterator.flatMap(_.iterator.flatten).distinct.toList)

    /** Each worksheet block has a distinct class. Initializing it runs only that block. */
    def worksheet(program: Program, preserved: Set[ScopedSymbol], imports: Ls[CompilerCache.SourceImport])
        (using Ctx, State, Raise): Opt[Source] =
      dependencies(program, imports, _ => summon[Raise]).flatMap: deps =>
        emit("Worksheet" + outputs.size, program, preserved, deps)

    private def emit(name: Str, program: Program, preserved: Set[ScopedSymbol], dependencies: Ls[Str])
        (using Ctx, State, Raise): Opt[Source] = boundary:
      def reject(message: Message, loc: Opt[Loc]): Nothing =
        raise(ErrorReport(message -> loc :: Nil, source = Diagnostic.Source.Compilation))
        break(N)
      val filename = name.toLowerCase
      if filenames(filename) then
        reject(msg"Multiple inputs would define the same ${language.productPrefix} class '$name'", N)
      val builder = new JavaBuilder(language, name, names, reject)
      val out = Source(name, builder.program(program.main, preserved, dependencies))
      names ++= builder.exports
      filenames += filename
      outputs += out
      S(out)
