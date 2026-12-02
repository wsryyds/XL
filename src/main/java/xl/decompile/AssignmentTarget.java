package xl.decompile;

import xl.output.OutputWriter;

public abstract class AssignmentTarget {
  public abstract void a(Decompiler var1, OutputWriter var2);

  public abstract void b(Decompiler var1, OutputWriter var2);

  public boolean a(LocalDeclaration declaration) {
    return false;
  }

  public boolean c() {
    return false;
  }

  public int d() {
    throw new IllegalStateException();
  }

  public boolean a() {
    return true;
  }

  public boolean b() {
    return false;
  }
}
