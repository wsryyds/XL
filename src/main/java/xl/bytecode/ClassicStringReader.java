package xl.bytecode;

import java.nio.ByteBuffer;
import java.util.Objects;

class ClassicStringReader extends LuaStringReader {
  public LuaString a(ByteBuffer buffer, LuaChunk chunk) {
    SizeT sizeT = chunk.sizeTReader.a(buffer, chunk);
    StringBuilder builder = (StringBuilder) this.a.get();
    builder.setLength(0);
    sizeT.a(new ReadClassicStringByte(this, builder, buffer));
    String var5 = builder.toString();
    Objects.requireNonNull(chunk);
    return new LuaString(sizeT, var5);
  }

  // $VF: synthetic method
  @Override
  public ChunkObject readElement(ByteBuffer buffer, LuaChunk chunk) {
    return this.a(buffer, chunk);
  }
}
