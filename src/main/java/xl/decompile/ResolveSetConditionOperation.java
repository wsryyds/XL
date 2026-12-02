package xl.decompile;

import xl.bytecode.Opcode;

class ResolveSetConditionOperation extends InstructionOperation {
  // $VF: synthetic field
  final Decompiler a;
  // $VF: synthetic field
  final SetConditionBlock b;

  ResolveSetConditionOperation(SetConditionBlock var1, int var2, Decompiler decompiler) {
    super(var2);
    this.b = var1;
    this.a = decompiler;
  }

  @Override
  public Statement a(RegisterState registers, ControlFlowBlock block) {
    Expression expression = null;
    int var4 = 0;
    {
      while (true) {
        if (var4 >= registers.a) {
          break;
        }

        if (registers.j(var4, this.b.f.c - 1) == this.b.f.c - 1) {
          expression = registers.i(var4, this.b.f.c);

          break;
        }

        var4++;
      }

      if (this.a.instructions.opcodeAt(this.b.f.c - 2) == Opcode.LOADBOOL) {
        if (this.a.instructions.operandCAt(this.b.f.c - 2) != 0) {
          int var5;
          label98:
          {
            var5 = this.a.instructions.operandAAt(this.b.f.c - 2);
            if (this.a.instructions.opcodeAt(this.b.f.c - 3) == Opcode.JMP) {
              if (this.a.instructions.signedOperandBxAt(this.b.f.c - 3) == 2) {
                expression = registers.i(var5, this.b.f.c - 2);

                break label98;
              }
            } else {
            }

            expression = registers.i(var5, this.b.f.b);
          }

          this.b.f.a(expression);
          if (registers.b(var5, this.b.f.c - 1)) {
            return new AssignmentStatement(
                registers.k(var5, this.b.f.c - 1), this.b.f.a(registers));
          }

          registers.a(var5, this.b.f.c - 1, this.b.f.a(registers));

          return null;
        }
      } else {
      }

      if (expression != null) {
        if (this.b.e >= 0) {
          this.b.f.a(expression);
          if (registers.b(this.b.e, this.b.f.c - 1)) {
            return new AssignmentStatement(
                registers.k(this.b.e, this.b.f.c - 1), this.b.f.a(registers));
          }

          registers.a(this.b.e, this.b.f.c - 1, this.b.f.a(registers));

          return null;
        }
      }

      System.out.println(new String("-- fail ") + (this.b.f.c - 1));
      System.out.println(expression);
      System.out.println(this.b.e);
      {
        return null;
      }
    }
  }
}
