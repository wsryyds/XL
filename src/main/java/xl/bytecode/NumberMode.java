package xl.bytecode;

public enum NumberMode {
  MODE_NUMBER,
  MODE_FLOAT,
  MODE_INTEGER;

  public static NumberMode[] a() {
    return values();
  }

  public static NumberMode a(String var0) {
    return Enum.valueOf(NumberMode.class, var0);
  }

  // $VF: synthetic method
  private static NumberMode[] b() {
    return new NumberMode[] {MODE_NUMBER, MODE_FLOAT, MODE_INTEGER};
  }
}
