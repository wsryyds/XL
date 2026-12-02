package xl.bytecode;

import java.nio.ByteBuffer;

class Lua52HeaderReader extends ChunkHeaderReader {
  @Override
  protected void a(ByteBuffer buffer, LuaChunk chunk, ChunkHeaderFields headerFields) {
    this.b(buffer, chunk, headerFields);
    this.c(buffer, chunk, headerFields);
    this.d(buffer, chunk, headerFields);
    this.e(buffer, chunk, headerFields);
    this.f(buffer, chunk, headerFields);
    this.g(buffer, chunk, headerFields);
    this.h(buffer, chunk, headerFields);
    this.j(buffer, chunk, headerFields);
    headerFields.c = new LuaNumberReader(headerFields.k, headerFields.l, NumberMode.MODE_NUMBER);
    headerFields.h = PrototypeReader.c;
    headerFields.f = LuaStringReader.a();
    headerFields.g = ConstantReader.a();
    headerFields.i = InstructionStream.DEFAULT_LAYOUT;
  }
}
