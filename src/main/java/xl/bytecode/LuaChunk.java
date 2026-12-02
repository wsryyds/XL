package xl.bytecode;

import java.nio.ByteBuffer;

public class LuaChunk {
  private static final byte[] LUA_SIGNATURE = new byte[] {27, 76, 117, 97};
  public final boolean a = false;
  public final ChunkParseOptions options;
  public final LuaVersion version;
  public final ChunkHeader header;
  public final ChunkIntegerReader integerReader;
  public final SizeTReader sizeTReader;
  public final LuaBooleanReader booleanReader;
  public final LuaNumberReader numberReader;
  public final LuaNumberReader floatReader;
  public final LuaNumberReader luaIntegerReader;
  public final LuaStringReader stringReader;
  public final ConstantReader constantReader;
  public final LocalVariableReader localReader;
  public final UpvalueReader upvalueReader;
  public final PrototypeReader prototypeReader;
  public final InstructionLayout instructionLayout;
  public final LuaPrototype mainPrototype;

  public LuaChunk(ByteBuffer buffer, ChunkParseOptions parseOptions) {
    this.options = parseOptions;

    for (int index = 0; index < LUA_SIGNATURE.length; index++) {
      if (buffer.get() != LUA_SIGNATURE[index]) {
        throw new IllegalStateException(new String("输入文件不具有有效的 Lua 字节码签名。"));
      }
    }

    int var6 = 255 & buffer.get();
    switch (var6) {
      case 80:
        this.version = LuaVersion.LUA_50;
        break;
      case 81:
        this.version = LuaVersion.LUA_51;
        break;
      case 82:
        this.version = LuaVersion.LUA_52;
        break;
      case 83:
        this.version = LuaVersion.LUA_53;
        break;
      default:
        int var4 = var6 >> 4;
        int var5 = var6 & 15;
        System.err.println(
            new String("[警告] 未知或魔改版本 0x")
                + Integer.toHexString(var6)
                + new String(" (")
                + var4
                + new String(".")
                + var5
                + new String(")，自动回退按最接近的 Lua 5.2 解析"));
        this.version = LuaVersion.LUA_52;
    }

    this.header = this.version.headerReader().readHeader(buffer, this);
    this.integerReader = this.header.integerReader;
    this.sizeTReader = this.header.sizeTReader;
    this.booleanReader = this.header.booleanReader;
    this.numberReader = this.header.numberReader;
    this.floatReader = this.header.floatReader;
    this.luaIntegerReader = this.header.luaIntegerReader;
    this.stringReader = this.header.stringReader;
    this.constantReader = this.header.constantReader;
    this.localReader = this.header.localReader;
    this.upvalueReader = this.header.upvalueReader;
    this.prototypeReader = this.header.prototypeReader;
    this.instructionLayout = this.header.instructionLayout;
    int var7 = -1;
    if (var6 >= 83) {
      var7 = 255 & buffer.get();
    }

    this.mainPrototype = this.prototypeReader.readPrototype(buffer, this);
    if (var7 >= 0 && this.mainPrototype.upvalueCount != var7) {
      throw new IllegalStateException(
          new String("主原型的 upvalue 数量不匹配: ")
              + this.mainPrototype.upvalueCount
              + new String(" (期望 ")
              + var7
              + new String(" 个)"));
    }

    if (this.mainPrototype.upvalueCount >= 1
        && var6 >= 82
        && (this.mainPrototype.upvalues[0].name == null
            || this.mainPrototype.upvalues[0].name.isEmpty())) {
      this.mainPrototype.upvalues[0].name = new String("_ENV");
    }
  }
}
