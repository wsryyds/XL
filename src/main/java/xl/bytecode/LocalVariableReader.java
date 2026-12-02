package xl.bytecode;

import java.nio.ByteBuffer;
import java.util.Objects;

public class LocalVariableReader extends ChunkObjectReader {
  public LocalVariableInfo a(ByteBuffer buffer, LuaChunk chunk) {
    LuaString luaString = (LuaString) chunk.stringReader.readElement(buffer, chunk);
    ChunkInteger chunkInteger = chunk.integerReader.b(buffer, chunk);
    ChunkInteger chunkInteger2 = chunk.integerReader.b(buffer, chunk);
    Objects.requireNonNull(chunk);
    return new LocalVariableInfo(luaString, chunkInteger, chunkInteger2);
  }

  // $VF: synthetic method
  @Override
  public ChunkObject readElement(ByteBuffer buffer, LuaChunk chunk) {
    return this.a(buffer, chunk);
  }
}
