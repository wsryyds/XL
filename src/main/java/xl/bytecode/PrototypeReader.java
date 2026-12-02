package xl.bytecode;

import java.nio.ByteBuffer;
import java.util.Objects;

public class PrototypeReader extends ChunkObjectReader {
  public static final PrototypeReader a = new Lua50PrototypeReader();
  public static final PrototypeReader b = new PrototypeReader();
  public static final PrototypeReader c = new Lua52PrototypeReader();
  public static final PrototypeReader d = new Lua53PrototypeReader();

  public LuaPrototype readPrototype(ByteBuffer buffer, LuaChunk chunk) {
    Objects.requireNonNull(chunk);
    Objects.requireNonNull(chunk);
    PrototypeFields prototypeFields = new PrototypeFields();
    this.a(buffer, chunk, prototypeFields);
    LuaPrototype prototype =
        new LuaPrototype(
            chunk,
            prototypeFields.i,
            (LocalVariableInfo[])
                prototypeFields.m.a(new LocalVariableInfo[prototypeFields.m.a.a()]),
            (LuaValue[]) prototypeFields.j.a(new LuaValue[prototypeFields.j.a.a()]),
            prototypeFields.n,
            (LuaPrototype[]) prototypeFields.k.a(new LuaPrototype[prototypeFields.k.a.a()]),
            prototypeFields.g,
            prototypeFields.d,
            prototypeFields.e,
            prototypeFields.f);
    prototype.firstLine = prototypeFields.b;
    prototype.lastLine = prototypeFields.c;
    prototype.sourceName = prototypeFields.a;
    prototype.lineInfo = prototypeFields.l;
    prototype.upvalueNames = prototypeFields.o;
    LuaPrototype[] prototypes = prototype.children;
    int elementCount = prototypes.length;
    int var7 = 0;
    {
      while (true) {
        if (var7 >= elementCount) {
          if (prototypeFields.l.a.a() == 0) {
            if (prototypeFields.m.a.a() == 0) {
              prototype.strippedDebugInfo = true;
            } else {
            }
          } else {
          }

          return prototype;
        }

        LuaPrototype prototype2 = prototypes[var7];
        prototype2.parent = prototype;
        var7++;
      }
    }
  }

  protected void a(ByteBuffer buffer, LuaChunk chunk, PrototypeFields prototypeFields) {
    prototypeFields.a = (LuaString) chunk.stringReader.readElement(buffer, chunk);
    prototypeFields.b = chunk.integerReader.b(buffer, chunk).a();
    prototypeFields.c = chunk.integerReader.b(buffer, chunk).a();
    prototypeFields.d = 255 & buffer.get();
    prototypeFields.e = 255 & buffer.get();
    prototypeFields.f = 255 & buffer.get();
    prototypeFields.g = 255 & buffer.get();
    this.b(buffer, chunk, prototypeFields);
    this.c(buffer, chunk, prototypeFields);
    this.e(buffer, chunk, prototypeFields);
    this.d(buffer, chunk, prototypeFields);
  }

  protected void b(ByteBuffer buffer, LuaChunk chunk, PrototypeFields prototypeFields) {
    Objects.requireNonNull(chunk);
    prototypeFields.h = chunk.integerReader.b(buffer, chunk).a();
    prototypeFields.i = new int[prototypeFields.h];
    int var4 = 0;
    {
      while (true) {
        if (var4 >= prototypeFields.h) {
          return;
        }

        prototypeFields.i[var4] = buffer.getInt();
        Objects.requireNonNull(chunk);
        var4++;
      }
    }
  }

  protected void c(ByteBuffer buffer, LuaChunk chunk, PrototypeFields prototypeFields) {
    Objects.requireNonNull(chunk);
    prototypeFields.j = chunk.constantReader.readList(buffer, chunk);
    Objects.requireNonNull(chunk);
    prototypeFields.k = chunk.prototypeReader.readList(buffer, chunk);
  }

  protected void d(ByteBuffer buffer, LuaChunk chunk, PrototypeFields prototypeFields) {
    Objects.requireNonNull(chunk);
    prototypeFields.l = chunk.integerReader.readList(buffer, chunk);
    Objects.requireNonNull(chunk);
    prototypeFields.m = chunk.localReader.readList(buffer, chunk);
    Objects.requireNonNull(chunk);
    ParsedList parsedList = chunk.stringReader.readList(buffer, chunk);
    prototypeFields.o = parsedList;
    int var5 = 0;

    while (var5 < parsedList.a.a()) {
      prototypeFields.n[var5].name = ((LuaString) parsedList.a(var5)).b();
      var5++;
    }
  }

  protected void e(ByteBuffer buffer, LuaChunk chunk, PrototypeFields prototypeFields) {
    prototypeFields.n = new UpvalueInfo[prototypeFields.d];
    int var4 = 0;

    while (var4 < prototypeFields.d) {
      prototypeFields.n[var4] = new UpvalueInfo();
      var4++;
    }
  }

  // $VF: synthetic method
  @Override
  public ChunkObject readElement(ByteBuffer buffer, LuaChunk chunk) {
    return this.readPrototype(buffer, chunk);
  }
}
