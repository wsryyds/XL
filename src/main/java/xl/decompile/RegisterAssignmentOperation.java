package xl.decompile;

public class RegisterAssignmentOperation extends InstructionOperation {
  public final int a;
  public final Expression b;

  public RegisterAssignmentOperation(int var1, int var2, Expression expression) {
    super(var1);
    this.a = var2;
    this.b = expression;
  }

  @Override
  public Statement a(RegisterState registers, ControlFlowBlock block) {
    registers.a(this.a, this.d, this.b);
    if (registers.a(this.a, this.d)) {
      return new AssignmentStatement(registers.k(this.a, this.d), this.b);
    } else {
      return null;
    }
  }
}
