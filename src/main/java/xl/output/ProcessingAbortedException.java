package xl.output;

public class ProcessingAbortedException extends RuntimeException {
  public final String reason;

  public ProcessingAbortedException(String var1) {
    super(var1);
    this.reason = var1;
  }
}
