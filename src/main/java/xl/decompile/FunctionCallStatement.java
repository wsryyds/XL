package xl.decompile;

import java.util.Set;
import xl.output.OutputWriter;

public class FunctionCallStatement extends Statement {
  private FunctionCallExpression a;

  public FunctionCallStatement(FunctionCallExpression functionCall) {
    this.a = functionCall;
  }

  @Override
  public void a(Decompiler decompiler, OutputWriter writer) {
    this.a.a(decompiler, writer);
  }

  @Override
  public boolean a_() {
    return this.a.c();
  }

  @Override
  public void a(Set var1) {
    this.a.a(var1);
  }

  public void a(Decompiler decompiler, Set var2) {
    this.a.a(decompiler, var2);
  }
}
