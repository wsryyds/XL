package xl.bytecode;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Objects;

public abstract class ChunkHeaderReader extends ChunkObjectReader {
  public static final ChunkHeaderReader a = new Lua50HeaderReader();
  public static final ChunkHeaderReader b = new Lua51HeaderReader();
  public static final ChunkHeaderReader c = new Lua52HeaderReader();
  public static final ChunkHeaderReader d = new Lua53HeaderReader();
  private static final byte[] e = new byte[] {25, -109, 13, 10, 26, 10};

  public ChunkHeader readHeader(ByteBuffer buffer, LuaChunk chunk) {
    ChunkHeaderFields headerFields = new ChunkHeaderFields();
    this.a(buffer, chunk, headerFields);
    LuaBooleanReader var4 = new LuaBooleanReader();
    LocalVariableReader var5 = new LocalVariableReader();
    UpvalueReader var6 = new UpvalueReader();
    return new ChunkHeader(
        headerFields.j,
        headerFields.a,
        headerFields.b,
        var4,
        headerFields.c,
        headerFields.d,
        headerFields.e,
        headerFields.f,
        headerFields.g,
        var5,
        var6,
        headerFields.h,
        headerFields.i);
  }

  protected abstract void a(ByteBuffer var1, LuaChunk var2, ChunkHeaderFields var3);

  protected void b(ByteBuffer buffer, LuaChunk chunk, ChunkHeaderFields headerFields) {
    int var4 = 255 & buffer.get();
    if (var4 != 0) {
      throw new IllegalStateException(new String("输入字节码使用了非标准 Lua 格式: ") + var4);
    }

    headerFields.j = var4;
    Objects.requireNonNull(chunk);
  }

  protected void c(ByteBuffer buffer, LuaChunk chunk, ChunkHeaderFields headerFields) {
    label27:
    {
      int var4 = 255 & buffer.get();
      switch (var4) {
        case 0:
          buffer.order(ByteOrder.BIG_ENDIAN);
          {
            break label27;
          }

        case 1:
          buffer.order(ByteOrder.LITTLE_ENDIAN);
          {
            break label27;
          }

        default:
          throw new IllegalStateException(new String("输入字节码的字节序无效: ") + var4);
      }
    }

    Objects.requireNonNull(chunk);
  }

  protected void d(ByteBuffer buffer, LuaChunk chunk, ChunkHeaderFields headerFields) {
    int var4 = 255 & buffer.get();
    Objects.requireNonNull(chunk);
    headerFields.a = new ChunkIntegerReader(var4);
  }

  protected void e(ByteBuffer buffer, LuaChunk chunk, ChunkHeaderFields headerFields) {
    int var4 = 255 & buffer.get();
    Objects.requireNonNull(chunk);
    headerFields.b = new SizeTReader(var4);
  }

  protected void f(ByteBuffer buffer, LuaChunk chunk, ChunkHeaderFields headerFields) {
    int var4 = 255 & buffer.get();
    Objects.requireNonNull(chunk);
    if (var4 != 4) {
      throw new IllegalStateException(new String("输入字节码使用了不支持的指令大小: ") + var4 + new String(" 字节"));
    }
  }

  protected void g(ByteBuffer buffer, LuaChunk chunk, ChunkHeaderFields headerFields) {
    int var4 = 255 & buffer.get();
    Objects.requireNonNull(chunk);
    headerFields.k = var4;
  }

  protected void h(ByteBuffer buffer, LuaChunk chunk, ChunkHeaderFields headerFields) {
    int var4 = 255 & buffer.get();
    Objects.requireNonNull(chunk);
    if (var4 > 1) {
      throw new IllegalStateException(new String("输入字节码的 Lua 数值整数性编码无效: ") + var4);
    }

    headerFields.l = var4 == 1;
  }

  protected void i(ByteBuffer buffer, LuaChunk chunk, ChunkHeaderFields headerFields) {
    int var4 = 255 & buffer.get();
    int var5 = 255 & buffer.get();
    int var6 = 255 & buffer.get();
    int var7 = 255 & buffer.get();
    Objects.requireNonNull(chunk);
    headerFields.i = new Lua50InstructionLayout(var4, var5, var6, var7);
  }

  protected void j(ByteBuffer buffer, LuaChunk chunk, ChunkHeaderFields headerFields) {
    int var4 = 0;

    while (var4 < e.length) {
      if (buffer.get() != e[var4]) {
        throw new IllegalStateException(new String("输入文件缺少有效 Lua 字节码的完整头部（文件可能已损坏）。"));
      }

      var4++;
    }
  }

  // $VF: synthetic method
  @Override
  public ChunkObject readElement(ByteBuffer buffer, LuaChunk chunk) {
    return this.readHeader(buffer, chunk);
  }
}
