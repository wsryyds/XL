package xl.bytecode;

class LongNumber extends LuaNumber {
  public final long a;

  public LongNumber(long var1) {
    this.a = var1;
  }

  @Override
  public String toString() {
    return Long.toString(this.a);
  }

  @Override
  public boolean equals(Object other) {
    if (other instanceof LongNumber) {
      return this.a == ((LongNumber) other).a;
    } else {
      return other instanceof LuaNumber ? this.a() == ((LuaNumber) other).a() : false;
    }
  }

  @Override
  public double a() {
    return this.a;
  }
}
