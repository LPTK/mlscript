package hkmc2
package syntax

import hkmc2.utils.*, shorthands.*
import codegen.javabackend.JavaCompiler.Language
import org.scalatest.funsuite.AnyFunSuite

/** Refresh the tracked sources after compiling the checkout. CI reports
  * changes through the same Git diff as the MLscript worksheets. */
class BootstrapSourcesTest extends AnyFunSuite:
  private val src = os.pwd / "hkmc2Bootstrap" / "src"
  private val main = src / "main" / "mlscript"
  private val parser = main / "descent" / "Decent.mls"

  private def refresh(output: os.Path, target: Language, inputs: Ls[os.Path]): Unit =
    // Entry points share the runtime. Check for conflicts before writing
    // so the order of the roots cannot affect the compiled classes.
    val files = inputs.iterator.flatMap(file => GenerateJava.sources(file, Parser.Default, target)).toVector.distinct
    require(files.distinctBy(_.name.toLowerCase(java.util.Locale.ROOT)).size == files.size,
      "Conflicting generated sources across MLscript inputs")
    files.foreach: file =>
      val dest = output / (file.name + target.extension)
      if !os.exists(dest) || os.read(dest) != file.text then
        os.write.over(dest, file.text, createFolders = true)

  test("regenerate the shared Scala parser"):
    val shared = os.pwd / "hkmc2" / "shared" / "src" / "main" / "scala"
    val target: Language.Scala = Language.Scala("hkmc2.syntax.descent.generated")
    refresh(shared / os.RelPath(target.namespace.replace('.', '/')), target, parser :: Nil)

  test("regenerate the Java bootstrap examples"):
    refresh(src / "main" / "java" / "mlscript" / "generated", Language.Java,
      main / "Descent.mls" :: parser :: Nil)

  test("regenerate the Scala interoperability example"):
    refresh(src / "test" / "scala" / "mlscript" / "scalagen", Language.Scala("mlscript.scalagen"),
      src / "test" / "mlscript" / "Interop.mls" :: Nil)
