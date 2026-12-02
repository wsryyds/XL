package xl.bytecode;

public class LocalVariableInfo extends ChunkObject {
  public final LuaString nameBytes;
  public final int startPc;
  public final int endPc;
  public boolean d = false;

  public LocalVariableInfo(
      LuaString luaString, ChunkInteger chunkInteger, ChunkInteger chunkInteger2) {
    this.nameBytes = luaString;
    this.startPc = chunkInteger.a();
    this.endPc = chunkInteger2.a();
  }

  @Override
  public String toString() {
    String value = this.nameBytes.b();
    return value.replaceAll(new String("[^a-zA-Z0-9_]"), new String("_"));
  }
}
