package xl.decompile;

import java.util.ArrayList;
import java.util.List;
import xl.bytecode.LuaPrototype;
import xl.output.OutputWriter;

public class IfThenBlock extends ControlFlowBlock {
  private final BranchCondition e;
  private final ValueStack f;
  private final RegisterState h;
  private final List i;

  public IfThenBlock(LuaPrototype prototype, BranchCondition condition, RegisterState registers) {
    this(prototype, condition, null, registers);
  }

  public IfThenBlock(
      LuaPrototype prototype,
      BranchCondition condition,
      ValueStack conditionStack,
      RegisterState registers) {
    super(
        prototype,
        condition.b == condition.c ? condition.b - 1 : condition.b,
        condition.b == condition.c ? condition.b - 1 : condition.c);
    this.e = condition;
    this.f = conditionStack;
    this.h = registers;
    this.i = new ArrayList(condition.c - condition.b + 1);
  }

  @Override
  public void a(Statement statement) {
    this.i.add(statement);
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
  public void a(Decompiler decompiler, OutputWriter writer) {
    writer.writeText(new String("if "));
    this.e.a(this.h).a(decompiler, writer);
    writer.writeText(new String(" then"));
    writer.newline();
    writer.indent();
    Statement.a(decompiler, writer, this.i);
    writer.dedent();
    writer.writeText(new String("end"));
  }

  @Override
  public InstructionOperation a(Decompiler decompiler) {
    if (this.i.size() == 1) {
      Statement statement = (Statement) this.i.get(0);
      if (statement instanceof AssignmentStatement) {
        AssignmentStatement assignment = (AssignmentStatement) statement;
        if (assignment.d() == 1) {
          if (this.e instanceof RegisterTestCondition) {
            RegisterTestCondition var11 = (RegisterTestCondition) this.e;
            LocalDeclaration declaration = this.h.d(var11.h, var11.a);
            if (assignment.b().a(declaration)) {
              BinaryExpression var6;
              if (var11.i) {
                var6 =
                    new BinaryExpression(
                        new String("or"),
                        new LocalVariableExpression(declaration),
                        assignment.c(),
                        1,
                        0);
              } else {
                var6 =
                    new BinaryExpression(
                        new String("and"),
                        new LocalVariableExpression(declaration),
                        assignment.c(),
                        2,
                        0);
              }

              return new ConditionalAssignmentOperation(this, this.c - 1, assignment, var6);
            }
          } else {
          }
        } else {
        }
      } else {
      }
    } else {
      if (this.i.size() == 0) {
        if (this.f != null) {
          int var2 = this.e.b();
          if (var2 < 0) {
            int var3 = 0;

            while (true) {
              if (var3 >= this.h.a) {
                break;
              }

              if (this.h.j(var3, this.e.c - 1) >= this.e.b) {
                if (var2 >= 0) {
                  var2 = -1;

                  break;
                }

                var2 = var3;
              } else {
              }

              var3++;
            }
          } else {
          }

          if (var2 >= 0) {
            if (this.h.j(var2, this.e.c - 1) >= this.e.b) {
              Expression expression = this.h.i(var2, this.e.c);
              BranchCondition condition =
                  decompiler.a(this.f, ((BranchCondition) this.f.b()).c, var2);
              condition.a(expression);
              int var5 = var2;
              return new ConditionRegisterOperation(this, this.c - 1, var5, condition);
            }
          } else {
          }

          return super.a(decompiler);
        }
      } else {
      }
    }

    return super.a(decompiler);
  }

  @Override
  public List f() {
    return this.i;
  }

  // $VF: synthetic method
  static BranchCondition a(IfThenBlock ifBlock) {
    return ifBlock.e;
  }
}
