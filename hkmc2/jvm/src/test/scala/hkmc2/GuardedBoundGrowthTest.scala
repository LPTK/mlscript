package hkmc2
package typing.logicsub

import org.scalatest.funsuite.AnyFunSuite
import semantics.{Elaborator, InfVarSymbol, TempSymbol}

class GuardedBoundGrowthTest extends AnyFunSuite:
  // Diff tests observe the disjunction at calls. This checks how much work
  // copying it takes when each successive pair of alternatives shares a tail.
  test("copying a chain of conjunctive fallbacks visits each clause once"):
    given Elaborator.State = new Elaborator.State
    def arm() = SubOr(Top, InfVar(1, InfVarSymbol(TempSymbol(None, None)), false))
    val depth = 24
    val tail = (1 until depth).foldLeft(arm() :: arm() :: Nil): (suffix, _) =>
      SubOr.appendResidual(arm() :: arm() :: Nil, suffix)
    val root = SubOr(Top, Bot, Some(tail))
    val endpoints = 2 * (2 * depth + 1)
    var visits = 0
    object Copy extends TypeMap:
      override def apply(positive: Boolean)(t: Type): Type =
        visits += 1
        assert(visits <= endpoints)
        t
    val copied = Copy(root)
    assert(visits == endpoints)
    assert(root == copied)
    assert(root.hashCode == copied.hashCode)
    assert(SubOr.combine(root.cs, copied.cs) eq root.cs)
