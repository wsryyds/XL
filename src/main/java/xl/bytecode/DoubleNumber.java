package xl.bytecode;

class DoubleNumber extends LuaNumber {
  public final double a;
  public final NumberMode b;

  public DoubleNumber(double var1, NumberMode var3) {
    this.a = var1;
    this.b = var3;
  }

  @Override
  public String toString() {
    return this.b == NumberMode.MODE_NUMBER && this.a == Math.round(this.a)
        ? Long.toString((long) this.a)
        : Double.toString(this.a);
  }

  @Override
  public boolean equals(Object other) {
    if (other instanceof DoubleNumber) {
      return this.a == ((DoubleNumber) other).a;
    } else {
      return other instanceof LuaNumber ? this.a() == ((LuaNumber) other).a() : false;
    }
  }

  @Override
  public double a() {
    return this.a;
  }
}
