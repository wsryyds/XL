package xl.bytecode;

public enum OperandFormat {
  A,
  A_B,
  A_C,
  A_B_C,
  A_Bx,
  A_sBx,
  Ax,
  sBx;

  public static OperandFormat[] a() {
    return values();
  }

  public static OperandFormat a(String var0) {
    return Enum.valueOf(OperandFormat.class, var0);
  }

  // $VF: synthetic method
  private static OperandFormat[] b() {
    return new OperandFormat[] {A, A_B, A_C, A_B_C, A_Bx, A_sBx, Ax, sBx};
  }
}
