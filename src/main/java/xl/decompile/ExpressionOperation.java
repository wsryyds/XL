package xl.decompile;

public class ExpressionOperation extends InstructionOperation {
  private FunctionCallExpression a;

  public ExpressionOperation(int var1, FunctionCallExpression functionCall) {
    super(var1);
    this.a = functionCall;
  }

  @Override
  public Statement a(RegisterState registers, ControlFlowBlock block) {
    return new FunctionCallStatement(this.a);
  }
}
