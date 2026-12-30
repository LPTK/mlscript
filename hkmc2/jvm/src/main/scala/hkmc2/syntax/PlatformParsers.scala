package hkmc2
package syntax

import java.util.ServiceLoader
import scala.jdk.CollectionConverters.*
import hkmc2.utils.*, shorthands.*

/** The compiler that generates the parser must itself run without that
  * parser. Discover the implementation provided by the complete compiler
  * on its runtime classpath. Each call to parse creates a fresh cursor. */
private[hkmc2] object PlatformParsers:
  val descent: Opt[Parser.Frontend] =
    val implementations = ServiceLoader.load(classOf[DescentFrontend]).iterator.asScala
    val parser = implementations.nextOption()
    require(!implementations.hasNext, "Multiple descent parsers on the classpath")
    parser

/** Service implemented by the generated grammar's JVM entry point. */
trait DescentFrontend extends Parser.Frontend
