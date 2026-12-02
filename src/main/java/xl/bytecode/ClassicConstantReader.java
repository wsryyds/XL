package xl.bytecode;

import java.nio.ByteBuffer;
import java.util.Objects;

class ClassicConstantReader extends ConstantReader {
  public LuaValue a(ByteBuffer buffer, LuaChunk chunk) {
    int var3 = 255 & buffer.get();
    Objects.requireNonNull(chunk);
    switch (var3) {
      case 0:
        byte var10 = 114;
        return LuaNil.a;
      case 1:
        return chunk.booleanReader.a(buffer, chunk);
      case 2:
        break;
      case 3:
        return chunk.numberReader.a(buffer, chunk);
      case 4:
        return (LuaValue) chunk.stringReader.readElement(buffer, chunk);
      default:
    }

    throw new IllegalStateException();
  }

  // $VF: synthetic method
  @Override
  public ChunkObject readElement(ByteBuffer buffer, LuaChunk chunk) {
    return this.a(buffer, chunk);
  }
}
