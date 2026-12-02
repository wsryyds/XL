package xl.decompile;

public class AndCondition extends BranchCondition {
  private final BranchCondition h;
  private final BranchCondition i;

  public AndCondition(BranchCondition condition, BranchCondition branchCondition) {
    super(branchCondition.a, branchCondition.b, branchCondition.c);
    this.h = condition;
    this.i = branchCondition;
  }

  @Override
  public BranchCondition a() {
    return new OrCondition(this.h.a(), this.i.a());
  }

  @Override
  public int b() {
    int var1 = this.h.b();
    int var2 = this.i.b();
    return var1 == var2 ? var1 : -1;
  }

  @Override
  public Expression a(RegisterState registers) {
    return new BinaryExpression(new String("and"), this.h.a(registers), this.i.a(registers), 2, 0);
  }

  @Override
  public void a(Expression expression) {
    this.h.a(expression);
    this.i.a(expression);
  }
}
