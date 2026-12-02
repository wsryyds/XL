package xl.decompile;

import java.util.ArrayList;
import java.util.List;
import xl.bytecode.LuaPrototype;
import xl.output.OutputWriter;

public class InfiniteLoopBlock extends ControlFlowBlock {
  private final List e = new ArrayList();

  public InfiniteLoopBlock(LuaPrototype prototype, int var2, int var3) {
    super(prototype, var2, var3);
  }

  @Override
  public int a() {
    return this.c - 2;
  }

  @Override
  public boolean b() {
    return true;
  }

  @Override
  public boolean c() {
    return true;
  }

  @Override
  public boolean d() {
    return true;
  }

  @Override
  public int e() {
    return this.b;
  }

  @Override
  public void a(Decompiler decompiler, OutputWriter writer) {
    writer.writeLine(new String("while true do"));
    writer.indent();
    Statement.a(decompiler, writer, this.e);
    writer.dedent();
    writer.writeText(new String("end"));
  }

  @Override
  public void a(Statement statement) {
    this.e.add(statement);
  }

  @Override
  public List f() {
    return this.e;
  }
}
