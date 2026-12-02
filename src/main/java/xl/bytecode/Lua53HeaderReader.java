package xl.bytecode;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.Objects;

class Lua53HeaderReader extends ChunkHeaderReader {
  protected void k(ByteBuffer buffer, LuaChunk chunk, ChunkHeaderFields headerFields) {
    int var4 = 255 & buffer.get();
    Objects.requireNonNull(chunk);
    if (var4 < 2) {
      throw new IllegalStateException(new String("输入字节码的整数大小过小: ") + var4);
    }

    headerFields.m = var4;
  }

  protected void l(ByteBuffer buffer, LuaChunk chunk, ChunkHeaderFields headerFields) {
    int var4 = 255 & buffer.get();
    Objects.requireNonNull(chunk);
    headerFields.n = var4;
  }

  @Override
  protected void a(ByteBuffer buffer, LuaChunk chunk, ChunkHeaderFields headerFields) {
    label42:
    {
      this.b(buffer, chunk, headerFields);
      this.j(buffer, chunk, headerFields);
      this.d(buffer, chunk, headerFields);
      this.e(buffer, chunk, headerFields);
      this.f(buffer, chunk, headerFields);
      this.k(buffer, chunk, headerFields);
      this.l(buffer, chunk, headerFields);
      byte[] var4 = new byte[headerFields.m];
      buffer.get(var4);
      if (var4[0] == 120) {
        if (var4[1] == 86) {
          buffer.order(ByteOrder.LITTLE_ENDIAN);

          break label42;
        }
      } else {
      }

      if (var4[headerFields.m - 1] != 120) {
        throw new IllegalStateException(new String("输入字节码的字节序无效: ") + Arrays.toString(var4));
      }

      if (var4[headerFields.m - 2] != 86) {
        throw new IllegalStateException(new String("输入字节码的字节序无效: ") + Arrays.toString(var4));
      }

      buffer.order(ByteOrder.BIG_ENDIAN);
    }

    headerFields.d = new LuaNumberReader(headerFields.m, true, NumberMode.MODE_INTEGER);
    headerFields.e = new LuaNumberReader(headerFields.n, false, NumberMode.MODE_FLOAT);
    headerFields.h = PrototypeReader.d;
    headerFields.f = LuaStringReader.b();
    headerFields.g = ConstantReader.b();
    headerFields.i = InstructionStream.DEFAULT_LAYOUT;
    double var5 = headerFields.e.a(buffer, chunk).a();
    if (var5 != headerFields.e.a(370.5)) {
      throw new IllegalStateException(new String("输入字节码使用了无法识别的浮点数格式: ") + var5);
    }
  }
}
