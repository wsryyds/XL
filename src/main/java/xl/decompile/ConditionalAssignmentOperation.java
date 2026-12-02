package xl.decompile;

class ConditionalAssignmentOperation extends InstructionOperation {
  // $VF: synthetic field
  final AssignmentStatement a;
  // $VF: synthetic field
  final Expression b;
  // $VF: synthetic field
  final IfThenBlock c;

  ConditionalAssignmentOperation(
      IfThenBlock ifBlock, int var2, AssignmentStatement assignment, Expression expression) {
    super(var2);
    this.c = ifBlock;
    this.a = assignment;
    this.b = expression;
  }

  @Override
  public Statement a(RegisterState registers, ControlFlowBlock block) {
    return new AssignmentStatement(this.a.b(), this.b);
  }
}
