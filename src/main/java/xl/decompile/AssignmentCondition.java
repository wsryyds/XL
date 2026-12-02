package xl.decompile;

public class AssignmentCondition extends BranchCondition {
  private Expression h;

  public AssignmentCondition(int var1, int var2, int var3) {
    super(var1, var2, var3);
  }

  @Override
  public BranchCondition a() {
    throw new IllegalStateException();
  }

  @Override
  public int b() {
    throw new IllegalStateException();
  }

  @Override
  public Expression a(RegisterState registers) {
    return this.h;
  }

  @Override
  public void a(Expression expression) {
    this.h = expression;
  }
}
