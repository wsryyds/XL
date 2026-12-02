package xl.bytecode;

public abstract class LuaVersion {
  public static final LuaVersion LUA_50 = new Lua50();
  public static final LuaVersion LUA_51 = new Lua51();
  public static final LuaVersion LUA_52 = new Lua52();
  public static final LuaVersion LUA_53 = new Lua53();
  protected final int versionByte;

  protected LuaVersion(int var1) {
    this.versionByte = var1;
  }

  public abstract ChunkHeaderReader headerReader();

  public OpcodeTable opcodeTable() {
    return new OpcodeTable(this.versionByte);
  }

  public abstract int c();

  public abstract boolean d();

  public abstract boolean e();

  public abstract Opcode f();

  public abstract Opcode g();

  public abstract boolean a(Opcode var1);

  public abstract boolean h();

  public abstract boolean a(String var1);
}
