package hkmc2
package syntax

import hkmc2.utils.*, shorthands.*
import io.PlatformPath.given
import semantics.Elaborator.State
import org.scalatest.funsuite.AnyFunSuite

/** A diff test cannot check binary interoperability or compare the spans of every
  * node produced by two independent parser instances. Compile and call the Java
  * grammar against the compiler's own tokens and compare the full parser contract. */
class BootstrapParserTest extends AnyFunSuite:
  private val sources = os.pwd / "hkmc2" / "shared" / "src" / "test" / "mlscript-compile"
  private val bootstrap = os.pwd / "hkmc2Bootstrap" / "src"
  private val parser = bootstrap / "main" / "mlscript" / "Descent.mls"
  private val inputs = os.list(parser / os.up).filter(_.ext == "mls")
  private lazy val generated = GenerateJava.sources(parser, Parser.Default).map(s => s.name + ".java" -> s.text).toMap

  private def check(file: os.Path, input: Str): Unit =
    val origin = Origin(file, 0, new FastParseHelpers(input))
    def parse(factory: Parser.Factory) =
      given State = new State
      val diagnostics = collection.mutable.ListBuffer.empty[Diagnostic]
      given Raise = d => diagnostics += d
      val tokens = new Lexer(origin, dbg = false).bracketedTokens
      val rules = new ParseRules
      val p = factory.create(origin, tokens, rules, summon[Raise])
      val trees = p.parseAll(p.block(allowNewlines = true))
      val messages = diagnostics.toList.map(d => (d.source, d.kind, d.allMsgs.map((m, loc) => (m.show, loc))))
      (trees, messages)
    val (expected, diagnostics) = parse(Parser.Default)
    val (actual, messages) = parse(BootstrapParser)
    assert(messages == diagnostics)
    def compare(t: Tree, u: Tree): Unit =
      assert(t.toLoc == u.toLoc)
      val left = t.children.collect { case child: Tree => child }
      val right = u.children.collect { case child: Tree => child }
      assert(left.length == right.length)
      left.lazyZip(right).foreach(compare)
    assert(actual.length == expected.length)
    actual.lazyZip(expected).foreach: (t, u) =>
      assert(t == u)
      compare(t, u)

  test("parse the generated parser's own source and declarations"):
    inputs.foreach: file =>
      withClue(file.toString + "\n"):
        check(file, os.read(file))

  test("parse all compilation fixtures"):
    os.walk(sources).filter(f => f.ext == "mls" && f.baseName.nonEmpty).sortBy(_.toString).foreach: file =>
      withClue(file.toString + "\n"):
        check(file, os.read(file))

  test("match the parser worksheets, including malformed syntax"):
    val dir = sources / os.up / "mlscript" / "parser"
    os.list(dir).filter(_.ext == "mls").sortBy(_.toString).foreach: file =>
      // Each parser worksheet separates its inputs with blank lines or golden output.
      val lines = os.read.lines(file).iterator.buffered
      while lines.hasNext do
        if lines.head.isEmpty || lines.head.startsWith(":") || lines.head.startsWith("//") then lines.next()
        else
          val input = lines.takeWhile(l => l.nonEmpty && !l.startsWith("//│")).mkString("\n")
          withClue(s"$file\n$input\n"):
            check(file, input)

  test("report errors at the same tokens, including nested and incomplete expressions"):
    List("fun f(x) = ", "let x = (if true then)", "@alone", "if x then y else", "let =",
      "class Bad { fun }", "if then else", "x +", "f(,)", "(}", "fun bad( = 3").foreach: input =>
      withClue(input + "\n"):
        check(parser, input)

  test("match the checked-in Java sources of the bootstrap parser"):
    val golden = bootstrap / "test" / "golden" / "mlscript" / "generated"
    val names = if os.isDir(golden) then os.list(golden).filter(_.ext == "java").map(_.last).toSet else Set.empty[Str]
    withClue("Run hkmc2Bootstrap/updateBootstrapJava and review the diff.\n"):
      assert(names == generated.keySet)
      generated.foreach: (name, text) =>
        if os.read(golden / name) != text then fail(s"$name differs from the generated source")

  test("using the bootstrap parser for every compilation unit reproduces its own Java source"):
    val dir = os.temp.dir()
    try
      val file = dir / parser.last
      inputs.foreach(src => os.copy(src, dir / src.last))
      val paths = TestFolders.compilerPaths(os.pwd)
      val defaults = Config.default(TestFolders.mainTestDir(os.pwd))
      given CompilerCtx = CompilerCtx.fresh(io.FileSystem.default, paths, defaults, BootstrapParser)
      val report = ReportFormatter(println, os.pwd, colorize = false)
      val compiler = new MLsCompiler(report.mkRaise)
      def rebuild(): Unit =
        assert(compiler.compileModule(file))
        assert(!report.hasDiagnostics)
        val outputs = os.walk(dir).filter(_.ext == "java").map(f => f.last -> os.read(f)).toMap
        assert(outputs == generated)
      rebuild()
      // A cache hit must restore a missing output without changing the generated API.
      os.walk(dir).find(_.last == "DescentModule.java").foreach(os.remove(_))
      rebuild()
    finally os.remove.all(dir)
