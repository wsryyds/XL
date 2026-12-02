package xl.decompile;

import java.util.ArrayList;
import java.util.List;
import xl.bytecode.LuaPrototype;
import xl.bytecode.LuaVersion;
import xl.output.OutputWriter;

public class NumericForBlock extends ControlFlowBlock {
  private final int e;
  private final RegisterState f;
  private final List h;

  public NumericForBlock(
      LuaPrototype prototype, int var2, int var3, int var4, RegisterState registers) {
    super(prototype, var2, var3);
    this.e = var4;
    this.f = registers;
    this.h = new ArrayList(var3 - var2 + 1);
  }

  @Override
  public int a() {
    return this.c - 2;
  }

  @Override
  public void a(Statement statement) {
    this.h.add(statement);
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
    return false;
  }

  @Override
  public int e() {
    throw new IllegalStateException();
  }

  @Override
  public void a(Decompiler decompiler, OutputWriter writer) {
    label60:
    {
      writer.writeText(new String("for "));
      if (this.a.chunk.version == LuaVersion.LUA_50) {
        this.f.k(this.e, this.b - 1).a(decompiler, writer);
      } else {
        this.f.k(this.e + 3, this.b - 1).a(decompiler, writer);
      }

      writer.writeText(new String(" = "));
      if (this.a.chunk.version == LuaVersion.LUA_50) {
        this.f.i(this.e, this.b - 2).a(decompiler, writer);
      } else {
        this.f.i(this.e, this.b - 1).a(decompiler, writer);
      }

      writer.writeText(new String(", "));
      this.f.i(this.e + 1, this.b - 1).a(decompiler, writer);
      Expression expression = this.f.i(this.e + 2, this.b - 1);
      if (expression.i()) {
        if (expression.j() == 1) {
          break label60;
        }
      } else {
      }

      writer.writeText(new String(", "));
      expression.a(decompiler, writer);
    }

    writer.writeText(new String(" do"));
    writer.newline();
    writer.indent();
    Statement.a(decompiler, writer, this.h);
    writer.dedent();
    writer.writeText(new String("end"));
  }

  @Override
  public List f() {
    return this.h;
  }
}
