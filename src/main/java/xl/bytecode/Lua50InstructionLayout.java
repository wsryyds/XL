package xl.bytecode;

public class Lua50InstructionLayout implements InstructionLayout {
  private int a;
  private int b;
  private int c;
  private int d;
  private int e;
  private int f;
  private int g;
  private int h;
  private int i;
  private int j;

  public Lua50InstructionLayout(int var1, int var2, int var3, int var4) {
    this.d = var1;
    this.b = var4 + var1;
    this.c = var1;
    this.a = var3 + var4 + var1;
    this.e = (1 << var1) - 1;
    this.f = (1 << var2) - 1;
    this.g = (1 << var3) - 1;
    this.h = (1 << var3 + var4) - 1;
    this.i = (1 << var4) - 1;
    this.j = this.h / 2;
  }

  @Override
  public int operandA(int var1) {
    return var1 >> this.a & this.f;
  }

  @Override
  public int operandC(int var1) {
    return var1 >> this.d & this.i;
  }

  @Override
  public int operandB(int var1) {
    return var1 >> this.b & this.g;
  }

  @Override
  public int operandBx(int var1) {
    return var1 >> this.c & this.h;
  }

  @Override
  public int signedOperandBx(int var1) {
    return (var1 >> this.c & this.h) - this.j;
  }

  @Override
  public int opcodeNumber(int var1) {
    return var1 & this.e;
  }
}
