package xl.bytecode;

import java.nio.Buffer;
import java.nio.ByteBuffer;

class Lua50HeaderReader extends ChunkHeaderReader {
  private static final double e = 3.1415926535897933E7;

  @Override
  protected void a(ByteBuffer buffer, LuaChunk chunk, ChunkHeaderFields headerFields) {
    headerFields.j = 0;
    this.c(buffer, chunk, headerFields);
    this.d(buffer, chunk, headerFields);
    this.e(buffer, chunk, headerFields);
    this.f(buffer, chunk, headerFields);
    this.i(buffer, chunk, headerFields);
    this.g(buffer, chunk, headerFields);
    LuaNumberReader numberReader =
        new LuaNumberReader(headerFields.k, false, NumberMode.MODE_NUMBER);
    LuaNumberReader numberReader2 =
        new LuaNumberReader(headerFields.k, true, NumberMode.MODE_NUMBER);
    ((Buffer) buffer).mark();
    double var6 = numberReader.a(buffer, chunk).a();
    ((Buffer) buffer).reset();
    double var8 = numberReader2.a(buffer, chunk).a();
    if (var6 == numberReader.a(3.1415926535897933E7)) {
      headerFields.c = numberReader;
    } else {
      if (var8 != numberReader2.a(3.1415926535897933E7)) {
        throw new IllegalStateException(new String("输入字节码使用了无法识别的数值格式: ") + var8);
      }

      headerFields.c = numberReader2;
    }

    headerFields.h = PrototypeReader.a;
    headerFields.f = LuaStringReader.a();
    headerFields.g = ConstantReader.a();
  }
}
