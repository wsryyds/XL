package xl.bytecode;

class Lua52 extends LuaVersion {
  Lua52() {
    super(82);
  }

  @Override
  public ChunkHeaderReader headerReader() {
    return ChunkHeaderReader.c;
  }

  @Override
  public int c() {
    return 0;
  }

  @Override
  public boolean d() {
    return false;
  }

  @Override
  public boolean e() {
    return false;
  }

  @Override
  public Opcode f() {
    return Opcode.TFORCALL;
  }

  @Override
  public Opcode g() {
    return null;
  }

  @Override
  public boolean a(Opcode opcode) {
    return opcode == Opcode.JMP || opcode == Opcode.FORLOOP || opcode == Opcode.TFORLOOP;
  }

  @Override
  public boolean h() {
    return true;
  }

  @Override
  public boolean a(String var1) {
    return var1.equals(new String("_ENV"));
  }
}
