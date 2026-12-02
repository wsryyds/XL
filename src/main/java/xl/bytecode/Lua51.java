package xl.bytecode;

class Lua51 extends LuaVersion {
  Lua51() {
    super(81);
  }

  @Override
  public ChunkHeaderReader headerReader() {
    return ChunkHeaderReader.b;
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
    return null;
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
