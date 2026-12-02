package xl.decompile;

import java.util.Set;
import xl.output.OutputWriter;

public class LocalVariableExpression extends Expression {
  private final LocalDeclaration s;

  public LocalVariableExpression(LocalDeclaration declaration) {
    super(13);
    this.s = declaration;
  }

  public LocalDeclaration v() {
    return this.s;
  }

  @Override
  public int b() {
    return -1;
  }

  @Override
  public boolean o() {
    return true;
  }

  @Override
  public void a(Decompiler decompiler, OutputWriter writer) {
    writer.writeText(OutputWriter.a(this.s.name));
  }

  @Override
  public boolean n() {
    return true;
  }

  @Override
  public void a(Set var1) {
    var1.add(this.s);
  }
}
