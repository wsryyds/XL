package xl.bytecode;

public abstract class LuaValue extends ChunkObject {
  public String b() {
    throw new IllegalStateException();
  }

  @Override
  public abstract boolean equals(Object var1);
}
