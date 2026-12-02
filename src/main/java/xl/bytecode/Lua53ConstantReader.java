package xl.bytecode;

import java.nio.ByteBuffer;
import java.util.Objects;

class Lua53ConstantReader extends ConstantReader {
  public LuaValue a(ByteBuffer buffer, LuaChunk chunk) {
    int var3 = 255 & buffer.get();
    Objects.requireNonNull(chunk);
    switch (var3) {
      case 0:
        return LuaNil.a;
      case 1:
        return chunk.booleanReader.a(buffer, chunk);
      case 3:
        return chunk.luaIntegerReader.a(buffer, chunk);
      case 4:
        break;
      case 19:
        return chunk.floatReader.a(buffer, chunk);
      case 20:
        break;
      default:
        throw new IllegalStateException();
    }

    return (LuaValue) chunk.stringReader.readElement(buffer, chunk);
  }

  // $VF: synthetic method
  @Override
  public ChunkObject readElement(ByteBuffer buffer, LuaChunk chunk) {
    return this.a(buffer, chunk);
  }
}
