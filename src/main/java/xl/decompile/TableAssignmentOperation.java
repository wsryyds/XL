package xl.decompile;

public class TableAssignmentOperation extends InstructionOperation {
  private Expression a;
  private Expression b;
  private Expression c;
  private boolean e;
  private int f;

  public TableAssignmentOperation(
      int var1,
      Expression expression,
      Expression expression2,
      Expression expression3,
      boolean var5,
      int var6) {
    super(var1);
    this.a = expression;
    this.b = expression2;
    this.c = expression3;
    this.e = var5;
    this.f = var6;
  }

  @Override
  public Statement a(RegisterState registers, ControlFlowBlock block) {
    if (this.a.p() && (this.c.r() || this.a.q())) {
      this.a.a(new TableEntry(this.b, this.c, !this.e, this.f));
      return null;
    } else {
      return new AssignmentStatement(new TableTarget(this.a, this.b), this.c);
    }
  }
}
