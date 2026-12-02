package xl.bytecode;

public class LuaString extends LuaValue {
  public final SizeT a;
  public final String b;

  public LuaString(SizeT sizeT, String var2) {
    this.a = sizeT;
    this.b = var2.length() == 0 ? "" : var2.substring(0, var2.length() - 1);
  }

  @Override
  public String b() {
    return this.b;
  }

  @Override
  public String toString() {
    return new String("\"") + this.b + new String("\"");
  }

  @Override
  public boolean equals(Object other) {
    if (other instanceof LuaString) {
      LuaString luaString = (LuaString) other;
      return luaString.b.equals(this.b);
    } else {
      return false;
    }
  }
}
