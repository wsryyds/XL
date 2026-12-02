package xl.decompile;

class SetConditionAssignmentOperation extends InstructionOperation {
  // $VF: synthetic field
  final AssignmentTarget a;
  // $VF: synthetic field
  final Expression b;
  // $VF: synthetic field
  final SetConditionBlock c;

  SetConditionAssignmentOperation(
      SetConditionBlock var1, int var2, AssignmentTarget target, Expression expression) {
    super(var2);
    this.c = var1;
    this.a = target;
    this.b = expression;
  }

  @Override
  public Statement a(RegisterState registers, ControlFlowBlock block) {
    return new AssignmentStatement(this.a, this.b);
  }
}
