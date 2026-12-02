package xl.decompile;

import java.util.List;
import xl.bytecode.LuaPrototype;

public abstract class ControlFlowBlock extends Statement implements Comparable {
  protected final LuaPrototype a;
  public int b;
  public int c;
  public boolean d = false;

  public ControlFlowBlock(LuaPrototype prototype, int var2, int var3) {
    this.a = prototype;
    this.b = var2;
    this.c = var3;
  }

  public abstract void a(Statement var1);

  public boolean a(ControlFlowBlock block) {
    return this.b <= block.b && this.c >= block.c;
  }

  public boolean a(int var1) {
    return this.b <= var1 && var1 < this.c;
  }

  public int a() {
    return this.c - 1;
  }

  public abstract boolean d();

  public abstract int e();

  public abstract boolean b();

  public abstract boolean c();

  public int b(ControlFlowBlock block) {
    if (this.b < block.b) {
      return -1;
    }

    if (this.b == block.b) {
      if (this.c < block.c) {
        return 1;
      }

      if (this.c == block.c) {
        if (this.c()) {
          if (!block.c()) {
            return -1;
          }
        } else {
        }

        if (!this.c()) {
          if (block.c()) {
            return 1;
          }
        } else {
        }

        return 0;
      } else {
        return -1;
      }
    } else {
      return 1;
    }
  }

  public InstructionOperation a(Decompiler decompiler) {
    ControlFlowBlock block = this;
    return new DeferredStatementOperation(this, this.c - 1, block);
  }

  public List f() {
    return null;
  }

  // $VF: synthetic method
  @Override
  public int compareTo(Object var1) {
    return this.b((ControlFlowBlock) var1);
  }
}
