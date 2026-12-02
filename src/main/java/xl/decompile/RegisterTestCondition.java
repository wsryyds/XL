package xl.decompile;

public class RegisterTestCondition extends BranchCondition {
  public final int h;
  public final boolean i;

  public RegisterTestCondition(int var1, boolean var2, int var3, int var4, int var5) {
    super(var3, var4, var5);
    this.h = var1;
    this.i = var2;
    this.f = true;
  }

  @Override
  public BranchCondition a() {
    return new RegisterTestCondition(this.h, !this.i, this.a, this.c, this.b);
  }

  @Override
  public int b() {
    return this.h;
  }

  @Override
  public Expression a(RegisterState registers) {
    return this.i ? new NegatedCondition(this.a()).a(registers) : registers.g(this.h, this.a);
  }

  @Override
  public void a(Expression expression) {}

  @Override
  public String toString() {
    return new String("TestNode[test=")
        + this.h
        + new String(";invert=")
        + this.i
        + new String(";line=")
        + this.a
        + new String(";begin=")
        + this.b
        + new String(";end=")
        + this.c
        + new String("]");
  }
}
