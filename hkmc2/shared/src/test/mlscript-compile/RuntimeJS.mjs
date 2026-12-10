// An `Int` is a number when it is a safe integer, and a BigInt otherwise, so each integer has a single
// representation. A `Num` that is not an `Int` is a number. The negative zero is a `Num` but not an `Int`: the
// operations on numbers produce it as JS does, but the arithmetic operators on `Int`s give the `Int` zero.
const maxSafe = Number.MAX_SAFE_INTEGER;
const maxSafeBig = BigInt(maxSafe);

// A top-level `let` of a script, such as a REPL input, shadows the JS global of the same name in modules too. The
// arithmetic operators refer to the globals they use through these constants, which are bound when this module loads.
const toNumber = Number, toBigInt = BigInt, isSafeInteger = Number.isSafeInteger;

// Whether the number `n` is an `Int`: a safe integer other than the negative zero.
function isIntNumber(n) {
  return isSafeInteger(n) && (n !== 0 || 1 / n > 0);
}

// Whether the BigInt `n` is the representation of an `Int`, which it is outside the safe integers.
function isBigIntInt(n) {
  return n > maxSafeBig || n < -maxSafeBig;
}

// The `Int` of the integer `n`, a BigInt.
function intOfBigInt(n) {
  return n >= -maxSafeBig && n <= maxSafeBig ? toNumber(n) : n;
}

function rejectString(value) {
  if (typeof value === "string") throw new TypeError("An arithmetic operator was applied to a string");
}

// How an arithmetic operator applies to two operands that are not both numbers:
// - `INT`: they are `Int`s, at least one of which is a BigInt. The result is the `Int` of the result on BigInts.
// - `FLOAT`: one is a BigInt `Int` and the other a number that is not an `Int`. The result is that on numbers.
// - `NATIVE`: other operands, to which the operator applies with its JS semantics. These include the BigInts within
//   the safe integers, which are values of the `BigInt` type and not `Int`s: as in JS, the operators compute a BigInt
//   from two BigInts, and reject a BigInt with a number.
// The arithmetic operators reject strings before classifying their operands, except `+` on two strings.
const INT = 0, FLOAT = 1, NATIVE = 2;
function alignment(lhs, rhs) {
  if (typeof lhs === "bigint" && isBigIntInt(lhs)) {
    if (typeof rhs === "number") return isIntNumber(rhs) ? INT : FLOAT;
    return typeof rhs === "bigint" && isBigIntInt(rhs) ? INT : NATIVE;
  }
  if (typeof rhs === "bigint" && isBigIntInt(rhs) && typeof lhs === "number") return isIntNumber(lhs) ? INT : FLOAT;
  return NATIVE;
}

// Whether the result of an arithmetic operator on the numbers `lhs` and `rhs` is the operator's result: it is, unless
// both operands are `Int`s and the result lies beyond the safe integers, where it may be inexact. In that case, the
// operator computes on BigInts instead.
function exactOnNumbers(result, lhs, rhs) {
  return result <= maxSafe && result >= -maxSafe || !(isSafeInteger(lhs) && isSafeInteger(rhs));
}

const RuntimeJS = {
  // The builtin arithmetic operators. The compiler uses the JS operators where both operands of `+` are statically
  // `Str`s, and where an operand is statically a `BigInt` or a fixed-size number.
  // `+` concatenates two strings, and rejects a string with another value.
  plus(lhs, rhs) {
    if (typeof lhs === "number" && typeof rhs === "number") {
      const result = lhs + rhs;
      return exactOnNumbers(result, lhs, rhs) ? result : intOfBigInt(toBigInt(lhs) + toBigInt(rhs));
    }
    const lhsStr = typeof lhs === "string", rhsStr = typeof rhs === "string";
    if (lhsStr && rhsStr) return lhs + rhs;
    if (lhsStr || rhsStr) throw new TypeError("`+` was applied to a string and a value that is not a string");
    switch (alignment(lhs, rhs)) {
      case INT: return intOfBigInt(toBigInt(lhs) + toBigInt(rhs));
      case FLOAT: return toNumber(lhs) + toNumber(rhs);
      default: return lhs + rhs;
    }
  },
  minus(lhs, rhs) {
    if (typeof lhs === "number" && typeof rhs === "number") {
      const result = lhs - rhs;
      return exactOnNumbers(result, lhs, rhs) ? result : intOfBigInt(toBigInt(lhs) - toBigInt(rhs));
    }
    rejectString(lhs);
    rejectString(rhs);
    switch (alignment(lhs, rhs)) {
      case INT: return intOfBigInt(toBigInt(lhs) - toBigInt(rhs));
      case FLOAT: return toNumber(lhs) - toNumber(rhs);
      default: return lhs - rhs;
    }
  },
  times(lhs, rhs) {
    if (typeof lhs === "number" && typeof rhs === "number") {
      const result = lhs * rhs;
      // The product of a zero and a negative number is the negative zero, which is not an `Int`.
      if (result === 0) return isIntNumber(lhs) && isIntNumber(rhs) ? 0 : result;
      return exactOnNumbers(result, lhs, rhs) ? result : intOfBigInt(toBigInt(lhs) * toBigInt(rhs));
    }
    rejectString(lhs);
    rejectString(rhs);
    switch (alignment(lhs, rhs)) {
      case INT: return intOfBigInt(toBigInt(lhs) * toBigInt(rhs));
      case FLOAT: return toNumber(lhs) * toNumber(rhs);
      default: return lhs * rhs;
    }
  },
  // Division gives a `Num`, converting `Int` operands to numbers.
  div(lhs, rhs) {
    if (typeof lhs === "number" && typeof rhs === "number") return lhs / rhs;
    rejectString(lhs);
    rejectString(rhs);
    switch (alignment(lhs, rhs)) {
      case NATIVE: return lhs / rhs;
      default: return toNumber(lhs) / toNumber(rhs);
    }
  },
  // The remainder has the sign of the dividend, except that a zero remainder of `Int`s is the `Int` zero. The
  // remainder of two numbers is exact, and a remainder of `Int`s by zero is NaN, as for numbers, where BigInts throw.
  mod(lhs, rhs) {
    if (typeof lhs === "number" && typeof rhs === "number") {
      const result = lhs % rhs;
      // A zero remainder of a negative dividend is the negative zero, which is not an `Int`.
      return result === 0 && isIntNumber(lhs) && isIntNumber(rhs) ? 0 : result;
    }
    rejectString(lhs);
    rejectString(rhs);
    switch (alignment(lhs, rhs)) {
      case INT: return rhs === 0 ? NaN : intOfBigInt(toBigInt(lhs) % toBigInt(rhs));
      case FLOAT: return toNumber(lhs) % toNumber(rhs);
      default: return lhs % rhs;
    }
  },
  // The quotient of two `Int`s rounded toward zero (`Int.div`). It throws for a zero divisor, as BigInts do, and for
  // operands that are not `Int`s.
  intDiv(dividend, divisor) {
    if (typeof dividend === "number" && typeof divisor === "number" && isIntNumber(dividend) &&
        isIntNumber(divisor)) {
      if (divisor === 0) throw new RangeError("Division by zero");
      // `dividend - dividend % divisor` is a multiple of `divisor` no larger than `dividend` in magnitude, so it and
      // the quotient are safe integers, which the operations on numbers compute exactly. Adding zero turns the
      // negative zero that a negative `divisor` gives for a zero quotient into zero, which is the `Int`.
      return (dividend - dividend % divisor) / divisor + 0;
    }
    if (!RuntimeJS.isInt(dividend) || !RuntimeJS.isInt(divisor))
      throw new TypeError("`Int.div` was applied to a value that is not an `Int`");
    return intOfBigInt(toBigInt(dividend) / toBigInt(divisor));
  },
  // Negation, which gives the `Int` zero for the `Int` zero, and the zero for the negative zero.
  neg(value) {
    if (typeof value === "number") return 0 - value;
    rejectString(value);
    return -value;
  },
  // Unary plus is the identity on `Int`s and `Num`s.
  pos(value) {
    rejectString(value);
    return typeof value === "bigint" && isBigIntInt(value) ? value : +value;
  },
  isInt(value) {
    return typeof value === "number" ? isIntNumber(value) : typeof value === "bigint" && isBigIntInt(value);
  },
  isNum(value) {
    return typeof value === "number" || typeof value === "bigint" && isBigIntInt(value);
  },
  intOfBigInt,
  bitand(lhs, rhs) {
    return lhs & rhs;
  },
  bitnot(v) {
    return ~v;
  },
  bitor(lhs, rhs) {
    return lhs | rhs;
  },
  shl(v, sh) {
    return v << sh;
  },
  try_catch(computation, onError) {
    try { return computation() }
    catch (error) { return onError(error) }
  },
  symbols: {
    definitionMetadata: Symbol.for("mlscript.definitionMetadata"),
    prettyPrint: Symbol.for("mlscript.prettyPrint")
  },
  short_and(lhs, rhs) {
    return lhs && rhs();
  },
  short_or(lhs, rhs) {
    return lhs || rhs();
  }
}

export default RuntimeJS;

