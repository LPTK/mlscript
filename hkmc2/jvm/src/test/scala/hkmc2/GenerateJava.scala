package hkmc2

import hkmc2.utils.*, shorthands.*
import io.PlatformPath.given
import codegen.javabackend.JavaCompiler

/** Compile an MLscript entry point against the compilation-test libraries. SBT
  * consumes the current graph directly, so removed imports cannot leave stale inputs. */
object GenerateJava:
  import JavaCompiler.Language

  def sources(file: os.Path, factory: syntax.Parser.Frontend, language: Language): Vector[JavaCompiler.Source] =
    val paths = TestFolders.compilerPaths(os.pwd)
    val defaults = Config.default(TestFolders.mainTestDir(os.pwd)).copy(target = CompilationTarget.Java)
    given cctx: CompilerCtx = CompilerCtx.fresh(io.FileSystem.default, paths, defaults, factory)
    val report = ReportFormatter(println, os.pwd, colorize = false)
    given tl: TraceLogger = TraceLogger.silent(using new DebugPrinter(N))
    val prelude = cctx.getPrelude(paths.preludeFile)(using tl, report.mkRaise(paths.preludeFile))
    val art = cctx.requestArtifact(file, prelude.ctx, N, cctx.outermostRequest(report.mkRaise))(using tl, report.mkRaise(file))
    val session = new JavaCompiler.Session(language)
    require(session.module(file, art, report.mkRaise).nonEmpty && !report.hasDiagnostics, s"Could not compile $file")
    session.sources.toVector

  def main(args: Array[Str]): Unit =
    val (language, paths) = args.toList match
      case "--scala" :: "--package" :: pkg :: rest =>
        require(pkg.split("\\.", -1).forall(_.matches("[a-zA-Z_][a-zA-Z_0-9]*")), "Invalid Scala package")
        Language.Scala(pkg) -> rest
      case "--scala" :: rest => Language.Scala("mlscript.scalagen") -> rest
      case rest => Language.Java -> rest
    require(paths.length >= 2, "Expected [--scala [--package name]] MLscript inputs and an output directory")
    val inputs = paths.init
    val output = os.Path(paths.last, os.pwd)
    // Entry points share the runtime. Check for conflicting definitions before
    // writing so the order of the roots cannot affect the compiled classes.
    val graph = inputs.iterator.flatMap(path => sources(os.Path(path, os.pwd), syntax.Parser.Default, language)).toVector.distinct
    require(graph.distinctBy(_.name.toLowerCase(java.util.Locale.ROOT)).size == graph.size, "Conflicting generated sources across MLscript inputs")
    val files = graph.map: source =>
      val target = output / (source.name + language.extension)
      if !os.exists(target) || os.read(target) != source.text then
        os.write.over(target, source.text, createFolders = true)
      target
    if language == Language.Java then os.write.over(output / "sources.txt", files.mkString("\n"))
