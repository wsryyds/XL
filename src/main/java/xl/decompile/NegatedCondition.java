package xl.decompile;

public class NegatedCondition extends BranchCondition {
  private final BranchCondition h;

  public NegatedCondition(BranchCondition condition) {
    super(condition.a, condition.b, condition.c);
    this.h = condition;
  }

  @Override
  public BranchCondition a() {
    return this.h;
  }

  @Override
  public int b() {
    return this.h.b();
  }

  @Override
  public Expression a(RegisterState registers) {
    return new UnaryExpression(new String("not "), this.h.a(registers), 11);
  }

  @Override
  public void a(Expression expression) {}
}
