package xl.bytecode;

class IntNumber extends LuaNumber {
  public final int a;

  public IntNumber(int var1) {
    this.a = var1;
  }

  @Override
  public String toString() {
    return Integer.toString(this.a);
  }

  @Override
  public boolean equals(Object other) {
    if (other instanceof IntNumber) {
      return this.a == ((IntNumber) other).a;
    } else {
      return other instanceof LuaNumber ? this.a() == ((LuaNumber) other).a() : false;
    }
  }

  @Override
  public double a() {
    return this.a;
  }
}
