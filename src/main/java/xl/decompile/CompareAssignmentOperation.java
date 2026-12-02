package xl.decompile;

class CompareAssignmentOperation extends InstructionOperation {
  // $VF: synthetic field
  final CompareAssignmentBlock a;

  CompareAssignmentOperation(CompareAssignmentBlock var1, int var2) {
    super(var2);
    this.a = var1;
  }

  @Override
  public Statement a(RegisterState registers, ControlFlowBlock block) {
    return new RegisterAssignmentOperation(this.a.c - 1, this.a.e, this.a.f.a(registers))
        .a(registers, block);
  }
}
