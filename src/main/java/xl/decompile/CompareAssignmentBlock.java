package xl.decompile;

import xl.bytecode.LuaPrototype;
import xl.output.OutputWriter;

public class CompareAssignmentBlock extends ControlFlowBlock {
  public int e;
  public BranchCondition f;

  public CompareAssignmentBlock(
      LuaPrototype prototype, int var2, int var3, int var4, BranchCondition condition) {
    super(prototype, var2, var3);
    this.e = var4;
    this.f = condition;
  }

  @Override
  public boolean c() {
    return false;
  }

  @Override
  public boolean b() {
    return false;
  }

  @Override
  public void a(Statement statement) {}

  @Override
  public boolean d() {
    return false;
  }

  @Override
  public int e() {
    throw new IllegalStateException();
  }

  @Override
  public void a(Decompiler decompiler, OutputWriter writer) {
    writer.writeText(new String("-- unhandled compare assign"));
  }

  @Override
  public InstructionOperation a(Decompiler decompiler) {
    return new CompareAssignmentOperation(this, this.c - 1);
  }
}
