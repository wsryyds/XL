package xl.patch;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class JsonReader {
  private final String source;
  private int position;

  private JsonReader(String var1) {
    this.source = var1;
    this.position = 0;
  }

  public static Object parse(String var0) {
    JsonReader var1 = new JsonReader(var0);
    var1.f();
    Object var2 = var1.readValue();
    var1.f();
    if (var1.position < var1.source.length()) {
      throw new JsonParseException(
          new String("JSON 结束后仍有多余内容（位置 ") + var1.position + new String("）"));
    } else {
      return var2;
    }
  }

  private Object readValue() {
    if (this.position >= this.source.length()) {
      throw new JsonParseException(new String("JSON 提前结束"));
    }

    char character = this.source.charAt(this.position);
    switch (character) {
      case '"':
        return this.d();
      case '[':
        return this.readArray();
      case 'f':
        this.b(new String("false"));
        return Boolean.FALSE;
      case 'n':
        this.b(new String("null"));
        return null;
      case 't':
        this.b(new String("true"));
        return Boolean.TRUE;
      case '{':
        return this.readObject();
      default:
        return this.e();
    }
  }

  private Map readObject() {
    LinkedHashMap var1 = new LinkedHashMap();
    this.position++;
    this.f();
    if (this.g() == '}') {
      this.position++;
      return var1;
    }

    while (true) {
      this.f();
      if (this.g() != '"') {
        throw new JsonParseException(new String("对象键必须是字符串（位置 ") + this.position + new String("）"));
      }

      String var2 = this.d();
      this.f();
      if (this.g() != ':') {
        throw new JsonParseException(new String("缺少冒号（位置 ") + this.position + new String("）"));
      }

      this.position++;
      this.f();
      var1.put(var2, this.readValue());
      this.f();
      char var3 = this.g();
      if (var3 != ',') {
        if (var3 == '}') {
          this.position++;
          return var1;
        }

        throw new JsonParseException(
            new String("对象缺少 , 或 }（位置 ") + this.position + new String("）"));
      }

      this.position++;
    }
  }

  private List readArray() {
    ArrayList var1 = new ArrayList();
    this.position++;
    this.f();
    if (this.g() == ']') {
      this.position++;
      return var1;
    }

    while (true) {
      this.f();
      var1.add(this.readValue());
      this.f();
      char var2 = this.g();
      if (var2 != ',') {
        if (var2 == ']') {
          this.position++;
          return var1;
        }

        throw new JsonParseException(
            new String("数组缺少 , 或 ]（位置 ") + this.position + new String("）"));
      }

      this.position++;
    }
  }

  private String d() {
    StringBuilder builder = new StringBuilder();
    this.position++;

    while (this.position < this.source.length()) {
      char character = this.source.charAt(this.position++);
      if (character == '"') {
        return builder.toString();
      }

      if (character == '\\') {
        if (this.position >= this.source.length()) {
          throw new JsonParseException(new String("转义符后无内容"));
        }

        char character2 = this.source.charAt(this.position++);
        switch (character2) {
          case '"':
            builder.append('"');

            break;
          case '/':
            builder.append('/');

            break;
          case '\\':
            builder.append('\\');

            break;
          case 'b':
            builder.append('\b');

            break;
          case 'f':
            builder.append('\f');

            break;
          case 'n':
            builder.append('\n');

            break;
          case 'r':
            builder.append('\r');

            break;
          case 't':
            builder.append('\t');

            break;
          case 'u':
            if (this.position + 4 > this.source.length()) {
              throw new JsonParseException(new String("\\u 转义不完整"));
            }

            builder.append(
                (char)
                    Integer.parseInt(this.source.substring(this.position, this.position + 4), 16));
            this.position += 4;

            break;
          default:
            throw new JsonParseException(new String("不支持的转义 \\") + character2);
        }
      } else {
        builder.append(character);
      }
    }

    throw new JsonParseException(new String("字符串未闭合"));
  }

  private Object e() {
    int var1 = this.position;
    if (this.g() == '-') {
      this.position++;
    } else {
    }

    while (true) {
      if (this.position < this.source.length()) {
        if (new String("0123456789.eE+-").indexOf(this.source.charAt(this.position)) >= 0) {
          this.position++;

          continue;
        }

        break;
      }

      break;
    }

    String var2 = this.source.substring(var1, this.position);
    if (!var2.isEmpty()) {
      if (!var2.equals(new String("-"))) {
        if (var2.indexOf(46) < 0) {
          if (var2.indexOf(101) < 0) {
            if (var2.indexOf(69) < 0) {
              return Long.parseLong(var2);
            }
          } else {
          }
        } else {
        }

        return Double.parseDouble(var2);
      }
    } else {
    }

    throw new JsonParseException(new String("非法数字（位置 ") + var1 + new String("）"));
  }

  private void b(String var1) {
    if (!this.source.startsWith(var1, this.position)) {
      throw new JsonParseException(new String("非法字面量（位置 ") + this.position + new String("）"));
    }

    this.position = this.position + var1.length();
  }

  private void f() {
    while (true) {
      if (this.position < this.source.length()) {
        if (Character.isWhitespace(this.source.charAt(this.position))) {
          this.position++;

          continue;
        }

        break;
      }

      break;
    }
  }

  private char g() {
    if (this.position >= this.source.length()) {
      throw new JsonParseException(new String("JSON 提前结束"));
    } else {
      return this.source.charAt(this.position);
    }
  }
}
