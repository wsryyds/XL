package xl.decompile;

public class TestSetCondition extends BranchCondition {
  public final int h;
  public final boolean i;

  public TestSetCondition(int var1, int var2, boolean var3, int var4, int var5, int var6) {
    super(var4, var5, var6);
    this.h = var2;
    this.i = var3;
    this.g = var1;
  }

  @Override
  public BranchCondition a() {
    return new TestSetCondition(this.g, this.h, !this.i, this.a, this.c, this.b);
  }

  @Override
  public int b() {
    return this.g;
  }

  @Override
  public Expression a(RegisterState registers) {
    return registers.g(this.h, this.a);
  }

  @Override
  public void a(Expression expression) {}

  @Override
  public String toString() {
    return new String("TestSetNode[target=")
        + this.g
        + new String(";test=")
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
