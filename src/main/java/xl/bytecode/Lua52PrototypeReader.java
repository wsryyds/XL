package xl.bytecode;

import java.nio.ByteBuffer;

class Lua52PrototypeReader extends PrototypeReader {
  @Override
  protected void a(ByteBuffer buffer, LuaChunk chunk, PrototypeFields prototypeFields) {
    prototypeFields.b = chunk.integerReader.b(buffer, chunk).a();
    prototypeFields.c = chunk.integerReader.b(buffer, chunk).a();
    prototypeFields.e = 255 & buffer.get();
    prototypeFields.f = 255 & buffer.get();
    prototypeFields.g = 255 & buffer.get();
    this.b(buffer, chunk, prototypeFields);
    this.c(buffer, chunk, prototypeFields);
    this.e(buffer, chunk, prototypeFields);
    this.d(buffer, chunk, prototypeFields);
  }

  @Override
  protected void d(ByteBuffer buffer, LuaChunk chunk, PrototypeFields prototypeFields) {
    prototypeFields.a = (LuaString) chunk.stringReader.readElement(buffer, chunk);
    super.d(buffer, chunk, prototypeFields);
  }

  @Override
  protected void e(ByteBuffer buffer, LuaChunk chunk, PrototypeFields prototypeFields) {
    ParsedList parsedList = chunk.upvalueReader.readList(buffer, chunk);
    prototypeFields.d = parsedList.a.a();
    prototypeFields.n = (UpvalueInfo[]) parsedList.a(new UpvalueInfo[prototypeFields.d]);
  }
}
