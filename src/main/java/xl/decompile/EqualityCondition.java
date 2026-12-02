package xl.decompile;

public class EqualityCondition extends BranchCondition {
  private final int h;
  private final int i;
  private final boolean j;

  public EqualityCondition(int var1, int var2, boolean var3, int var4, int var5, int var6) {
    super(var4, var5, var6);
    this.h = var1;
    this.i = var2;
    this.j = var3;
  }

  @Override
  public BranchCondition a() {
    return new EqualityCondition(this.h, this.i, !this.j, this.a, this.c, this.b);
  }

  @Override
  public int b() {
    return -1;
  }

  @Override
  public Expression a(RegisterState registers) {
    boolean var2 = false;
    String var3 = this.j ? new String("~=") : new String("==");
    return new BinaryExpression(
        var3,
        registers.h(!var2 ? this.h : this.i, this.a),
        registers.h(!var2 ? this.i : this.h, this.a),
        3,
        1);
  }

  @Override
  public void a(Expression expression) {}
}
