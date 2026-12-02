package xl.bytecode;

public abstract class LuaNumber extends LuaValue {
  public static LuaNumber a(int var0) {
    return new IntNumber(var0);
  }

  public static LuaNumber a(double var0) {
    return new DoubleNumber(var0, NumberMode.MODE_NUMBER);
  }

  @Override
  public abstract String toString();

  public abstract double a();
}
