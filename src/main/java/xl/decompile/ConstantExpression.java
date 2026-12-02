package xl.decompile;

import xl.output.OutputWriter;

public class ConstantExpression extends Expression {
  private final LuaConstant s;
  private final int t;

  public ConstantExpression(LuaConstant var1, int var2) {
    super(13);
    this.s = var1;
    this.t = var2;
  }

  @Override
  public int b() {
    return this.t;
  }

  @Override
  public void a(Decompiler decompiler, OutputWriter writer) {
    if (decompiler.a(this.t)) {
      writer.writeText(Decompiler.b(this.t));
    } else {
      this.s.a(decompiler, writer, false);
    }
  }

  @Override
  public void b(Decompiler decompiler, OutputWriter writer) {
    if (decompiler.a(this.t)) {
      writer.writeText(Decompiler.b(this.t));
    } else {
      this.s.a(decompiler, writer, true);
    }
  }

  @Override
  public boolean d_() {
    return true;
  }

  @Override
  public boolean a() {
    return true;
  }

  @Override
  public boolean b_() {
    return this.s.a();
  }

  @Override
  public boolean h() {
    return this.s.b();
  }

  @Override
  public boolean i() {
    return this.s.d();
  }

  @Override
  public int j() {
    return this.s.e();
  }

  @Override
  public boolean k() {
    return this.s.f();
  }

  @Override
  public boolean l() {
    return this.s.g();
  }

  @Override
  public String m() {
    return this.s.h();
  }

  @Override
  public boolean n() {
    return !this.s.f() || this.s.h().length() <= 10;
  }
}
