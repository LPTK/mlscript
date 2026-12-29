package hkmc2

import hkmc2.utils.*, shorthands.*
import io.PlatformPath.given
import codegen.javabackend.JavaCompiler

/** Compile an MLscript entry point against the compilation-test libraries. SBT
  * consumes the current graph directly, so removed imports cannot leave stale inputs. */
object GenerateJava:
  def sources(file: os.Path, factory: syntax.Parser.Frontend): Vector[JavaCompiler.Source] =
    val paths = TestFolders.compilerPaths(os.pwd)
    val defaults = Config.default(TestFolders.mainTestDir(os.pwd)).copy(target = CompilationTarget.Java)
    given cctx: CompilerCtx = CompilerCtx.fresh(io.FileSystem.default, paths, defaults, factory)
    val report = ReportFormatter(println, os.pwd, colorize = false)
    given tl: TraceLogger = TraceLogger.silent(using new DebugPrinter(N))
    val prelude = cctx.getPrelude(paths.preludeFile)(using tl, report.mkRaise(paths.preludeFile))
    val art = cctx.requestArtifact(file, prelude.ctx, N, cctx.outermostRequest(report.mkRaise))(using tl, report.mkRaise(file))
    val session = new JavaCompiler.Session
    require(session.module(file, art, report.mkRaise).nonEmpty && !report.hasDiagnostics, s"Could not compile $file")
    session.sources.toVector

  def main(args: Array[Str]): Unit =
    require(args.length >= 2, "Expected MLscript inputs and an output directory")
    val output = os.Path(args.last, os.pwd)
    // Entry points share the runtime. Check for conflicting definitions before
    // writing so the order of the roots cannot affect the compiled classes.
    val graph = args.init.iterator.flatMap(path => sources(os.Path(path, os.pwd), syntax.Parser.Default)).toVector.distinct
    require(graph.distinctBy(_.name.toLowerCase(java.util.Locale.ROOT)).size == graph.size, "Conflicting Java sources across MLscript inputs")
    val files = graph.map: source =>
      val target = output / (source.name + ".java")
      if !os.exists(target) || os.read(target) != source.text then
        os.write.over(target, source.text, createFolders = true)
      target
    os.write.over(output / "sources.txt", files.mkString("\n"))
