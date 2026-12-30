package hkmc2
package syntax

import hkmc2.utils.*, shorthands.*
import semantics.Elaborator.State
import mlscript.generated.DecentModule.Decent
import javax.tools.ToolProvider
import org.scalatest.funsuite.AnyFunSuite

/** A worksheet supplies a preloaded compiler context. Rebuild the parser
  * in a fresh session to cover parsing its imports, prelude and runtime,
  * and ask javac to check the resulting calls against the Scala class files. */
class DecentParserTest extends AnyFunSuite:
  private object JavaParser extends Parser.Frontend:
    def bangSelectors: Bool = false
    def parse(origin: Origin, tokens: Parser.LTL, report: Raise)(using State): Ls[Tree] =
      val context = new descent.Context(report)
      new Decent(context).program(context.layout(tokens))

  test("compile the MLscript grammar and interpreter through their own frontend"):
    val main = os.pwd / "hkmc2Bootstrap" / "src" / "main" / "mlscript" / "descent"
    val sources = GenerateJava.sources(main / "Decent.mls", JavaParser, codegen.javabackend.JavaCompiler.Language.Java)
    val dir = os.temp.dir()
    try
      val files = sources.map: source =>
        val file = dir / (source.name + ".java")
        os.write(file, source.text)
        file.toString
      // SBT loads the project and its dependencies in separate class loaders.
      val classes = List(classOf[Tree], classOf[descent.Context], classOf[Option[?]], classOf[scala.deriving.Mirror])
      val cp = classes.iterator.map(c => new java.io.File(c.getProtectionDomain.getCodeSource.getLocation.toURI).getPath)
        .distinct.mkString(java.io.File.pathSeparator)
      val args = Vector("-proc:none", "-classpath", cp, "-d", dir.toString) ++ files
      assert(ToolProvider.getSystemJavaCompiler.run(null, null, null, args*) == 0)
      val output = dir / "mlscript" / "generated"
      assert(os.exists(output / "DecentModule$Decent.class"))
      assert(os.exists(output / "GrammarModule$Grammar.class"))
    finally os.remove.all(dir)
