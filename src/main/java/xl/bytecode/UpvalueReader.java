package xl.bytecode;

import java.nio.ByteBuffer;

public class UpvalueReader extends ChunkObjectReader {
  public UpvalueInfo a(ByteBuffer buffer, LuaChunk chunk) {
    UpvalueInfo upvalue = new UpvalueInfo();
    upvalue.inStack = buffer.get() != 0;
    upvalue.index = 255 & buffer.get();
    return upvalue;
  }

  // $VF: synthetic method
  @Override
  public ChunkObject readElement(ByteBuffer buffer, LuaChunk chunk) {
    return this.a(buffer, chunk);
  }
}
