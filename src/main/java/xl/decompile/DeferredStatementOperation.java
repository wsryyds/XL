package xl.decompile;

class DeferredStatementOperation extends InstructionOperation {
  // $VF: synthetic field
  final Statement a;
  // $VF: synthetic field
  final ControlFlowBlock b;

  DeferredStatementOperation(ControlFlowBlock block, int var2, Statement statement) {
    super(var2);
    this.b = block;
    this.a = statement;
  }

  @Override
  public Statement a(RegisterState registers, ControlFlowBlock block) {
    return this.a;
  }
}
