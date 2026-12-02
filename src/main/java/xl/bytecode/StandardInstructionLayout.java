package xl.bytecode;

class StandardInstructionLayout implements InstructionLayout {
  @Override
  public int operandA(int var1) {
    return var1 >> 6 & 0xFF;
  }

  @Override
  public int operandC(int var1) {
    return var1 >> 14 & 511;
  }

  @Override
  public int operandB(int var1) {
    return var1 >>> 23;
  }

  @Override
  public int operandBx(int var1) {
    return var1 >>> 14;
  }

  @Override
  public int signedOperandBx(int var1) {
    return (var1 >>> 14) - 131071;
  }

  @Override
  public int opcodeNumber(int var1) {
    return var1 & 63;
  }
}
