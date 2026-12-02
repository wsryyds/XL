package xl.decompile;

import xl.output.OutputWriter;

public class LocalTarget extends AssignmentTarget {
  public final LocalDeclaration a;

  public LocalTarget(LocalDeclaration declaration) {
    this.a = declaration;
  }

  @Override
  public void a(Decompiler decompiler, OutputWriter writer) {
    writer.writeText(OutputWriter.a(this.a.name));
  }

  @Override
  public void b(Decompiler decompiler, OutputWriter writer) {
    throw new IllegalStateException();
  }

  @Override
  public boolean a(LocalDeclaration declaration) {
    return this.a == declaration;
  }

  @Override
  public boolean c() {
    return true;
  }

  @Override
  public int d() {
    return this.a.register;
  }

  @Override
  public boolean equals(Object other) {
    if (other instanceof LocalTarget) {
      LocalTarget otherTarget = (LocalTarget) other;
      return this.a == otherTarget.a;
    } else {
      return false;
    }
  }
}
