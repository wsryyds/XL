package xl.decompile;

import xl.bytecode.LuaPrototype;
import xl.output.OutputWriter;

public class BreakBlock extends ControlFlowBlock {
  public final int e;

  public BreakBlock(LuaPrototype prototype, int var2, int var3) {
    super(prototype, var2, var2);
    this.e = var3;
  }

  @Override
  public void a(Statement statement) {
    throw new IllegalStateException();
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
  public boolean d() {
    return false;
  }

  @Override
  public int e() {
    throw new IllegalStateException();
  }

  @Override
  public void a(Decompiler decompiler, OutputWriter writer) {
    writer.writeText(new String("do break end"));
  }

  @Override
  public void b(Decompiler decompiler, OutputWriter writer) {
    writer.writeText(new String("break"));
  }
}
