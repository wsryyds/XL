package xl.bytecode;

public class InstructionStream {
  public static InstructionLayout DEFAULT_LAYOUT = new StandardInstructionLayout();
  private final InstructionLayout layout;
  private final OpcodeTable opcodeTable;
  private final int[] words;

  public InstructionStream(LuaPrototype prototype) {
    this.words = prototype.instructions;
    this.opcodeTable = prototype.chunk.version.opcodeTable();
    this.layout = prototype.chunk.instructionLayout;
  }

  public Opcode opcodeAt(int pc) {
    Opcode opcode = this.opcodeTable.lookupOpcode(this.opcodeNumberAt(pc));
    if (opcode == null) {
      UnknownOpcodeTracker.instance().record(pc, this.opcodeNumberAt(pc));
      return Opcode.UNKNOWN;
    } else {
      return opcode;
    }
  }

  public int opcodeNumberAt(int var1) {
    return this.words[var1 - 1] & 63;
  }

  public int operandAAt(int var1) {
    return this.layout.operandA(this.words[var1 - 1]);
  }

  public int operandCAt(int var1) {
    return this.layout.operandC(this.words[var1 - 1]);
  }

  public int operandBAt(int var1) {
    return this.layout.operandB(this.words[var1 - 1]);
  }

  public int operandBxAt(int var1) {
    return this.layout.operandBx(this.words[var1 - 1]);
  }

  public int signedOperandBxAt(int var1) {
    return this.layout.signedOperandBx(this.words[var1 - 1]);
  }

  public int wordAt(int var1) {
    return this.words[var1 - 1];
  }

  public int length() {
    return this.words.length;
  }

  public String formatAt(int pc) {
    return this.opcodeAt(pc).formatInstruction(this.wordAt(pc), this.layout);
  }
}
