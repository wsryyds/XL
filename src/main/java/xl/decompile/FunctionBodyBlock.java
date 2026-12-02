package xl.decompile;

import java.util.ArrayList;
import java.util.List;
import xl.bytecode.LuaPrototype;
import xl.output.OutputWriter;

public class FunctionBodyBlock extends ControlFlowBlock {
  private final List e;

  public FunctionBodyBlock(LuaPrototype prototype, int var2) {
    super(prototype, 0, var2 + 1);
    this.e = new ArrayList(var2);
  }

  @Override
  public void a(Statement statement) {
    this.e.add(statement);
  }

  @Override
  public boolean b() {
    return false;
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
  public int a() {
    return this.c - 1 + this.a.chunk.version.c();
  }

  @Override
  public void a(Decompiler decompiler, OutputWriter writer) {
    int var3 = this.e.size() - 1;
    if (var3 >= 0) {
      if (this.e.get(var3) instanceof ReturnStatement) {
        this.e.remove(var3);
        Statement.a(decompiler, writer, this.e);
        return;
      }
    } else {
    }

    throw new IllegalStateException(((Statement) this.e.get(var3)).toString());
  }

  @Override
  public List f() {
    return this.e;
  }
}
