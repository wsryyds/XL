package xl.decompile;

import java.util.ArrayList;
import java.util.List;
import xl.bytecode.LuaPrototype;
import xl.output.OutputWriter;

public class ElseBlock extends ControlFlowBlock {
  private final List f;
  public IfThenElseBlock e;

  public ElseBlock(LuaPrototype prototype, int var2, int var3) {
    super(prototype, var2, var3);
    this.f = new ArrayList(var3 - var2 + 1);
  }

  @Override
  public int b(ControlFlowBlock block) {
    return block == this.e ? 1 : super.b(block);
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
    this.f.add(statement);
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
    if (this.f.size() == 1) {
      if (this.f.get(0) instanceof IfThenBlock) {
        writer.writeText(new String("else"));
        ((Statement) this.f.get(0)).a(decompiler, writer);

        return;
      }
    } else {
    }

    if (this.f.size() == 2) {
      if (this.f.get(0) instanceof IfThenElseBlock) {
        if (this.f.get(1) instanceof ElseBlock) {
          writer.writeText(new String("else"));
          ((Statement) this.f.get(0)).a(decompiler, writer);
          ((Statement) this.f.get(1)).a(decompiler, writer);

          return;
        }
      } else {
      }
    } else {
    }

    writer.writeText(new String("else"));
    writer.newline();
    writer.indent();
    Statement.a(decompiler, writer, this.f);
    writer.dedent();
    writer.writeText(new String("end"));
  }

  @Override
  public List f() {
    return this.f;
  }

  // $VF: synthetic method
  @Override
  public int compareTo(Object var1) {
    return this.b((ControlFlowBlock) var1);
  }
}
