package xl.decompile;

import java.util.ArrayList;
import java.util.List;
import xl.bytecode.LuaPrototype;
import xl.output.OutputWriter;

public class DoEndBlock extends ControlFlowBlock {
  private final List e;

  public DoEndBlock(LuaPrototype prototype, int var2, int var3) {
    super(prototype, var2, var3);
    this.e = new ArrayList(var3 - var2 + 1);
  }

  @Override
  public void a(Statement statement) {
    this.e.add(statement);
  }

  @Override
  public boolean b() {
    return false;
  }

  @Override
  public boolean c() {
    return true;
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
    writer.writeLine(new String("do"));
    writer.indent();
    Statement.a(decompiler, writer, this.e);
    writer.dedent();
    writer.writeText(new String("end"));
  }

  @Override
  public List f() {
    return this.e;
  }
}
