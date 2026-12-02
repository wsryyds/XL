package xl.decompile;

class ConditionRegisterOperation extends InstructionOperation {
  // $VF: synthetic field
  final int a;
  // $VF: synthetic field
  final BranchCondition b;
  // $VF: synthetic field
  final IfThenBlock c;

  ConditionRegisterOperation(IfThenBlock ifBlock, int var2, int var3, BranchCondition condition) {
    super(var2);
    this.c = ifBlock;
    this.a = var3;
    this.b = condition;
  }

  @Override
  public Statement a(RegisterState registers, ControlFlowBlock block) {
    registers.a(this.a, IfThenBlock.a(this.c).c - 1, this.b.a(registers));
    return null;
  }
}
