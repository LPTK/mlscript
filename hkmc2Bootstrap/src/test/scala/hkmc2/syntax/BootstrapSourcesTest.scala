package hkmc2
package syntax

import codegen.javabackend.JavaCompiler
import hkmc2.utils.*, shorthands.*
import io.PlatformPath.given
import org.scalatest.funsuite.AnyFunSuite

private object BootstrapSources:
  /** Compile the entry point in a fresh session. Its unpinned imports inherit
    * the target profile, including when building both versions of Decent.mls. */
  def compile(file: os.Path, frontend: Parser.Frontend, target: JavaCompiler.Target): Vector[JavaCompiler.Source] =
    val paths = TestFolders.compilerPaths(os.pwd)
    val defaults = Config.default(TestFolders.mainTestDir(os.pwd)).copy(target = target)
    given cctx: CompilerCtx = CompilerCtx.fresh(io.FileSystem.default, paths, defaults, frontend)
    val report = ReportFormatter(println, os.pwd, colorize = false)
    given tl: TraceLogger = TraceLogger.silent(using new DebugPrinter(N))
    val prelude = cctx.getPrelude(paths.preludeFile)(using tl, report.mkRaise(paths.preludeFile))
    val art = cctx.requestArtifact(file, prelude.ctx, N, cctx.outermostRequest(report.mkRaise))(using tl, report.mkRaise(file))
    require(art.config.target == target, s"Unexpected compilation target for $file")
    val sources = JavaCompiler.sources(file, art, report.mkRaise)
    require(sources.nonEmpty && !report.hasDiagnostics, s"Could not compile $file")
    sources.get.toVector

/** Refresh the tracked sources after compiling the checkout. CI reports
  * changes through the same Git diff as the MLscript worksheets. */
class BootstrapSourcesTest extends AnyFunSuite:
  private val src = os.pwd / "hkmc2Bootstrap" / "src"
  private val main = src / "main" / "mlscript"
  private val parser = main / "descent" / "Decent.mls"

  private def refresh(output: os.Path, target: JavaCompiler.Target, inputs: Ls[os.Path]): Unit =
    // Entry points share the runtime. Check for conflicts before writing
    // so the order of the roots cannot affect the compiled classes.
    val files = inputs.iterator.flatMap(file => BootstrapSources.compile(file, Parser.Default, target)).toVector.distinct
    require(files.distinctBy(_.name.toLowerCase(java.util.Locale.ROOT)).size == files.size,
      "Conflicting generated sources across MLscript inputs")
    files.foreach: file =>
      val dest = output / (file.name + "." + target.backend.id)
      if !os.exists(dest) || os.read(dest) != file.text then
        os.write.over(dest, file.text, createFolders = true)

  test("regenerate the shared Scala parser"):
    val shared = os.pwd / "hkmc2" / "shared" / "src" / "main" / "scala"
    val target: CompilationTarget.Scala = CompilationTarget.Scala("hkmc2.syntax.descent.generated")
    refresh(shared / os.RelPath(target.packageName.replace('.', '/')), target, parser :: Nil)

  test("regenerate the Java bootstrap examples"):
    refresh(src / "main" / "java" / "mlscript" / "generated", CompilationTarget.Java,
      main / "Descent.mls" :: parser :: Nil)

  test("regenerate the Scala interoperability example"):
    refresh(src / "test" / "scala" / "mlscript" / "scalagen", CompilationTarget.defaultScala,
      src / "test" / "mlscript" / "Interop.mls" :: Nil)
