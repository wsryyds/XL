package xl.cli;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import xl.output.OutputWriter;

public final class ConsoleInput {
  private static byte[] bufferedBytes = new byte[0];
  private static int bufferPosition = 0;
  private static boolean endOfInput = false;

  private ConsoleInput() {}

  public static void pollCancellation() {
    if (!endOfInput && !OutputWriter.isCancellationRequested()) {
      try {
        while (System.in.available() > 0) {
          int var0 = System.in.read();
          if (var0 == -1) {
            endOfInput = true;
            return;
          }

          if (var0 == 113 || var0 == 81) {
            OutputWriter.requestCancellation();
            return;
          }

          appendByte((byte) var0);
        }
      } catch (Exception error) {
        endOfInput = true;
      }
    }
  }

  public static boolean isEndOfInput() {
    return endOfInput;
  }

  public static String readLine() {
    ByteArrayOutputStream outputBytes = new ByteArrayOutputStream();

    while (bufferPosition < bufferedBytes.length) {
      byte var1 = bufferedBytes[bufferPosition++];
      if (var1 == 10) {
        clearConsumedBuffer();
        return decodeLine(outputBytes);
      }

      outputBytes.write(var1);
    }

    bufferedBytes = new byte[0];
    bufferPosition = 0;
    if (endOfInput) {
      return outputBytes.size() > 0 ? decodeLine(outputBytes) : null;
    }

    try {
      while (true) {
        int var3 = System.in.read();
        if (var3 == -1) {
          endOfInput = true;
          return outputBytes.size() > 0 ? decodeLine(outputBytes) : null;
        }

        if (var3 == 10) {
          return decodeLine(outputBytes);
        }

        outputBytes.write(var3);
      }
    } catch (IOException error) {
      endOfInput = true;
      return outputBytes.size() > 0 ? decodeLine(outputBytes) : null;
    }
  }

  private static void appendByte(byte var0) {
    byte[] var1 = new byte[bufferedBytes.length + 1];
    System.arraycopy(bufferedBytes, 0, var1, 0, bufferedBytes.length);
    var1[bufferedBytes.length] = var0;
    bufferedBytes = var1;
  }

  private static void clearConsumedBuffer() {
    if (bufferPosition >= bufferedBytes.length) {
      bufferedBytes = new byte[0];
      bufferPosition = 0;
    }
  }

  private static String decodeLine(ByteArrayOutputStream outputBytes) {
    return new String(outputBytes.toByteArray(), StandardCharsets.UTF_8);
  }
}
