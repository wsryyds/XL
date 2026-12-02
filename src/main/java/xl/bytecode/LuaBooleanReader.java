package xl.bytecode;

import java.nio.ByteBuffer;
import java.util.Objects;

public class LuaBooleanReader extends ChunkObjectReader {
  public LuaBoolean a(ByteBuffer buffer, LuaChunk chunk) {
    byte var3 = buffer.get();
    if ((var3 & -2) != 0) {
      throw new IllegalStateException();
    }

    LuaBoolean var4 = var3 == 0 ? LuaBoolean.b : LuaBoolean.a;
    Objects.requireNonNull(chunk);
    return var4;
  }

  // $VF: synthetic method
  @Override
  public ChunkObject readElement(ByteBuffer buffer, LuaChunk chunk) {
    return this.a(buffer, chunk);
  }
}
