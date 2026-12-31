package hkmc2
package codegen
package javabackend

import org.scalatest.funsuite.AnyFunSuite

import hkmc2.utils.*, shorthands.*
import io.PlatformPath.given
import semantics.*


class MemberTypeGrowthTest extends AnyFunSuite:

  // The generated source contains only field names. It cannot show whether
  // the emitter's intermediate types double in size at every selection.
  test("a member that duplicates its receiver has bounded projection size"):
    val dir = os.temp.dir(prefix = "member-type-growth-")
    try
      val file = dir / "Projection.mls"
      os.write(file, """#lang(0.4.x)
        |#config(target: Scala)
        |class Fork[A, B]
        |class Node[A](val next: Node[Fork[Node[A], Node[A]]])
        |""".stripMargin)
      val compiler = TestFolders.compilerCtx(os.pwd)
      given TraceLogger = TraceLogger.silent(using new DebugPrinter())
      given Raise = diagnostic => fail(diagnostic.toString)
      val artifact = compiler.getElaboratedBlock(file, compiler.getPrelude(compiler.paths.preludeFile).ctx)
      val node = new SourceDeclarations(artifact.term).statements.collectFirst {
        case cls: ClassDef.Parameterized if cls.sym.nme == "Node" => cls
      }.get
      val next = node.primaryFields.head
      val types = new JavaTypes(CompilationTarget.defaultScala, s => S(s.nme), identity)(using artifact.ctx, artifact.state)
      val start = types.erased(node.sym.nme, node.tparams)
      val first = types.member(next, start)
      assert(first.raw == start.raw)
      var current = first
      for _ <- 1 to 10 do
        current = types.member(next, current)
        assert(current.signature.length <= 2 * first.signature.length)
    finally os.remove.all(dir)
