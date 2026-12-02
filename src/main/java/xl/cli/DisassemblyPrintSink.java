package xl.cli;

import java.io.PrintStream;
import xl.output.OutputSink;

public class DisassemblyPrintSink implements OutputSink {
  // $VF: synthetic field
  final PrintStream a;

  public DisassemblyPrintSink(PrintStream printStream) {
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
