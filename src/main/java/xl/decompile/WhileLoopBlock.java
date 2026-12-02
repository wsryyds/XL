package xl.decompile;

import java.util.ArrayList;
import java.util.List;
import xl.bytecode.LuaPrototype;
import xl.output.OutputWriter;

public class WhileLoopBlock extends ControlFlowBlock {
  private final BranchCondition e;
  private final int f;
  private final RegisterState h;
  private final List i;

  public WhileLoopBlock(
      LuaPrototype prototype, BranchCondition condition, int var3, RegisterState registers) {
    super(prototype, condition.b, condition.c);
    this.e = condition;
    this.f = var3;
    this.h = registers;
    this.i = new ArrayList(condition.c - condition.b + 1);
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
  public void a(Statement statement) {
    this.i.add(statement);
  }

  @Override
  public boolean d() {
    return true;
  }

  @Override
  public int e() {
    return this.f;
  }

  @Override
  public void a(Decompiler decompiler, OutputWriter writer) {
    writer.writeText(new String("while "));
    this.e.a(this.h).a(decompiler, writer);
    writer.writeText(new String(" do"));
    writer.newline();
    writer.indent();
    Statement.a(decompiler, writer, this.i);
    writer.dedent();
    writer.writeText(new String("end"));
  }

  @Override
  public List f() {
    return this.i;
  }
}
