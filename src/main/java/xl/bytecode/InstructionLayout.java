package xl.bytecode;

public interface InstructionLayout {
  int operandA(int var1);

  int operandC(int var1);

  int operandB(int var1);

  int operandBx(int var1);

  int signedOperandBx(int var1);

  int opcodeNumber(int var1);
}
