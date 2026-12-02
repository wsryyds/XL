package xl.decompile;

import xl.bytecode.LuaPrototype;
import xl.output.OutputWriter;

public class SetConditionBlock extends ControlFlowBlock {
  public final int e;
  private AssignmentStatement h;
  public final BranchCondition f;
  private RegisterState i;
  private boolean j;
  private boolean k = false;

  public SetConditionBlock(
      LuaPrototype prototype,
      BranchCondition condition,
      int var3,
      int var4,
      int var5,
      int var6,
      boolean var7,
      RegisterState registers) {
    super(prototype, var5, var6);
    this.j = var7;
    if (var5 == var6) {
      this.b--;
    }

    this.e = var3;
    this.f = condition;
    this.i = registers;
  }

  @Override
  public void a(Statement statement) {
    if (!this.k && statement instanceof AssignmentStatement) {
      this.h = (AssignmentStatement) statement;
    } else if (statement instanceof BooleanIndicatorBlock) {
      this.k = true;
    }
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
  public void a(Decompiler decompiler, OutputWriter writer) {
    if (this.h != null && this.h.b() != null) {
      AssignmentStatement assignment = new AssignmentStatement(this.h.b(), this.g());
      assignment.a(decompiler, writer);
    } else {
      writer.writeText(new String("-- unhandled set block"));
      writer.newline();
    }
  }

  @Override
  public boolean b() {
    return false;
  }

  @Override
  public boolean c() {
    return false;
  }

  public void a(AssignmentStatement assignment) {
    this.h = assignment;
    this.f.a(assignment.c());
  }

  public Expression g() {
    return this.f.a(this.i);
  }

  @Override
  public InstructionOperation a(Decompiler decompiler) {
    if (this.j) {
      Expression expression = this.i.g(this.f.g, this.c);
      this.f.a(expression);
      return new RegisterAssignmentOperation(this.c - 1, this.f.g, this.f.a(this.i));
    } else {
      if (this.h != null) {
        this.f.a(this.h.c());
        AssignmentTarget target = this.h.b();
        Expression expression2 = this.g();
        return new SetConditionAssignmentOperation(this, this.c - 1, target, expression2);
      } else {
        return new ResolveSetConditionOperation(this, this.c - 1, decompiler);
      }
    }
  }
}
