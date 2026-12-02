package xl.bytecode;

import java.nio.ByteBuffer;

class Lua50PrototypeReader extends PrototypeReader {
  @Override
  protected void a(ByteBuffer buffer, LuaChunk chunk, PrototypeFields prototypeFields) {
    prototypeFields.a = (LuaString) chunk.stringReader.readElement(buffer, chunk);
    prototypeFields.b = chunk.integerReader.b(buffer, chunk).a();
    prototypeFields.c = 0;
    prototypeFields.d = 255 & buffer.get();
    prototypeFields.n = new UpvalueInfo[prototypeFields.d];
    int var4 = 0;

    while (var4 < prototypeFields.d) {
      prototypeFields.n[var4] = new UpvalueInfo();
      var4++;
    }

    prototypeFields.e = 255 & buffer.get();
    prototypeFields.f = 255 & buffer.get();
    prototypeFields.g = 255 & buffer.get();
    this.d(buffer, chunk, prototypeFields);
    this.c(buffer, chunk, prototypeFields);
    this.b(buffer, chunk, prototypeFields);
  }

  @Override
  protected void d(ByteBuffer buffer, LuaChunk chunk, PrototypeFields prototypeFields) {
    super.d(buffer, chunk, prototypeFields);
  }

  @Override
  protected void e(ByteBuffer buffer, LuaChunk chunk, PrototypeFields prototypeFields) {
    ParsedList parsedList = chunk.upvalueReader.readList(buffer, chunk);
    prototypeFields.d = parsedList.a.a();
    prototypeFields.n = (UpvalueInfo[]) parsedList.a(new UpvalueInfo[prototypeFields.d]);
  }
}
