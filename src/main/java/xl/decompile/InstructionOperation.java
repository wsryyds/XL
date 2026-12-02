package xl.decompile;

public abstract class InstructionOperation {
  public final int d;

  public InstructionOperation(int var1) {
    this.d = var1;
  }

  public abstract Statement a(RegisterState var1, ControlFlowBlock var2);
}
