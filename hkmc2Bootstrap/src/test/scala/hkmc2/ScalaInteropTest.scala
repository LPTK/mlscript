package hkmc2

import mlscript.scalagen.InteropModule.*
import org.scalatest.funsuite.AnyFunSuite

/** Compile a Scala caller against a freshly emitted MLscript module. An
  * MLscript worksheet cannot check which generic signatures scalac sees. */
class ScalaInteropTest extends AnyFunSuite:
  test("read and update a generated generic cell from Scala"):
    val cell: Cell[String] = replace("before", "after")
    val value: String = unwrap(new Holder(cell)).value
    assert(value == "after")
    cell.put("updated")
    assert(cell.value == "updated")
    val flag: Cell[java.lang.Boolean] = flags(true)
    assert(flag.value.booleanValue())

  test("run a generated tail-call loop with reassigned arguments"):
    assert(count(100000, 2) == 100002)
