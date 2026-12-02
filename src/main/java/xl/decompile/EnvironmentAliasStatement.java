package xl.decompile;

import xl.output.OutputWriter;

public class EnvironmentAliasStatement extends Statement {
  private final String a;

  public EnvironmentAliasStatement(String var1) {
    this.a = var1;
  }

  public String b() {
    return this.a;
  }

  @Override
  public void a(Decompiler decompiler, OutputWriter writer) {
    writer.writeText(new String("local "));
    writer.writeText(OutputWriter.a(this.a));
    writer.writeText(new String(" = _ENV."));
    writer.writeText(this.a);
  }
}
