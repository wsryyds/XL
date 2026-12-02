package xl.assemble;

import java.io.PrintStream;
import xl.output.OutputSink;

class AssemblyVerificationPrintSink implements OutputSink {
  // $VF: synthetic field
  final PrintStream a;

  AssemblyVerificationPrintSink(PrintStream printStream) {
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
