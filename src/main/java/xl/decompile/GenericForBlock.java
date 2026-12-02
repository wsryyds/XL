package xl.decompile;

import java.util.ArrayList;
import java.util.List;
import xl.bytecode.LuaPrototype;
import xl.bytecode.LuaVersion;
import xl.output.OutputWriter;

public class GenericForBlock extends ControlFlowBlock {
  private final int e;
  private final int f;
  private final RegisterState h;
  private final List i;

  public GenericForBlock(
      LuaPrototype prototype, int var2, int var3, int var4, int var5, RegisterState registers) {
    super(prototype, var2, var3);
    this.e = var4;
    this.f = var5;
    this.h = registers;
    this.i = new ArrayList(var3 - var2 + 1);
  }

  @Override
  public int a() {
    return this.c - 3;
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
    return false;
  }

  @Override
  public int e() {
    throw new IllegalStateException();
  }

  @Override
  public void a(Decompiler decompiler, OutputWriter writer) {
    writer.writeText(new String("for "));
    if (this.a.chunk.version == LuaVersion.LUA_50) {
      this.h.k(this.e + 2, this.b - 1).a(decompiler, writer);
      int var3 = this.e + 3;

      while (var3 <= this.e + 2 + this.f) {
        writer.writeText(new String(", "));
        this.h.k(var3, this.b - 1).a(decompiler, writer);
        var3++;
      }
    } else {
      this.h.k(this.e + 3, this.b - 1).a(decompiler, writer);
      int var5 = this.e + 4;

      while (var5 <= this.e + 2 + this.f) {
        writer.writeText(new String(", "));
        this.h.k(var5, this.b - 1).a(decompiler, writer);
        var5++;
      }
    }

    writer.writeText(new String(" in "));
    Expression expression = this.h.i(this.e, this.b - 1);
    expression.a(decompiler, writer);
    if (!expression.r()) {
      writer.writeText(new String(", "));
      expression = this.h.i(this.e + 1, this.b - 1);
      expression.a(decompiler, writer);
      if (!expression.r()) {
        writer.writeText(new String(", "));
        expression = this.h.i(this.e + 2, this.b - 1);
        expression.a(decompiler, writer);
      } else {
      }
    } else {
    }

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
