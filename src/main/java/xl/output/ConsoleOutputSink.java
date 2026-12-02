package xl.output;

class ConsoleOutputSink implements OutputSink {
  @Override
  public void writeText(String var1) {
    System.out.print(var1);
  }

  @Override
  public void writeByte(byte var1) {
    System.out.write(var1);
  }

  @Override
  public void newline() {
    System.out.println();
  }
}
