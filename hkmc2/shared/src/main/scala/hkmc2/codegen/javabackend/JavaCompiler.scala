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
  val packageName = "mlscript.generated"
  final case class Source(name: Str, text: Str)

  /** Emit a self-contained set of Java sources for this entry point. Keep generated
    * files in the build tree so a hand-written Java file beside an input is safe. */
  def compile(file: io.Path, artifact: Artifact, report: io.Path => Raise)(using CompilerCtx): Bool =
    val session = new Session
    val dir = artifact.compilationUnit.outputPath.up / ".mls-build" / artifact.profile.directory / file.baseName
    session.module(file, artifact, report) match
      case N => false
      case S(_) =>
        artifact.materialize(session.sources.iterator.map(s => dir / (s.name + ".java") -> s.text).toList)
        true

  /** A compilation graph or worksheet. References use the original MIR symbols, so aliases
    * and diamond imports share one Java class and one initialization. */
  final class Session:
    private val names = mutable.HashMap.empty[Symbol, Str]
    private val compiled = mutable.HashMap.empty[Artifact, Str]
    private val outputs = mutable.ArrayBuffer(JavaRuntime.source)
    // The output directory may be on a case-insensitive filesystem.
    private val filenames = mutable.HashSet(JavaRuntime.source.name.toLowerCase)
    def sources: collection.IndexedSeq[Source] = outputs

    def module(file: io.Path, art: Artifact, report: io.Path => Raise): Opt[Str] =
      if art.hasErrors || art.profile.backend != Backend.Java then N
      else compiled.get(art).orElse:
        val dependencies = art.sourceImports.map(d => module(d.path, d.artifact, report))
        if dependencies.exists(_.isEmpty) then N
        else
          val name = JavaNames.identifier(file.baseName) + "Module"
          val preserved: Set[ScopedSymbol] = art.ir.main match
            case Scoped(syms, _) => syms.toSet
            case _ => Set.empty
          emit(name, art.ir, preserved, dependencies.flatten.distinct, art.sourceImports.map(_.sym).toSet)(
            using art.ctx, art.state, report(file)).map: _ =>
            compiled(art) = name
            name

    /** Each worksheet block has a distinct class. Initializing it runs only that block. */
    def worksheet(program: Program, preserved: Set[ScopedSymbol], imports: Ls[CompilerCache.SourceImport])
        (using Ctx, State, Raise): Opt[Source] =
      val dependencies = imports.map(d => module(d.path, d.artifact, _ => summon[Raise]))
      if dependencies.exists(_.isEmpty) then N
      else emit("Worksheet" + outputs.size, program, preserved, dependencies.flatten.distinct, imports.map(_.sym).toSet)

    private def emit(name: Str, program: Program, preserved: Set[ScopedSymbol], dependencies: Ls[Str],
        imports: Set[ImportSymbol])(using Ctx, State, Raise): Opt[Source] = boundary:
      def reject(message: Message, loc: Opt[Loc]): Nothing =
        raise(ErrorReport(message -> loc :: Nil, source = Diagnostic.Source.Compilation))
        break(N)
      val filename = name.toLowerCase
      if filenames(filename) then
        reject(msg"Multiple inputs would define the same Java class '$name'", N)
      program.imports.foreach: imp =>
        if imp.local != State.runtimeSymbol && !imports(imp.local) then
          reject(msg"The Java backend requires an MLscript source import", imp.local.toLoc)
      val builder = new JavaBuilder(name, names, reject)
      val out = Source(name, builder.program(program.main, preserved, dependencies))
      names ++= builder.exports
      filenames += filename
      outputs += out
      S(out)
