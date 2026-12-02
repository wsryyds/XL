package xl.decompile;

public class UpvalueAssignmentOperation extends InstructionOperation {
  private UpvalueTarget a;
  private Expression b;

  public UpvalueAssignmentOperation(int var1, String var2, Expression expression) {
    super(var1);
    this.a = new UpvalueTarget(var2);
    this.b = expression;
  }

  @Override
  public Statement a(RegisterState registers, ControlFlowBlock block) {
    return new AssignmentStatement(this.a, this.b);
  }
}
