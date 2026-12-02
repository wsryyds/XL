package xl.decompile;

import xl.bytecode.LuaPrototype;
import xl.output.OutputWriter;

public class BooleanIndicatorBlock extends ControlFlowBlock {
  public BooleanIndicatorBlock(LuaPrototype prototype, int var2) {
    super(prototype, var2, var2);
  }

  @Override
  public void a(Statement statement) {}

  @Override
  public boolean c() {
    return false;
  }

  @Override
  public boolean d() {
    return false;
  }

  @Override
  public boolean b() {
    return false;
  }

  @Override
  public int e() {
    throw new IllegalStateException();
  }

  @Override
  public void a(Decompiler decompiler, OutputWriter writer) {
    writer.writeText(new String("-- unhandled boolean indicator"));
  }
}
