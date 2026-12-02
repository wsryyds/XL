package xl.decompile;

public class LessEqualCondition extends BranchCondition {
  private final int h;
  private final int i;
  private final boolean j;

  public LessEqualCondition(int var1, int var2, boolean var3, int var4, int var5, int var6) {
    super(var4, var5, var6);
    this.h = var1;
    this.i = var2;
    this.j = var3;
  }

  @Override
  public BranchCondition a() {
    return new LessEqualCondition(this.h, this.i, !this.j, this.a, this.c, this.b);
  }

  @Override
  public int b() {
    return -1;
  }

  @Override
  public Expression a(RegisterState registers) {
    boolean var2 = false;
    Expression expression = registers.h(this.h, this.a);
    Expression expression2 = registers.h(this.i, this.a);
    if (!expression.d_() && !expression2.d_()) {
      var2 = registers.j(this.h, this.a) > registers.j(this.i, this.a);
    } else {
      var2 = expression2.b() < expression.b();
    }

    String var5 = !var2 ? new String("<=") : new String(">=");
    Expression expression3 =
        new BinaryExpression(
            var5, !var2 ? expression : expression2, !var2 ? expression2 : expression, 3, 1);
    if (this.j) {
      expression3 = new UnaryExpression(new String("not "), expression3, 11);
    }

    return expression3;
  }

  @Override
  public void a(Expression expression) {}
}
