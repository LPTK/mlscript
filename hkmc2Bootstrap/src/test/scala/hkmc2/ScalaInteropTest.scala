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
    assert(cross(42, "text").booleanValue())
    val sink = new Sink(new Cell(new Cell[Integer](0)))
    val nestedText = new Cell(text)
    assert(deep(sink, nestedText) eq nestedText)
    assert(sink.box eq nestedText)
    val erased: Any = new Cell(new Cell("other"))
    val result: Cell[Cell[String]] = deepErased(sink, erased)
    assert(result.value.value == "other")
    assert(sink.box eq result)

  test("run a generated tail-call loop with reassigned arguments"):
    assert(count(100000, 2) == 100002)

  test("pass constructors through Scala signatures and an erased SeqOps loop"):
    val xs = List("one", "two", "three")
    val kept: List[String] = keep[List, String](xs)
    val option: Option[Int] = keep[Option, Int](Some(42))
    val unpacked: List[String] = unpack(new Carrier(xs))
    assert(kept eq xs)
    assert(option.contains(42))
    assert(unpacked eq xs)
    val rest: scala.collection.SeqOps[String, List, List[String]] = suffix(xs, 1)
    val last: List[String] = rest.tail
    assert(last eq xs.tail.tail)

  test("pass binary, nested and variant constructors through generated Scala signatures"):
    val pair: (String, Int) = keepPair[Tuple2, String, Int](("answer", 42))
    assert(pair._2 == 42)
    val xs = List("one")
    val family = new Family[Carrier, List, String](new Carrier(xs))
    val other = new Family[Carrier, List, String](new Carrier(List("two")))
    val nested: List[String] = alternate(other, family, 3).item.item
    assert(nested eq xs)
    val transform = new Transform[Function1, String, Int](_.length)
    assert(transform.value("test") == 4)
    val bounded = new Between[AnyRef, String, CharSequence]("value")
    val result: CharSequence = bounded.value
    assert(result == "value")
