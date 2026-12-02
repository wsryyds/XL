package xl.decompile;

import java.util.ArrayList;
import java.util.List;
import xl.bytecode.LuaPrototype;
import xl.output.OutputWriter;

public class RepeatUntilBlock extends ControlFlowBlock {
  private final BranchCondition e;
  private final RegisterState f;
  private final List h;

  public RepeatUntilBlock(
      LuaPrototype prototype, BranchCondition condition, RegisterState registers) {
    super(prototype, condition.c, condition.b);
    this.e = condition;
    this.f = registers;
    this.h = new ArrayList(condition.b - condition.c + 1);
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
  public void a(Statement statement) {
    this.h.add(statement);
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
    writer.writeText(new String("repeat"));
    writer.newline();
    writer.indent();
    Statement.a(decompiler, writer, this.h);
    writer.dedent();
    writer.writeText(new String("until "));
    this.e.a(this.f).a(decompiler, writer);
  }

  @Override
  public List f() {
    return this.h;
  }
}
