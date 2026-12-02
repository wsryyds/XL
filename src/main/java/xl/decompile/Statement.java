package xl.decompile;

import java.util.List;
import java.util.Set;
import xl.output.OutputWriter;

public abstract class Statement {
  public String g;

  public static void a(Decompiler decompiler, OutputWriter writer, List var2) {
    int size = var2.size();

    for (int index = 0; index < size; index++) {
      boolean var5 = index + 1 == size;
      Statement statement = (Statement) var2.get(index);
      if (statement.a_() && (index > 0 || decompiler.luaVersion().h())) {
        writer.writeText(new String(";"));
      }

      if (var5) {
        statement.b(decompiler, writer);
      } else {
        statement.a(decompiler, writer);
      }

      if (!(statement instanceof IfThenElseBlock)) {
        writer.newline();
      }
    }
  }

  public abstract void a(Decompiler var1, OutputWriter var2);

  public void b(Decompiler decompiler, OutputWriter writer) {
    this.a(decompiler, writer);
  }

  public void a(String var1) {
    this.g = var1;
  }

  public boolean a_() {
    return false;
  }

  public void a(Set var1) {}
}
