package xl.bytecode;

public abstract class LuaStringReader extends ChunkObjectReader {
  protected ThreadLocal a = new StringBuilderThreadLocal(this);

  public static ClassicStringReader a() {
    return new ClassicStringReader();
  }

  public static Lua53StringReader b() {
    return new Lua53StringReader();
  }
}
