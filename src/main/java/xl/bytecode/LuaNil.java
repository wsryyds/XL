package xl.bytecode;

public class LuaNil extends LuaValue {
  public static final LuaNil a = new LuaNil();

  private LuaNil() {}

  @Override
  public boolean equals(Object other) {
    return this == other;
  }
}
