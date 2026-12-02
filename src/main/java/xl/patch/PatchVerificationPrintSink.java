package xl.patch;

import java.io.PrintStream;
import xl.output.OutputSink;

class PatchVerificationPrintSink implements OutputSink {
  // $VF: synthetic field
  final PrintStream a;

  PatchVerificationPrintSink(PrintStream printStream) {
    this.a = printStream;
  }

  @Override
  public void writeText(String var1) {
    this.a.print(var1);
  }

  @Override
  public void writeByte(byte var1) {
    this.a.print(var1);
  }

  @Override
  public void newline() {
    this.a.println();
  }
}
