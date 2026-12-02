package xl.bytecode;

import java.nio.ByteBuffer;
import java.util.Objects;

class Lua53StringReader extends LuaStringReader {
  public LuaString a(ByteBuffer buffer, LuaChunk chunk) {
    int var4 = 255 & buffer.get();
    SizeT sizeT;
    if (var4 == 255) {
      sizeT = chunk.sizeTReader.a(buffer, chunk);
    } else {
      sizeT = new SizeT(var4);
    }

    StringBuilder builder = (StringBuilder) this.a.get();
    builder.setLength(0);
    sizeT.a(new ReadLua53StringByte(this, builder, buffer));
    builder.append('\u0000');
    String var6 = builder.toString();
    Objects.requireNonNull(chunk);
    return new LuaString(sizeT, var6);
  }

  // $VF: synthetic method
  @Override
  public ChunkObject readElement(ByteBuffer buffer, LuaChunk chunk) {
    return this.a(buffer, chunk);
  }
}
