package xl.bytecode;

import java.math.BigInteger;

public class ChunkInteger extends ChunkObject {
  private final BigInteger a;
  private final int b;
  private static BigInteger c = null;
  private static BigInteger d = null;

  public ChunkInteger(ChunkInteger chunkInteger) {
    this.a = chunkInteger.a;
    this.b = chunkInteger.b;
  }

  public ChunkInteger(int var1) {
    this.a = null;
    this.b = var1;
  }

  public ChunkInteger(BigInteger var1) {
    this.a = var1;
    this.b = 0;
    if (c == null) {
      c = BigInteger.valueOf(2147483647L);
      d = BigInteger.valueOf(-2147483648L);
    }
  }

  public int a() {
    if (this.a == null) {
      return this.b;
    }

    if (this.a.compareTo(c) <= 0) {
      if (this.a.compareTo(d) >= 0) {
        return this.a.intValue();
      }
    } else {
    }

    throw new IllegalStateException(new String("整数值超出本工具可处理的范围。"));
  }

  public void a(Runnable var1) {
    if (this.a == null) {
      int var2 = this.b;
      {
        while (true) {
          if (var2-- == 0) {
            return;
          }

          var1.run();
        }
      }
    } else {
      BigInteger var4 = this.a;
      {
        while (var4.signum() > 0) {
          var1.run();
          var4 = var4.subtract(BigInteger.ONE);
        }

        return;
      }
    }
  }
}
