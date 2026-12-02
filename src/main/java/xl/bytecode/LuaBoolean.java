package xl.bytecode;

public class LuaBoolean extends LuaValue {
  public static final LuaBoolean a = new LuaBoolean(true);
  public static final LuaBoolean b = new LuaBoolean(false);
  private final boolean c;

  private LuaBoolean(boolean var1) {
    this.c = var1;
  }

  @Override
  public String toString() {
    return Boolean.toString(this.c);
  }

  @Override
  public boolean equals(Object other) {
    return this == other;
  }
}
