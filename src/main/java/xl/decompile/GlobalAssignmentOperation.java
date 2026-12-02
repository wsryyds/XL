package xl.decompile;

public class GlobalAssignmentOperation extends InstructionOperation {
  private String a;
  private Expression b;

  public GlobalAssignmentOperation(int var1, String var2, Expression expression) {
    super(var1);
    this.a = var2;
    this.b = expression;
  }

  @Override
  public Statement a(RegisterState registers, ControlFlowBlock block) {
    return new AssignmentStatement(new GlobalTarget(this.a), this.b);
  }
}
