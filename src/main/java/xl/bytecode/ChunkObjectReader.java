package xl.bytecode;

import java.nio.ByteBuffer;
import java.util.ArrayList;

public abstract class ChunkObjectReader {
  public abstract ChunkObject readElement(ByteBuffer var1, LuaChunk var2);

  public final ParsedList readList(ByteBuffer buffer, LuaChunk chunk) {
    ChunkInteger chunkInteger = chunk.integerReader.b(buffer, chunk);
    ArrayList var4 = new ArrayList();
    chunkInteger.a(new ReadListElement(this, var4, buffer, chunk));
    return new ParsedList(chunkInteger, var4);
  }
}
