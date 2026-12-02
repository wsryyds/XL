package xl.output;

public class PrototypeOutputLimitException extends RuntimeException {
  public final int prototypeId;

  public PrototypeOutputLimitException(int var1) {
    super(new String("函数原型 ") + var1 + new String(" 输出超限"));
    this.prototypeId = var1;
  }
}
