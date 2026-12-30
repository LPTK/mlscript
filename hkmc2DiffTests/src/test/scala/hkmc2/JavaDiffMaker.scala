package hkmc2

import hkmc2.utils.*, shorthands.*
import semantics.Elaborator
import codegen.*, javabackend.JavaCompiler
import Message.MessageContext
import Diagnostic.Source

import java.net.URLClassLoader
import javax.tools.{DiagnosticCollector, JavaFileObject, ToolProvider}
import scala.jdk.CollectionConverters.*

/** Compile each Java worksheet into a fresh directory. A single loader per worksheet
  * preserves object identities and mutations without replaying earlier expressions. */
abstract class JavaDiffMaker extends WasmDiffMaker:
  val showJava = NullaryCommand("sjava")

  private var inputs = List.empty[CompilerCache.SourceImport]
  private var worksheet = Option.empty[Worksheet]

  override def run(): Unit =
    try super.run()
    finally worksheet.foreach(_.close())

  override def processTerm(blk: semantics.Term.Blk, imports: Ls[CompilerCache.SourceImport])
      (using Config, Raise): Unit =
    inputs = imports
    super.processTerm(blk, imports)

  override def processIRBlock(pgrm: Program, definedValues: ComputeDefinedValues, symbolsToPreserve: Set[ScopedSymbol])
      (using Config, Raise, Elaborator.Ctx): Unit =
    super.processIRBlock(pgrm, definedValues, symbolsToPreserve)
    if javaBackend.isSet && config.target == CompilationTarget.Java then
      val ws = worksheet.getOrElse:
        val fresh = new Worksheet
        worksheet = S(fresh)
        fresh
      ws.session.worksheet(pgrm, symbolsToPreserve, inputs).foreach(ws.evaluate)

  private final class Worksheet:
    val session = new JavaCompiler.Session(JavaCompiler.Language.Java)
    private val dir = os.temp.dir()
    private val loader = new URLClassLoader(Array(dir.toNIO.toUri.toURL), ClassLoader.getPlatformClassLoader)
    private var emitted = 0

    def close(): Unit =
      loader.close()
      os.remove.all(dir)

    def evaluate(source: JavaCompiler.Source)(using Raise): Unit =
      if showJava.isSet then output(source.text.stripSuffix("\n"))
      val compiler = ToolProvider.getSystemJavaCompiler
      val diagnostics = new DiagnosticCollector[JavaFileObject]
      val files = compiler.getStandardFileManager(diagnostics, java.util.Locale.ROOT, java.nio.charset.StandardCharsets.UTF_8)
      val newFiles = session.sources.view.drop(emitted).map: src =>
        val path = dir / (src.name + ".java")
        os.write(path, src.text)
        path.toIO
      .toList
      emitted = session.sources.size
      val options = Ls("-proc:none", "-classpath", dir.toString, "-d", dir.toString)
      val ok = try compiler.getTask(null, files, diagnostics, options.asJava, null,
        files.getJavaFileObjectsFromFiles(newFiles.asJava)).call()
      finally files.close()
      if !ok then
        diagnostics.getDiagnostics.asScala.foreach: diag =>
          if diag.getKind == javax.tools.Diagnostic.Kind.ERROR then
            val msgText = diag.getMessage(java.util.Locale.ROOT)
            raise(ErrorReport(msg"javac at line ${diag.getLineNumber.toString}: $msgText" -> N :: Nil,
              source = Source.Compilation))
        return
      try
        val clazz = loader.loadClass(JavaCompiler.packageName + "." + source.name)
        val result = clazz.getField("$result").get(null) match
          case text: Str => codegen.js.JSBuilder.makeStringLiteral(text)
          case value =>
            val runtime = loader.loadClass(JavaCompiler.packageName + ".MlsRuntime")
            runtime.getMethod("display", classOf[Object]).invoke(null, value).toString
        expect.get.foreach: expected =>
          if result =/= expected then raise(ErrorReport(
            msg"Expected: '$expected', got: '$result'" -> N :: Nil, source = Source.Runtime))
        if !silent.isSet then output(s"= $result")
      catch
        case error: ExceptionInInitializerError =>
          val cause = error.getCause
          // JVM cast diagnostics expose the identity of the worksheet's class loader.
          val message = cause match
            case _: ClassCastException => "Invalid cast"
            case _: NullPointerException => "Unexpected null value"
            case _ => Option(cause.getMessage).getOrElse(cause.getClass.getSimpleName)
          raise(ErrorReport(msg"$message" -> N :: Nil, source = Source.Runtime))
