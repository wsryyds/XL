package xl.decompile;

import xl.bytecode.LocalVariableInfo;

public class LocalDeclaration {
  public String name;
  public final int startPc;
  public final int endPc;
  public int register;
  public Expression e = null;
  public int f = -1;
  public boolean g = false;
  public boolean h = false;
  public boolean i = false;

  public LocalDeclaration(LocalVariableInfo localInfo) {
    this.name = localInfo.toString();
    this.startPc = localInfo.startPc;
    this.endPc = localInfo.endPc;
  }

  public LocalDeclaration(String var1, int var2, int var3) {
    this.name = var1;
    this.startPc = var2;
    this.endPc = var3;
  }
}
