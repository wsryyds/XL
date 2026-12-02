package xl.decompile;

public abstract class BranchCondition {
  public final int a;
  public int b;
  public int c;
  public boolean d = false;
  public boolean e = false;
  public boolean f = false;
  public int g = -1;

  public BranchCondition(int var1, int var2, int var3) {
    this.a = var1;
    this.b = var2;
    this.c = var3;
  }

  public abstract BranchCondition a();

  public abstract int b();

  public abstract Expression a(RegisterState var1);

  public abstract void a(Expression var1);
}
