package xl.bytecode;

import java.io.ByteArrayOutputStream;

public class Lua52ChunkWriter {
  private static final byte[] a = new byte[] {27, 76, 117, 97};
  private static final byte[] b = new byte[] {25, -109, 13, 10, 26, 10};
  private final ChunkHeader c;
  private final int d;
  private final ByteArrayOutputStream e;

  private Lua52ChunkWriter(ChunkHeader header, int var2) {
    this.c = header;
    this.d = var2;
    this.e = new ByteArrayOutputStream();
  }

  public static byte[] a(LuaPrototype prototype) throws java.io.IOException {
    c(prototype);
    Lua52ChunkWriter var1 =
        new Lua52ChunkWriter(prototype.chunk.header, prototype.chunk.sizeTReader.a);
    var1.a(prototype.chunk);
    var1.d(prototype);
    return var1.e.toByteArray();
  }

  public static byte[] b(LuaPrototype prototype) throws java.io.IOException {
    c(prototype);
    Lua52ChunkWriter var1 = new Lua52ChunkWriter(prototype.chunk.header, 4);
    var1.a(prototype.chunk);
    var1.d(prototype);
    return var1.e.toByteArray();
  }

  private static void c(LuaPrototype prototype) {
    if (prototype.chunk.version != LuaVersion.LUA_52) {
      throw new IllegalStateException(new String("序列化暂只支持 Lua 5.2 (0x52) 字节码"));
    }
  }

  private void a(LuaChunk chunk) throws java.io.IOException {
    this.e.write(a);
    this.e.write(82);
    this.e.write(0);
    this.e.write(1);
    this.e.write(chunk.integerReader.a);
    this.e.write(this.d);
    this.e.write(4);
    this.e.write(this.c.numberReader.a);
    this.e.write(this.c.numberReader.b ? 1 : 0);
    this.e.write(b);
  }

  private void d(LuaPrototype prototype) {
    this.b(prototype.firstLine);
    this.b(prototype.lastLine);
    this.e.write(prototype.parameterCount & 0xFF);
    this.e.write(prototype.varargFlags & 0xFF);
    this.e.write(prototype.maxStackSize & 0xFF);
    this.b(prototype.instructions.length);

    for (int index = 0; index < prototype.instructions.length; index++) {
      this.b(prototype.instructions[index]);
    }

    this.b(prototype.constants.length);

    for (int var7 = 0; var7 < prototype.constants.length; var7++) {
      this.a(prototype.constants[var7]);
    }

    this.b(prototype.children.length);

    for (int var8 = 0; var8 < prototype.children.length; var8++) {
      this.d(prototype.children[var8]);
    }

    this.b(prototype.upvalues.length);

    for (int var9 = 0; var9 < prototype.upvalues.length; var9++) {
      UpvalueInfo upvalue = prototype.upvalues[var9];
      this.e.write(upvalue.inStack ? 1 : 0);
      this.e.write(upvalue.index & 0xFF);
    }

    this.a(prototype.sourceName != null ? prototype.sourceName.b() : "");
    ParsedList parsedList = prototype.lineInfo;
    int var11 = parsedList == null ? 0 : parsedList.a.a();
    this.b(var11);

    for (int var4 = 0; var4 < var11; var4++) {
      this.b(((ChunkInteger) parsedList.a(var4)).a());
    }

    this.b(prototype.locals.length);

    for (int var12 = 0; var12 < prototype.locals.length; var12++) {
      LocalVariableInfo localInfo = prototype.locals[var12];
      this.a(localInfo.nameBytes.b());
      this.b(localInfo.startPc);
      this.b(localInfo.endPc);
    }

    ParsedList parsedList2 = prototype.upvalueNames;
    int var14 = parsedList2 == null ? 0 : parsedList2.a.a();
    this.b(var14);

    for (int var6 = 0; var6 < var14; var6++) {
      this.a(((LuaString) parsedList2.a(var6)).b());
    }
  }

  private void a(LuaValue luaValue) {
    if (luaValue instanceof LuaNil) {
      this.e.write(0);
    } else if (luaValue instanceof LuaBoolean) {
      this.e.write(1);
      this.e.write(luaValue.toString().equals(new String("true")) ? 1 : 0);
    } else if (luaValue instanceof LuaNumber) {
      this.e.write(3);
      LuaNumber var2 = (LuaNumber) luaValue;
      double var3 = var2.a();
      switch (this.c.numberReader.a) {
        case 4:
          if (this.c.numberReader.b) {
            this.b((int) var3);
          } else {
            this.b(Float.floatToIntBits((float) var3));
          }
          break;
        case 8:
          if (this.c.numberReader.b) {
            this.b((long) var3);
          } else {
            this.b(Double.doubleToLongBits(var3));
          }
          break;
        default:
          throw new IllegalStateException(new String("不支持的 number 大小: ") + this.c.numberReader.a);
      }
    } else {
      if (!(luaValue instanceof LuaString)) {
        throw new IllegalStateException(
            new String("不支持的常量类型: ") + luaValue.getClass().getSimpleName());
      }

      this.e.write(4);
      this.a(((LuaString) luaValue).b());
    }
  }

  private void a(String var1) {
    if (var1.isEmpty()) {
      this.a(0L);
    } else {
      this.a((long) (var1.length() + 1));
      int var2 = 0;
      {
        while (true) {
          if (var2 >= var1.length()) {
            this.e.write(0);
            return;
          }

          this.e.write(var1.charAt(var2) & 255);
          var2++;
        }
      }
    }
  }

  private void a(long var1) {
    switch (this.d) {
      case 1:
        this.e.write((int) (var1 & 255L));

        return;
      case 2:
        this.a((int) var1);

        return;
      case 3:
        throw new IllegalStateException(new String("不支持的 size_t 大小: ") + this.d);
      case 4:
        this.b((int) var1);
        {
          return;
        }

      case 5:
        throw new IllegalStateException(new String("不支持的 size_t 大小: ") + this.d);
      case 6:
        throw new IllegalStateException(new String("不支持的 size_t 大小: ") + this.d);
      case 7:
        throw new IllegalStateException(new String("不支持的 size_t 大小: ") + this.d);
      case 8:
        this.b(var1);
        {
          return;
        }

      default:
        throw new IllegalStateException(new String("不支持的 size_t 大小: ") + this.d);
    }
  }

  private void a(int var1) {
    this.e.write(var1 & 0xFF);
    this.e.write(var1 >>> 8 & 0xFF);
  }

  private void b(int var1) {
    this.e.write(var1 & 0xFF);
    this.e.write(var1 >>> 8 & 0xFF);
    this.e.write(var1 >>> 16 & 0xFF);
    this.e.write(var1 >>> 24 & 0xFF);
  }

  private void b(long var1) {
    for (int index = 0; index < 8; index++) {
      this.e.write((int) (var1 >>> 8 * index & 255L));
    }
  }
}
