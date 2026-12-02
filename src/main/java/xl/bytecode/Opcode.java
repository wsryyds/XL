package xl.bytecode;

public enum Opcode {
  MOVE(OperandFormat.A_B),
  LOADK(OperandFormat.A_Bx),
  LOADBOOL(OperandFormat.A_B_C),
  LOADNIL(OperandFormat.A_B),
  GETUPVAL(OperandFormat.A_B),
  GETGLOBAL(OperandFormat.A_Bx),
  GETTABLE(OperandFormat.A_B_C),
  SETGLOBAL(OperandFormat.A_Bx),
  SETUPVAL(OperandFormat.A_B),
  SETTABLE(OperandFormat.A_B_C),
  NEWTABLE(OperandFormat.A_B_C),
  SELF(OperandFormat.A_B_C),
  ADD(OperandFormat.A_B_C),
  SUB(OperandFormat.A_B_C),
  MUL(OperandFormat.A_B_C),
  DIV(OperandFormat.A_B_C),
  MOD(OperandFormat.A_B_C),
  POW(OperandFormat.A_B_C),
  UNM(OperandFormat.A_B),
  NOT(OperandFormat.A_B),
  LEN(OperandFormat.A_B),
  CONCAT(OperandFormat.A_B_C),
  JMP(OperandFormat.sBx),
  EQ(OperandFormat.A_B_C),
  LT(OperandFormat.A_B_C),
  LE(OperandFormat.A_B_C),
  TEST(OperandFormat.A_C),
  TESTSET(OperandFormat.A_B_C),
  CALL(OperandFormat.A_B_C),
  TAILCALL(OperandFormat.A_B_C),
  RETURN(OperandFormat.A_B),
  FORLOOP(OperandFormat.A_sBx),
  FORPREP(OperandFormat.A_sBx),
  TFORLOOP(OperandFormat.A_C),
  SETLIST(OperandFormat.A_B_C),
  CLOSE(OperandFormat.A),
  CLOSURE(OperandFormat.A_Bx),
  VARARG(OperandFormat.A_B),
  LOADKX(OperandFormat.A),
  GETTABUP(OperandFormat.A_B_C),
  SETTABUP(OperandFormat.A_B_C),
  TFORCALL(OperandFormat.A_C),
  EXTRAARG(OperandFormat.Ax),
  NEWTABLE50(OperandFormat.A_B_C),
  SETLIST50(OperandFormat.A_B_C),
  SETLISTO(OperandFormat.A_Bx),
  TFORPREP(OperandFormat.A_sBx),
  TEST50(OperandFormat.A_B_C),
  IDIV(OperandFormat.A_B_C),
  BAND(OperandFormat.A_B_C),
  BOR(OperandFormat.A_B_C),
  BXOR(OperandFormat.A_B_C),
  SHL(OperandFormat.A_B_C),
  SHR(OperandFormat.A_B_C),
  BNOT(OperandFormat.A_B),
  UNKNOWN(OperandFormat.A_B_C);

  private final OperandFormat operandFormat;

  public static Opcode[] allOpcodes() {
    return values();
  }

  public static Opcode opcodeByName(String var0) {
    return Enum.valueOf(Opcode.class, var0);
  }

  Opcode(OperandFormat operandFormat2) {
    this.operandFormat = operandFormat2;
  }

  public OperandFormat operandFormat() {
    return this.operandFormat;
  }

  public String formatInstruction(int var1, InstructionLayout layout) {
    switch (this.operandFormat) {
      case A:
        return this.name() + new String(" ") + layout.operandA(var1);
      case A_B:
        return this.name()
            + new String(" ")
            + layout.operandA(var1)
            + new String(" ")
            + layout.operandB(var1);
      case A_C:
        return this.name()
            + new String(" ")
            + layout.operandA(var1)
            + new String(" ")
            + layout.operandC(var1);
      case A_B_C:
        return this.name()
            + new String(" ")
            + layout.operandA(var1)
            + new String(" ")
            + layout.operandB(var1)
            + new String(" ")
            + layout.operandC(var1);
      case A_Bx:
        return this.name()
            + new String(" ")
            + layout.operandA(var1)
            + new String(" ")
            + layout.operandBx(var1);
      case A_sBx:
        return this.name()
            + new String(" ")
            + layout.operandA(var1)
            + new String(" ")
            + layout.signedOperandBx(var1);
      case Ax:
        return this.name() + new String(" <Ax>");
      case sBx:
        return this.name() + new String(" ") + layout.signedOperandBx(var1);
      default:
        return this.name();
    }
  }

  // $VF: synthetic method
  private static Opcode[] c() {
    return new Opcode[] {
      MOVE,
      LOADK,
      LOADBOOL,
      LOADNIL,
      GETUPVAL,
      GETGLOBAL,
      GETTABLE,
      SETGLOBAL,
      SETUPVAL,
      SETTABLE,
      NEWTABLE,
      SELF,
      ADD,
      SUB,
      MUL,
      DIV,
      MOD,
      POW,
      UNM,
      NOT,
      LEN,
      CONCAT,
      JMP,
      EQ,
      LT,
      LE,
      TEST,
      TESTSET,
      CALL,
      TAILCALL,
      RETURN,
      FORLOOP,
      FORPREP,
      TFORLOOP,
      SETLIST,
      CLOSE,
      CLOSURE,
      VARARG,
      LOADKX,
      GETTABUP,
      SETTABUP,
      TFORCALL,
      EXTRAARG,
      NEWTABLE50,
      SETLIST50,
      SETLISTO,
      TFORPREP,
      TEST50,
      IDIV,
      BAND,
      BOR,
      BXOR,
      SHL,
      SHR,
      BNOT,
      UNKNOWN
    };
  }
}
