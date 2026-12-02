package xl.bytecode;

public abstract class ConstantReader extends ChunkObjectReader {
  public static ClassicConstantReader a() {
    return new ClassicConstantReader();
  }

  public static Lua53ConstantReader b() {
    return new Lua53ConstantReader();
  }
}
