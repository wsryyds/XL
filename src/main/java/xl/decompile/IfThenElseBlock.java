package xl.decompile;

import java.util.ArrayList;
import java.util.List;
import xl.bytecode.LuaPrototype;
import xl.output.OutputWriter;

public class IfThenElseBlock extends ControlFlowBlock {
  private final BranchCondition f;
  private final int h;
  private final RegisterState i;
  private final List j;
  private final boolean k;
  public ElseBlock e;

  public IfThenElseBlock(
      LuaPrototype prototype,
      BranchCondition condition,
      int var3,
      boolean var4,
      RegisterState registers) {
    super(prototype, condition.b, condition.c);
    this.f = condition;
    this.h = var3;
    this.k = var4;
    this.i = registers;
    this.j = new ArrayList(condition.c - condition.b + 1);
  }

  @Override
  public int b(ControlFlowBlock block) {
    return block == this.e ? -1 : super.b(block);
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
  public void a(Statement statement) {
    this.j.add(statement);
  }

  @Override
  public int a() {
    return this.c - 2;
  }

  @Override
  public boolean d() {
    return true;
  }

  @Override
  public int e() {
    return this.h;
  }

  @Override
  public void a(Decompiler decompiler, OutputWriter writer) {
    writer.writeText(new String("if "));
    this.f.a(this.i).a(decompiler, writer);
    writer.writeText(new String(" then"));
    writer.newline();
    writer.indent();
    if (this.j.size() == 1) {
      if (this.j.get(0) instanceof BreakBlock) {
        BreakBlock var3 = (BreakBlock) this.j.get(0);
        if (var3.e == this.h) {
          writer.dedent();
          return;
        }
      } else {
      }
    } else {
    }

    Statement.a(decompiler, writer, this.j);
    writer.dedent();
    if (this.k) {
      writer.writeLine(new String("else"));
      writer.writeLine(new String("end"));
    } else {
    }
  }

  @Override
  public List f() {
    return this.j;
  }

  // $VF: synthetic method
  @Override
  public int compareTo(Object var1) {
    return this.b((ControlFlowBlock) var1);
  }
}
