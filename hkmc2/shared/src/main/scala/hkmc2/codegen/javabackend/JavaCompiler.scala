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
  /** The two source targets share a typed MIR and one traversal of its declarations and bodies. */
  type Target = CompilationTarget.Java.type | CompilationTarget.Scala
  val packageName = "mlscript.generated"

  extension (target: Target)
    private[javabackend] def namespace: Str = target match
      case CompilationTarget.Java => packageName
      case CompilationTarget.Scala(pkg) => pkg

    private[javabackend] def typeArgs(args: Iterator[Str]): Str =
      if !args.hasNext then ""
      else if target == CompilationTarget.Java then args.mkString("<", ", ", ">")
      else args.mkString("[", ", ", "]")

  final case class Source(name: Str, text: Str)

  /** Render a complete source graph in the entry point's target language. */
  def sources(file: io.Path, artifact: Artifact, report: io.Path => Raise)(using CompilerCtx): Opt[collection.IndexedSeq[Source]] =
    val session = artifact.config.target match
      case CompilationTarget.Java => new Session(CompilationTarget.Java)
      case target: CompilationTarget.Scala => new Session(target)
      case _ => lastWords("Expected a Java or Scala compilation target")
    session.module(file, artifact, report).map(_ => session.sources)

  /** Emit Java or Scala sources for this entry point and its MLscript dependencies.
    * Keep each profile in the build tree to protect hand-written files beside the input. */
  def compile(file: io.Path, artifact: Artifact, report: io.Path => Raise)(using CompilerCtx): Bool =
    val dir = artifact.compilationUnit.outputPath.up / ".mls-build" / artifact.profile.directory / file.baseName
    sources(file, artifact, report) match
      case N => false
      case S(files) =>
        val extension = "." + artifact.profile.backend.id
        artifact.materialize(files.iterator.map(s => dir / (s.name + extension) -> s.text).toList)
        true

  /** A compilation graph or worksheet. References use the original MIR symbols, so aliases
    * and diamond imports share one Java class and one initialization. */
  final class Session(target: Target):
    private val names = mutable.HashMap.empty[Symbol, Str]
    private val compiled = mutable.HashMap.empty[Artifact, Ls[Str]]
    private val runtime = target match
      case CompilationTarget.Java => JavaRuntime.source
      case CompilationTarget.Scala(pkg) => ScalaRuntime.source(pkg)
    private val outputs = mutable.ArrayBuffer(runtime)
    // The output directory may be on a case-insensitive filesystem.
    private val filenames = mutable.HashSet(runtime.name.toLowerCase)
    def sources: collection.IndexedSeq[Source] = outputs

    /** Return the class to initialize, or an empty list for a declaration file
      * with no runtime dependencies. A failed compilation returns None. */
    def module(file: io.Path, art: Artifact, report: io.Path => Raise): Opt[Ls[Str]] =
      if art.hasErrors || art.profile.backend != target.backend then N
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
              val name = JavaNames.identifier(file.baseName, target) + "Module"
              emit(name, art.ir, preserved, deps).map(_ => name :: Nil)
          result.foreach(compiled(art) = _)
          result

    private def dependencies(program: Program, imports: Ls[CompilerCache.SourceImport], report: io.Path => Raise)
        (using State, Raise): Opt[Ls[Str]] =
      val symbols = imports.iterator.map(_.sym).toSet
      program.imports.find(i => i.local != State.runtimeSymbol && !symbols(i.local)) match
        case S(imp) =>
          raise(ErrorReport(msg"The ${target.displayName} backend requires an MLscript source import" -> imp.local.toLoc :: Nil,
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
        reject(msg"Multiple inputs would define the same ${target.displayName} class '$name'", N)
      val builder = new JavaBuilder(target, name, names, reject)
      val out = Source(name, builder.program(program.main, preserved, dependencies))
      names ++= builder.exports
      filenames += filename
      outputs += out
      S(out)
