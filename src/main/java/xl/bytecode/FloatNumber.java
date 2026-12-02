package xl.bytecode;

class FloatNumber extends LuaNumber {
  public final float a;
  public final NumberMode b;

  public FloatNumber(float var1, NumberMode var2) {
    this.a = var1;
    this.b = var2;
  }

  @Override
  public String toString() {
    return this.b == NumberMode.MODE_NUMBER && this.a == Math.round(this.a)
        ? Integer.toString((int) this.a)
        : Float.toString(this.a);
  }

  @Override
  public boolean equals(Object other) {
    if (other instanceof FloatNumber) {
      return this.a == ((FloatNumber) other).a;
    } else {
      return other instanceof LuaNumber ? this.a() == ((LuaNumber) other).a() : false;
    }
  }

  @Override
  public double a() {
    return this.a;
  }
}
