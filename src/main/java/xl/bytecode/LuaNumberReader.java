package xl.bytecode;

import java.nio.ByteBuffer;
import java.util.Objects;

public class LuaNumberReader extends ChunkObjectReader {
  public final int a;
  public final boolean b;
  public final NumberMode c;

  public LuaNumberReader(int var1, boolean var2, NumberMode var3) {
    this.a = var1;
    this.b = var2;
    this.c = var3;
    if (var1 != 4 && var1 != 8) {
      throw new IllegalStateException(new String("输入字节码使用了不支持的 Lua 数值大小: ") + var1);
    }
  }

  public double a(double var1) {
    if (this.b) {
      switch (this.a) {
        case 4:
          return (int) var1;
        case 8:
          return (long) var1;
        default:
      }
    } else {
      switch (this.a) {
        case 4:
          return (float) var1;
        case 8:
          return var1;
        default:
      }
    }

    throw new IllegalStateException(new String("输入字节码使用了不支持的 Lua 数值格式"));
  }

  public LuaNumber a(ByteBuffer buffer, LuaChunk chunk) {
    LuaNumber var3 = null;
    if (this.b) {
      switch (this.a) {
        case 4:
          var3 = new IntNumber(buffer.getInt());

          break;
        case 8:
          var3 = new LongNumber(buffer.getLong());

          break;
        default:
      }
    } else {
      switch (this.a) {
        case 4:
          var3 = new FloatNumber(buffer.getFloat(), this.c);

          break;
        case 8:
          var3 = new DoubleNumber(buffer.getDouble(), this.c);

          break;
        default:
      }
    }

    if (var3 == null) {
      throw new IllegalStateException(new String("输入字节码使用了不支持的 Lua 数值格式"));
    }

    Objects.requireNonNull(chunk);
    return var3;
  }

  // $VF: synthetic method
  @Override
  public ChunkObject readElement(ByteBuffer buffer, LuaChunk chunk) {
    return this.a(buffer, chunk);
  }
}
