package xl.bytecode;

import java.nio.ByteBuffer;
import java.util.Objects;

public class SizeTReader extends ChunkObjectReader {
  public final int a;
  private ChunkIntegerReader b;

  public SizeTReader(int var1) {
    this.a = var1;
    this.b = new ChunkIntegerReader(var1);
  }

  public SizeT a(ByteBuffer buffer, LuaChunk chunk) {
    SizeT sizeT = new SizeT(this.b.a(buffer, chunk));
    Objects.requireNonNull(chunk);
    return sizeT;
  }

  // $VF: synthetic method
  @Override
  public ChunkObject readElement(ByteBuffer buffer, LuaChunk chunk) {
    return this.a(buffer, chunk);
  }
}
