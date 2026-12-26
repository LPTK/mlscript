package hkmc2
package codegen
package javabackend

/** Runtime support written alongside the generated classes. Keep the Java code independent
  * of the compiler and Scala so javac needs only a JDK and these sources. */
private object JavaRuntime:
  val source = JavaCompiler.Source("MlsRuntime", """package mlscript.generated;

public final class MlsRuntime {
  private MlsRuntime() {}

  public enum Unit { INSTANCE }
  public interface Fn { Object apply(Object[] args); }

  public static void checkArity(Object[] args, int min, int max) {
    if (args.length < min || args.length > max) throw new IllegalArgumentException("Wrong number of arguments");
  }

  public static final class Tuple {
    private final Object[] values;
    private final boolean mutable;

    public Tuple(boolean mutable, Object[] values) {
      this.values = values;
      this.mutable = mutable;
    }

    public int length() { return values.length; }
    public Object get(int i) { return values[i < 0 ? values.length + i : i]; }
    public void set(int i, Object value) {
      if (!mutable) throw new IllegalStateException("Cannot update an immutable tuple");
      values[i < 0 ? values.length + i : i] = value;
    }

    public String toString() { return display(this); }
  }

  // A mutable tuple can contain itself. Only suppress a repeated occurrence
  // on the active path, so sharing does not change the printed value.
  public static String display(Object value) {
    return display(value, null);
  }

  private static String display(Object value, java.util.Set<Tuple> path) {
    if (value == Unit.INSTANCE) return "()";
    if (value instanceof Fn) return "<function>";
    if (value instanceof Tuple tuple) {
      if (path == null) path = new java.util.HashSet<>();
      if (!path.add(tuple)) return "...";
      var result = new java.util.StringJoiner(", ", "[", "]");
      for (var element : tuple.values) result.add(display(element, path));
      path.remove(tuple);
      return result.toString();
    }
    if (value == null || value instanceof String || value instanceof Boolean || value instanceof Number)
      return String.valueOf(value);
    return value.getClass().getSimpleName();
  }

  public static Object discard(Object value) { return null; }
  public static RuntimeException error(Object value) {
    return value instanceof RuntimeException e ? e : new RuntimeException(display(value));
  }

  public static boolean same(Object a, Object b) {
    if (a instanceof Number x && b instanceof Number y) {
      if (x instanceof Long || y instanceof Long) return a.equals(b);
      return x.doubleValue() == y.doubleValue();
    }
    if (a instanceof String || a instanceof Boolean) return a.equals(b);
    return a == b;
  }

  public static Object add(Object a, Object b) {
    if (a instanceof String || b instanceof String) return display(a) + display(b);
    if (a instanceof Integer x && b instanceof Integer y) return Math.addExact(x, y);
    return ((Number) a).doubleValue() + ((Number) b).doubleValue();
  }

  public static Number subtract(Number a, Number b) {
    if (a instanceof Integer x && b instanceof Integer y) return Math.subtractExact(x, y);
    return a.doubleValue() - b.doubleValue();
  }

  public static Number multiply(Number a, Number b) {
    if (a instanceof Integer x && b instanceof Integer y) return Math.multiplyExact(x, y);
    return a.doubleValue() * b.doubleValue();
  }

  public static Number divide(Number a, Number b) {
    if (a instanceof Integer x && b instanceof Integer y) return Math.toIntExact((long) x / y);
    return a.doubleValue() / b.doubleValue();
  }

  public static Number remainder(Number a, Number b) {
    if (a instanceof Integer x && b instanceof Integer y) return x % y;
    return a.doubleValue() % b.doubleValue();
  }
}
""")
