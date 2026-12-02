package xl.bytecode;

class Lua50 extends LuaVersion {
  Lua50() {
    super(80);
  }

  @Override
  public ChunkHeaderReader headerReader() {
    return ChunkHeaderReader.a;
  }

  @Override
  public int c() {
    return -1;
  }

  @Override
  public boolean d() {
    return true;
  }

  @Override
  public boolean e() {
    return true;
  }

  @Override
  public Opcode f() {
    return Opcode.TFORLOOP;
  }

  @Override
  public Opcode g() {
    return Opcode.FORLOOP;
  }

  @Override
  public boolean a(Opcode opcode) {
    return opcode == Opcode.JMP || opcode == Opcode.FORLOOP;
  }

  @Override
  public boolean h() {
    return false;
  }

  @Override
  public boolean a(String var1) {
    return false;
  }
}
