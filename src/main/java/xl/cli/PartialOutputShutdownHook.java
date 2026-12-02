package xl.cli;

public class PartialOutputShutdownHook implements Runnable {
  // $VF: synthetic field
  final String[] a;

  public PartialOutputShutdownHook(String[] var1) {
    this.a = var1;
  }

  @Override
  public void run() {
    if (this.a[0] != null) {
      CliApplication.renameOutputWithSuffix(this.a[0], new String(".partial"));
    }
  }
}
