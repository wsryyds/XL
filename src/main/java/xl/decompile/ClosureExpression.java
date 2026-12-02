package xl.decompile;

import xl.bytecode.LuaPrototype;
import xl.bytecode.UpvalueInfo;
import xl.output.OutputWriter;
import xl.output.PrototypeOutputLimitException;

public class ClosureExpression extends Expression {
  private final LuaPrototype s;
  private int t;
  private LocalDeclaration[] u;
  private static int v = 1;

  public static void d() {
    v = 1;
  }

  public static int e() {
    return v++;
  }

  public ClosureExpression(LuaPrototype prototype, LocalDeclaration[] localDeclarations, int var3) {
    super(13);
    this.s = prototype;
    this.t = var3;
    this.u = localDeclarations;
  }

  @Override
  public int b() {
    return -1;
  }

  @Override
  public boolean c_() {
    return true;
  }

  @Override
  public boolean a() {
    return true;
  }

  @Override
  public boolean a(int var1) {
    int var2 = 0;

    while (var2 < this.s.upvalues.length) {
      UpvalueInfo upvalue = this.s.upvalues[var2];
      if (upvalue.inStack) {
        if (upvalue.index == var1) {
          return true;
        }
      } else {
      }

      var2++;
    }

    return false;
  }

  @Override
  public int g() {
    return this.t;
  }

  @Override
  public void a(Decompiler decompiler, OutputWriter writer) {
    Decompiler var3 = new Decompiler(this.s, decompiler.declarations, this.t);
    writer.writeText(new String("function"));
    this.a(writer, var3, true);
  }

  @Override
  public void a(Decompiler decompiler, OutputWriter writer, AssignmentTarget target) {
    Decompiler var4 = new Decompiler(this.s, decompiler.declarations, this.t);
    writer.writeText(new String("function "));
    if (this.s.parameterCount >= 1) {
      if (var4.declarations[0].name.equals(new String("self"))) {
        if (target instanceof TableTarget) {
          target.b(decompiler, writer);
          this.a(writer, var4, false);

          return;
        }
      } else {
      }
    } else {
    }

    target.a(decompiler, writer);
    this.a(writer, var4, true);
  }

  private void a(OutputWriter writer, Decompiler decompiler, boolean var3) {
    writer.writeText(new String("("));
    int var4 = var3 ? 0 : 1;
    if (this.s.parameterCount > var4) {
      new LocalTarget(decompiler.declarations[var4]).a(decompiler, writer);

      for (int index = var4 + 1; index < this.s.parameterCount; index++) {
        writer.writeText(new String(", "));
        new LocalTarget(decompiler.declarations[index]).a(decompiler, writer);
      }
    }

    if ((this.s.varargFlags & 1) == 1) {
      if (this.s.parameterCount > var4) {
        writer.writeText(new String(", ..."));
      } else {
        writer.writeText(new String("..."));
      }
    }

    writer.writeText(new String(")"));
    writer.newline();
    writer.indent();
    int var13 = v++;
    OutputWriter.enterPrototype(var13);
    boolean var6 = false;

    try {
      decompiler.analyze();
      decompiler.emitSource(writer);
    } catch (PrototypeOutputLimitException error) {
      var6 = true;
    } finally {
      OutputWriter.leavePrototype();
    }

    if (var6) {
      if (writer.column() != 0) {
        writer.newline();
      }

      writer.writeLine(new String("-- [xl: 函数原型 ") + var13 + new String(" 输出超限，剩余部分已跳过]"));
    }

    writer.dedent();
    writer.writeText(new String("end"));
  }
}
