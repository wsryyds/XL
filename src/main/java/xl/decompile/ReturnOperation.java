package xl.decompile;

public class ReturnOperation extends InstructionOperation {
  private Expression[] a;

  public ReturnOperation(int var1, Expression expression) {
    super(var1);
    this.a = new Expression[1];
    this.a[0] = expression;
  }

  public ReturnOperation(int var1, Expression[] expressions) {
    super(var1);
    this.a = expressions;
  }

  @Override
  public Statement a(RegisterState registers, ControlFlowBlock block) {
    return new ReturnStatement(this.a);
  }
}
