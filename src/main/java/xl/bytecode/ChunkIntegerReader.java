package xl.bytecode;

import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Objects;

public class ChunkIntegerReader extends ChunkObjectReader {
  public final int a;

  public ChunkIntegerReader(int var1) {
    this.a = var1;
  }

  protected ChunkInteger a(ByteBuffer buffer, LuaChunk chunk) {
    switch (this.a) {
      case 0:
        ChunkInteger chunkInteger = new ChunkInteger(0);

        return chunkInteger;
      case 1:
        ChunkInteger chunkInteger2 = new ChunkInteger(buffer.get());
        {
          return chunkInteger2;
        }

      case 2:
        ChunkInteger chunkInteger3 = new ChunkInteger(buffer.getShort());

        return chunkInteger3;
      case 3:
        break;
      case 4:
        ChunkInteger chunkInteger4 = new ChunkInteger(buffer.getInt());

        return chunkInteger4;
      default:
    }

    byte[] var4 = new byte[this.a];
    int var5 = 0;
    byte var6 = 1;
    if (buffer.order() == ByteOrder.LITTLE_ENDIAN) {
      var5 = this.a - 1;
      var6 = -1;
    } else {
    }

    int var7 = var5;

    while (true) {
      if (var7 >= 0) {
        if (var7 < this.a) {
          var4[var7] = buffer.get();
          var7 += var6;

          continue;
        }

        break;
      }

      break;
    }

    ChunkInteger chunkInteger5 = new ChunkInteger(new BigInteger(var4));

    return chunkInteger5;
  }

  public ChunkInteger b(ByteBuffer buffer, LuaChunk chunk) {
    ChunkInteger chunkInteger = this.a(buffer, chunk);
    Objects.requireNonNull(chunk);
    return chunkInteger;
  }

  // $VF: synthetic method
  @Override
  public ChunkObject readElement(ByteBuffer buffer, LuaChunk chunk) {
    return this.b(buffer, chunk);
  }
}
