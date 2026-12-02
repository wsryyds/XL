package xl.output;

import java.io.File;
import java.lang.ProcessBuilder.Redirect;
import xl.cli.ConsoleInput;

public class OutputWriter {
  private static volatile long maxLines = 5000000L;
  private static volatile long maxBytes = 104857600L;
  private static volatile long deadlineMillis = 0L;
  private static volatile int prototypeLineLimit = 1000000;
  private static volatile boolean cancellationRequested = false;
  private static volatile boolean collapseRepeats = false;
  private static final int g = 10;
  private static final int h = 5;
  private static long emittedLines = 0L;
  private static long emittedBytes = 0L;
  private static long k = 0L;
  private static long l = 0L;
  private static long m = 0L;
  private static boolean n = false;
  private static int o = -1;
  private static final int p = 58;
  private static Boolean q = null;
  private static long[] r = new long[64];
  private static int[] s = new int[64];
  private static int t = 0;
  private OutputSink sink;
  private int indentWidth = 0;
  private int column = 0;
  private StringBuilder x = null;
  private String y = null;
  private String z = null;
  private long A = 0L;
  private long B = 0L;

  private static boolean o() {
    if (q == null) {
      boolean var0 = System.console() != null;
      if (!var0) {
        try {
          Process childProcess =
              new ProcessBuilder(new String("sh"), new String("-c"), new String("test -t 2"))
                  .redirectError(Redirect.INHERIT)
                  .start();
          var0 = childProcess.waitFor() == 0;
        } catch (Throwable error) {
          var0 = false;
        }
      }

      q = var0;
    }

    return q;
  }

  public OutputWriter() {
    this(new ConsoleOutputSink());
  }

  public OutputWriter(OutputSink outputSink) {
    this.sink = outputSink;
  }

  public static void configureLimits(long var0, long var2, long var4, int var6) {
    maxLines = var0;
    maxBytes = var2 <= 0L ? 0L : var2 * 1024L * 1024L;
    deadlineMillis = var4 > 0L ? System.currentTimeMillis() + var4 * 1000L : 0L;
    prototypeLineLimit = var6;
    cancellationRequested = false;
    emittedLines = 0L;
    emittedBytes = 0L;
    k = 0L;
    l = 0L;
    m = System.currentTimeMillis();
    n = false;
    o = -1;
    t = 0;
  }

  public static void requestCancellation() {
    cancellationRequested = true;
  }

  public static boolean isCancellationRequested() {
    return cancellationRequested;
  }

  public static long emittedLines() {
    return emittedLines;
  }

  public static long emittedBytes() {
    return emittedBytes;
  }

  public static long maxLines() {
    return maxLines;
  }

  public static void enterPrototype(int var0) {
    if (t < r.length) {
      r[t] = emittedLines;
      s[t] = var0;
    }

    t++;
  }

  public static void leavePrototype() {
    if (t > 0) {
      t--;
    }
  }

  private void p() {
    if (t > 0) {
      if (prototypeLineLimit > 0) {
        int var1 = Math.min(t, r.length) - 1;
        if (emittedLines - r[var1] > prototypeLineLimit) {
          throw new PrototypeOutputLimitException(s[var1]);
        }
      } else {
      }
    } else {
    }

    if (emittedLines % 1024L == 0L) {
      if (cancellationRequested) {
        throw new ProcessingAbortedException(new String("用户中断"));
      }

      if (deadlineMillis > 0L) {
        if (System.currentTimeMillis() > deadlineMillis) {
          throw new ProcessingAbortedException(new String("处理超时"));
        }
      } else {
      }

      if (maxLines > 0L) {
        if (emittedLines > maxLines) {
          throw new ProcessingAbortedException(new String("输出行数超过上限 ") + maxLines);
        }
      } else {
      }

      if (maxBytes > 0L) {
        if (emittedBytes > maxBytes) {
          throw new ProcessingAbortedException(
              new String("输出大小超过上限 ") + maxBytes / 1048576L + new String(" MB"));
        }
      } else {
      }

      if (cancellationRequested) {
        throw new ProcessingAbortedException(new String("用户中断"));
      }

      if (deadlineMillis > 0L) {
        if (System.currentTimeMillis() > deadlineMillis) {
          throw new ProcessingAbortedException(new String("处理超时"));
        }
      } else {
      }

      if (maxLines > 0L) {
        if (emittedLines > maxLines) {
          throw new ProcessingAbortedException(new String("输出行数超过上限 ") + maxLines);
        }
      } else {
      }

      if (maxBytes > 0L) {
        if (emittedBytes > maxBytes) {
          throw new ProcessingAbortedException(
              new String("输出大小超过上限 ") + maxBytes / 1048576L + new String(" MB"));
        }
      } else {
      }
    } else {
    }

    this.q();
  }

  private void q() {
    long timestampMillis = System.currentTimeMillis();
    if (timestampMillis - k >= 2000L || emittedLines - l >= 5000L) {
      k = timestampMillis;
      l = emittedLines;
      int var3 = maxLines > 0L ? (int) Math.min(100L, emittedLines * 100L / maxLines) : -1;
      if (o()) {
        n = true;
        System.err.print(this.c(var3));
      } else if (var3 >= 0 && var3 / 10 > o) {
        o = var3 / 10;
        System.err.println(
            new String("[进度] ")
                + String.format(new String("%3d"), var3)
                + new String("% | 已输出 ")
                + a(emittedLines)
                + new String(" 行 | 已写入 ")
                + b(emittedBytes)
                + new String(" MB"));
      }
    }
  }

  private String c(int var1) {
    StringBuilder builder = new StringBuilder();
    builder.append(new String("\r["));
    if (var1 >= 0) {
      int var3 = var1 >= 100 ? 10 : var1 / 10;

      for (int index = 0; index < 10; index++) {
        if (index < var3) {
          builder.append('=');
        } else if (index == var3) {
          builder.append('>');
        } else {
          builder.append(' ');
        }
      }

      builder.append(new String("] ")).append(String.format(new String("%3d"), var1)).append('%');
    } else {
      builder.append(new String("    --    ]  --%"));
    }

    if (collapseRepeats && emittedLines == 0L && this.B > 0L) {
      builder
          .append(new String(" | 已处理 "))
          .append(String.format(new String("%9s"), a(this.B)))
          .append(new String(" 行"));
    } else {
      builder
          .append(new String(" | 已输出 "))
          .append(String.format(new String("%9s"), a(emittedLines)));
      builder
          .append(new String(" 行 | 已写入 "))
          .append(String.format(new String("%5s"), b(emittedBytes)))
          .append(new String(" MB"));
    }

    return d(builder.toString());
  }

  private static String d(String var0) {
    int var1 = 0;

    for (int index = 0; index < var0.length(); index++) {
      char character = var0.charAt(index);
      if (character != '\r' && character != '\n') {
        var1 += character >= 11904 ? 2 : 1;
      }
    }

    StringBuilder builder = new StringBuilder(var0);

    while (var1 < 58) {
      builder.append(' ');
      var1++;
    }

    return builder.toString();
  }

  private static String a(long var0) {
    String var2 = Long.toString(var0);
    StringBuilder builder = new StringBuilder();
    int var4 = 0;
    {
      while (true) {
        if (var4 >= var2.length()) {
          return builder.toString();
        }

        if (var4 > 0) {
          if ((var2.length() - var4) % 3 == 0) {
            builder.append(',');
          } else {
          }
        } else {
        }

        builder.append(var2.charAt(var4));
        var4++;
      }
    }
  }

  private static String b(long var0) {
    long var2 = var0 * 10L / 1048576L;
    return var2 / 10L + new String(".") + var2 % 10L;
  }

  private static String c(long var0) {
    long var2 = var0 / 100L;
    return var2 / 10L + new String(".") + var2 % 10L;
  }

  public static void a(String var0, String var1) {
    long var2 = System.currentTimeMillis() - m;
    String fileName = var0 == null ? new String("-") : new File(var0).getName();
    System.err.println(
        new String("[")
            + var1
            + new String("] 输出: ")
            + fileName
            + new String(" | ")
            + a(emittedLines)
            + new String(" 行 | ")
            + b(emittedBytes)
            + new String(" MB | 耗时 ")
            + c(var2)
            + new String(" 秒"));
  }

  public static void g() {
    r();
    if (cancellationRequested) {
      throw new ProcessingAbortedException(new String("用户中断"));
    }

    if (deadlineMillis > 0L) {
      if (System.currentTimeMillis() > deadlineMillis) {
        throw new ProcessingAbortedException(new String("处理超时"));
      }
    } else {
    }
  }

  private static void r() {
    ConsoleInput.pollCancellation();
  }

  public static void h() {
    if (n) {
      if (o()) {
        System.err.println();
      }

      n = false;
    }
  }

  public static void setCollapseRepeats(boolean var0) {
    collapseRepeats = var0;
  }

  private static boolean e(String var0) {
    if (var0.indexOf(10) >= 0) {
      return false;
    }

    String var1 = var0.trim();
    if (!var1.isEmpty() && !var1.startsWith(new String("--"))) {
      char character = var1.charAt(0);
      boolean var3 =
          character >= 'a' && character <= 'z'
              || character >= 'A' && character <= 'Z'
              || character >= '0' && character <= '9'
              || character == '_'
              || character == '(';
      if (!var3) {
        return false;
      }

      String[] var4 =
          new String[] {
            new String("end"),
            new String("else"),
            new String("elseif"),
            new String("until"),
            new String("then"),
            new String("do"),
            new String("local"),
            new String("function"),
            new String("if"),
            new String("for"),
            new String("while"),
            new String("repeat"),
            new String("return"),
            new String("break")
          };

      for (int index = 0; index < var4.length; index++) {
        if (var1.startsWith(var4[index])) {
          int length = var4[index].length();
          char var7 = var1.length() > length ? var1.charAt(length) : '\u0000';
          boolean var8 =
              (var7 < 'a' || var7 > 'z')
                  && (var7 < 'A' || var7 > 'Z')
                  && (var7 < '0' || var7 > '9')
                  && var7 != '_';
          if (var8) {
            return false;
          }
        }
      }

      return true;
    } else {
      return false;
    }
  }

  private static String f(String var0) {
    int var1 = 0;

    while (var1 < var0.length() && var0.charAt(var1) == ' ') {
      var1++;
    }

    return var0.substring(0, var1);
  }

  private void g(String var1) {
    this.B++;
    if (this.B % 4096L == 0L) {
      g();
      this.q();
    }

    if (this.y == null) {
      this.y = var1;
      this.A = 1L;
    } else if (this.z == null && this.A == 1L) {
      if (var1.equals(this.y)) {
        this.A = 2L;
      } else {
        this.z = var1;
        this.A = 2L;
      }
    } else {
      if (this.z == null) {
        if (var1.equals(this.y)) {
          this.A++;
          return;
        }
      } else {
        long var2 = this.A + 1L;
        String var4 = var2 % 2L == 1L ? this.y : this.z;
        if (var1.equals(var4)) {
          this.A++;
          return;
        }
      }

      this.s();
      this.y = var1;
      this.z = null;
      this.A = 1L;
    }
  }

  private void s() {
    if (this.y != null && this.A != 0L) {
      if (this.z == null) {
        if (this.A >= 10L) {
          String var1 = f(this.y);
          String var2 = this.y.substring(var1.length());
          this.h(var1 + new String("-- [xl: 检测到 ") + this.A + new String(" 次重复操作，已折叠为循环]"));
          this.h(var1 + new String("for _ = 1, ") + this.A + new String(" do"));
          this.h(var1 + new String("  ") + var2);
          this.h(var1 + new String("end"));
        } else {
          for (long var9 = 0L; var9 < this.A; var9++) {
            this.h(this.y);
          }
        }
      } else {
        long var10 = this.A / 2L;
        long var3 = this.A % 2L;
        if (var10 >= 5L) {
          String var5 = f(this.y);
          String var6 = f(this.z);
          this.h(var5 + new String("-- [xl: 检测到 ") + var10 + new String(" 次重复操作，已折叠为循环]"));
          this.h(var5 + new String("for _ = 1, ") + var10 + new String(" do"));
          this.h(var5 + new String("  ") + this.y.substring(var5.length()));
          this.h(var5 + new String("  ") + this.z.substring(var6.length()));
          this.h(var5 + new String("end"));

          for (long var7 = 0L; var7 < var3; var7++) {
            this.h(this.y);
          }
        } else {
          for (long var11 = 0L; var11 < this.A; var11++) {
            this.h(var11 % 2L == 0L ? this.y : this.z);
          }
        }
      }

      this.t();
    } else {
      this.t();
    }
  }

  private void t() {
    this.y = null;
    this.z = null;
    this.A = 0L;
  }

  private void h(String var1) {
    this.sink.writeText(var1);
    this.sink.newline();
    emittedLines++;
    emittedBytes = emittedBytes + (var1.length() + 1);
    this.column = 0;
    this.p();
  }

  public void flushPendingText() {
    if (!collapseRepeats) {
    } else {
      if (this.y != null) {
        this.s();
      }

      if (this.x != null) {
        if (this.x.length() > 0) {
          String var1 = this.x.toString();
          this.x.setLength(0);
          this.sink.writeText(var1);
          emittedBytes = emittedBytes + var1.length();
        } else {
        }
      }
    }
  }

  public void indent() {
    this.indentWidth += 4;
  }

  public void dedent() {
    this.indentWidth -= 4;
  }

  public int indentWidth() {
    return this.indentWidth;
  }

  public int column() {
    return this.column;
  }

  public void setIndentWidth(int var1) {
    this.indentWidth = var1;
  }

  private void u() {
    if (this.column != 0) {
    } else {
      int var1 = this.indentWidth;
      {
        while (true) {
          if (var1 == 0) {
            return;
          }

          this.sink.writeText(new String(" "));
          emittedBytes++;
          this.column++;
          var1--;
        }
      }
    }
  }

  public static String a(String var0) {
    if (var0 != null) {
      if (!var0.isEmpty()) {
        StringBuilder builder;
        label125:
        {
          char var2;
          label126:
          {
            builder = new StringBuilder();
            var2 = var0.charAt(0);
            if (var2 >= 'a') {
              if (var2 <= 'z') {
                break label126;
              }
            } else {
            }

            if (var2 >= 'A') {
              if (var2 <= 'Z') {
                break label126;
              }
            } else {
            }

            if (var2 != '_') {
              builder.append('_');
              if (var2 >= '0') {
                if (var2 <= '9') {
                  builder.append(var2);
                } else {
                }
              } else {
              }
              break label125;
            }
          }

          builder.append(var2);
        }

        int var3 = 1;
        {
          while (var3 < var0.length()) {
            label90:
            {
              char var4;
              label128:
              {
                var4 = var0.charAt(var3);
                if (var4 >= 'a') {
                  if (var4 <= 'z') {
                    break label128;
                  }
                } else {
                }

                if (var4 >= 'A') {
                  if (var4 <= 'Z') {
                    break label128;
                  }
                } else {
                }

                if (var4 >= '0') {
                  if (var4 <= '9') {
                    break label128;
                  }
                } else {
                }

                if (var4 != '_') {
                  builder.append('_');

                  break label90;
                }
              }

              builder.append(var4);
            }

            var3++;
          }

          return builder.toString();
        }
      }
    }

    return var0;
  }

  public void writeText(String var1) {
    if (!collapseRepeats) {
      this.u();
      this.sink.writeText(var1);
      emittedBytes = emittedBytes + var1.length();
      this.column = this.column + var1.length();
    } else {
      if (this.x == null) {
        this.x = new StringBuilder();
      }

      if (this.column != 0) {
      } else {
        int var2 = this.indentWidth;

        while (var2 != 0) {
          this.x.append(' ');
          var2--;
        }
      }

      this.x.append(var1);
      this.column = this.column + var1.length();
    }
  }

  public void writeByte(byte var1) {
    if (collapseRepeats) {
      if (this.x == null) {
        this.x = new StringBuilder();
      }

      if (this.column == 0) {
        int var2 = this.indentWidth;

        while (var2 != 0) {
          this.x.append(' ');
          var2--;
        }
      } else {
      }

      this.x.append((char) (var1 & 0xFF));
      this.column++;
    } else {
      this.u();
      this.sink.writeByte(var1);
      emittedBytes++;
      this.column++;
    }
  }

  public void newline() {
    if (collapseRepeats) {
      String var1 = this.x == null ? "" : this.x.toString();
      if (this.x != null) {
        this.x.setLength(0);
      }

      this.column = 0;
      if (e(var1)) {
        this.g(var1);
      } else {
        if (this.y != null) {
          this.s();
        }

        this.h(var1);
      }
    } else {
      this.u();
      this.sink.newline();
      emittedLines++;
      emittedBytes++;
      this.column = 0;
      this.p();
    }
  }

  public void writeLine(String var1) {
    this.writeText(var1);
    this.newline();
  }
}
