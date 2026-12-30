package hkmc2

import mlscript.scalagen.InteropModule.*
import org.scalatest.funsuite.AnyFunSuite

/** Compile a Scala caller against the generated MLscript module. An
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

  test("write cells with erased or different type arguments without copying them"):
    val outer = new Cell(new Cell[Integer](0))
    val text = new Cell("text")
    assert(nested(outer, text) eq text)
    assert(localCell(outer, 42) eq outer.value)
    assert(outer.value.value == 42)
    val holder = new Holder(new Cell[Integer](0))
    assert(transfer(holder, text) eq text)
    val replaced: Cell[String] = replaceLocal("before", "after")
    assert(replaced.value == "after")

  test("run a generated tail-call loop with reassigned arguments"):
    assert(count(100000, 2) == 100002)
