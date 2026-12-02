package xl.assemble;

public class BitwiseCompatibilityRewriter {
  public static boolean a(String sourceText) {
    int length = sourceText.length();
    int cursor = 0;
    {
      label278:
      while (true) {
        if (cursor >= length) {
          return false;
        }

        char character = sourceText.charAt(cursor);
        if (character != '"') {
          if (character != '\'') {
            if (character == '[') {
              label268:
              if (cursor + 1 < length) {
                if (sourceText.charAt(cursor + 1) != '[') {
                  if (sourceText.charAt(cursor + 1) != '=') {
                    break label268;
                  }
                } else {
                }

                int longStringEqualsCount = 0;
                int openingDelimiterCursor = cursor + 1;

                while (true) {
                  if (openingDelimiterCursor >= length) {
                    break;
                  }

                  if (sourceText.charAt(openingDelimiterCursor) != '=') {
                    break;
                  }

                  longStringEqualsCount++;
                  openingDelimiterCursor++;
                }

                if (openingDelimiterCursor < length) {
                  if (sourceText.charAt(openingDelimiterCursor) == '[') {
                    cursor = a(sourceText, cursor, longStringEqualsCount);

                    continue;
                  }
                } else {
                }
              } else {
              }
            } else {
            }

            if (character == '-') {
              if (cursor + 1 < length) {
                if (sourceText.charAt(cursor + 1) == '-') {
                  int commentContentStart = cursor + 2;
                  int commentEqualsCount = 0;

                  while (true) {
                    if (commentContentStart < length) {
                      if (sourceText.charAt(commentContentStart) == '=') {
                        commentEqualsCount++;
                        commentContentStart++;

                        continue;
                      }

                      break;
                    }

                    break;
                  }

                  if (commentContentStart + 1 < length) {
                    label239:
                    if (sourceText.charAt(commentContentStart) == '[') {
                      label289:
                      {
                        if (commentContentStart + 1 < length) {
                          if (sourceText.charAt(commentContentStart + 1) == '[') {
                            break label289;
                          }
                        } else {
                        }

                        if (commentEqualsCount <= 0) {
                          break label239;
                        }

                        if (commentContentStart >= length) {
                          break label239;
                        }

                        if (sourceText.charAt(commentContentStart) != '[') {
                          break label239;
                        }
                      }

                      int var6 = commentContentStart;
                      int var7 = 0;

                      while (true) {
                        if (var6 >= length) {
                          break;
                        }

                        if (sourceText.charAt(var6) != '=') {
                          break;
                        }

                        var7++;
                        var6++;
                      }

                      if (var6 < length) {
                        if (sourceText.charAt(var6) == '[') {
                          cursor = a(sourceText, cursor + 2, var7);

                          continue;
                        }
                      } else {
                      }
                    } else {
                    }
                  } else {
                  }

                  while (cursor < length) {
                    if (sourceText.charAt(cursor) == '\n') {
                      continue label278;
                    }

                    cursor++;
                  }

                  continue;
                }
              } else {
              }
            } else {
            }

            if (character == '<') {
              if (cursor + 1 < length) {
                if (sourceText.charAt(cursor + 1) == '<') {
                  return true;
                }
              } else {
              }
            } else {
            }

            if (character == '>') {
              if (cursor + 1 < length) {
                if (sourceText.charAt(cursor + 1) == '>') {
                  return true;
                }
              } else {
              }
            } else {
            }

            if (character == '/') {
              if (cursor + 1 < length) {
                if (sourceText.charAt(cursor + 1) == '/') {
                  return true;
                }
              } else {
              }
            } else {
            }

            if (character == '~') {
              if (cursor + 1 < length) {
                if (sourceText.charAt(cursor + 1) != '=') {
                  return true;
                }
              } else {
              }
            } else {
            }

            if (character == '&') {
              return true;
            }

            if (character == '|') {
              return true;
            }

            cursor++;

            continue;
          }
        } else {
        }

        cursor = a(sourceText, cursor, character);
      }
    }
  }

  public static String b(String sourceText) {
    String rewrittenSource = sourceText;
    int passIndex = 0;
    {
      while (true) {
        if (passIndex >= 16) {
          return rewrittenSource;
        }

        if (!a(rewrittenSource)) {
          return rewrittenSource;
        }

        String nextPassSource = c(rewrittenSource);
        if (nextPassSource.equals(rewrittenSource)) {
          return rewrittenSource;
        }

        rewrittenSource = nextPassSource;
        passIndex++;
      }
    }
  }

  private static String c(String sourceText) {
    StringBuilder builder = new StringBuilder(sourceText.length() + 64);
    int length = sourceText.length();
    int cursor = 0;

    while (cursor < length) {
      char character = sourceText.charAt(cursor);
      if (character != '"' && character != '\'') {
        if (character == '['
            && cursor + 1 < length
            && (sourceText.charAt(cursor + 1) == '[' || sourceText.charAt(cursor + 1) == '=')) {
          int delimiterCursor = cursor + 1;
          int equalsCount = 0;

          while (delimiterCursor < length && sourceText.charAt(delimiterCursor) == '=') {
            equalsCount++;
            delimiterCursor++;
          }

          if (delimiterCursor < length && sourceText.charAt(delimiterCursor) == '[') {
            int longStringEnd = a(sourceText, cursor, equalsCount);
            builder.append(sourceText, cursor, longStringEnd);
            cursor = longStringEnd;
            continue;
          }
        }

        if (character == '-' && cursor + 1 < length && sourceText.charAt(cursor + 1) == '-') {
          int commentStart = cursor + 2;
          int commentDelimiterCursor = commentStart;
          int commentEqualsCount = 0;

          while (commentDelimiterCursor < length
              && sourceText.charAt(commentDelimiterCursor) == '=') {
            commentEqualsCount++;
            commentDelimiterCursor++;
          }

          if (commentDelimiterCursor < length && sourceText.charAt(commentDelimiterCursor) == '[') {
            int longCommentEnd = a(sourceText, cursor + 2, commentEqualsCount);
            builder.append(sourceText, cursor, longCommentEnd);
            cursor = longCommentEnd;
          } else {
            while (cursor < length && sourceText.charAt(cursor) != '\n') {
              builder.append(sourceText.charAt(cursor));
              cursor++;
            }
          }
        } else if (character == '<'
            && cursor + 1 < length
            && sourceText.charAt(cursor + 1) == '<') {
          int[] leftShiftResult = a(sourceText, cursor, 2, new String("bit32.lshift"), builder);
          cursor = leftShiftResult[0];
        } else if (character == '>'
            && cursor + 1 < length
            && sourceText.charAt(cursor + 1) == '>') {
          int[] rightShiftResult = a(sourceText, cursor, 2, new String("bit32.rshift"), builder);
          cursor = rightShiftResult[0];
        } else if (character == '/'
            && cursor + 1 < length
            && sourceText.charAt(cursor + 1) == '/') {
          int[] floorDivisionResult =
              a(sourceText, cursor, 2, new String("math.floor-div"), builder);
          cursor = floorDivisionResult[0];
        } else if (character != '&'
            || cursor + 1 < length && sourceText.charAt(cursor + 1) == '&') {
          if (character != '|' || cursor + 1 < length && sourceText.charAt(cursor + 1) == '|') {
            if (character == '~'
                && (cursor + 1 >= length || sourceText.charAt(cursor + 1) != '=')) {
              int previousTokenCursor = cursor - 1;

              while (previousTokenCursor >= 0 && a(sourceText.charAt(previousTokenCursor))) {
                previousTokenCursor--;
              }

              boolean var17 =
                  previousTokenCursor >= 0
                      && (b(sourceText.charAt(previousTokenCursor))
                          || sourceText.charAt(previousTokenCursor) == ')'
                          || sourceText.charAt(previousTokenCursor) == ']'
                          || sourceText.charAt(previousTokenCursor) == '"'
                          || sourceText.charAt(previousTokenCursor) == '\'');
              if (var17) {
                int[] xorResult = a(sourceText, cursor, 1, new String("bit32.bxor"), builder);
                cursor = xorResult[0];
              } else {
                int[] unaryOperandRange = b(sourceText, cursor + 1);
                String unaryOperand =
                    sourceText.substring(unaryOperandRange[0], unaryOperandRange[1]).trim();
                builder
                    .append(new String("bit32.bnot("))
                    .append(unaryOperand)
                    .append(new String(")"));
                cursor = unaryOperandRange[1];
              }
            } else {
              builder.append(character);
              cursor++;
            }
          } else {
            int[] orResult = a(sourceText, cursor, 1, new String("bit32.bor"), builder);
            cursor = orResult[0];
          }
        } else {
          int[] andResult = a(sourceText, cursor, 1, new String("bit32.band"), builder);
          cursor = andResult[0];
        }
      } else {
        int quotedStringEnd = a(sourceText, cursor, character);
        builder.append(sourceText, cursor, quotedStringEnd);
        cursor = quotedStringEnd;
      }
    }

    return builder.toString();
  }

  private static int[] a(
      String sourceText,
      int operatorOffset,
      int operatorLength,
      String compatibilityOperation,
      StringBuilder builder) {
    int leftOperandStart = a(sourceText, operatorOffset);
    String leftOperand = sourceText.substring(leftOperandStart, operatorOffset).trim();
    int[] rightOperandRange = b(sourceText, operatorOffset + operatorLength);
    String rightOperand = sourceText.substring(rightOperandRange[0], rightOperandRange[1]).trim();
    if (compatibilityOperation.equals(new String("math.floor-div"))) {
      builder
          .append(new String("math.floor(("))
          .append(leftOperand)
          .append(new String(") / ("))
          .append(rightOperand)
          .append(new String("))"));
      {
        return new int[] {rightOperandRange[1]};
      }
    } else {
      builder
          .append(compatibilityOperation)
          .append(new String("("))
          .append(leftOperand)
          .append(new String(", "))
          .append(rightOperand)
          .append(new String(")"));
      {
        return new int[] {rightOperandRange[1]};
      }
    }
  }

  private static int a(String sourceText, int operandEnd) {
    int cursor = operandEnd - 1;

    while (true) {
      if (cursor >= 0) {
        if (a(sourceText.charAt(cursor))) {
          cursor--;

          continue;
        }

        break;
      }

      break;
    }

    if (cursor < 0) {
      return operandEnd;
    }

    while (true) {
      while (true) {
        if (cursor < 0) {
          return cursor + 1;
        }

        char character = sourceText.charAt(cursor);
        if (character == ')') {
          cursor = a(sourceText, cursor, '(', ')');
          cursor--;

          break;
        }

        if (character == ']') {
          cursor = a(sourceText, cursor, '[', ']');
          cursor--;

          break;
        }

        if (!b(character)) {
          if (character != '"') {
            if (character != '\'') {
              return cursor + 1;
            }
          } else {
          }

          cursor = b(sourceText, cursor, character);
          if (--cursor < 0) {
            return cursor + 1;
          }

          if (sourceText.charAt(cursor) != ')') {
            if (sourceText.charAt(cursor) != ']') {
              return cursor + 1;
            }
          } else {
          }
        } else {
          while (true) {
            if (cursor >= 0) {
              if (b(sourceText.charAt(cursor))) {
                cursor--;

                continue;
              }

              break;
            }

            break;
          }

          label150:
          while (true) {
            if (cursor < 0) {
              break;
            }

            if (sourceText.charAt(cursor) != '.') {
              if (sourceText.charAt(cursor) != ':') {
                break;
              }
            } else {
            }

            cursor--;

            while (cursor >= 0) {
              if (!b(sourceText.charAt(cursor))) {
                continue label150;
              }

              cursor--;
            }
          }

          if (cursor < 0) {
            return cursor + 1;
          }

          if (sourceText.charAt(cursor) != ')') {
            if (sourceText.charAt(cursor) != ']') {
              return cursor + 1;
            }
          } else {
          }
        }
      }
    }
  }

  private static int[] b(String sourceText, int operandStart) {
    int operandStartOffset;
    char var5;
    int cursor;
    label225:
    {
      int length = sourceText.length();
      cursor = operandStart;
      {
        while (true) {
          if (cursor < length) {
            if (a(sourceText.charAt(cursor))) {
              cursor++;

              continue;
            }

            break;
          }

          break;
        }

        operandStartOffset = cursor;
        {
          label201:
          while (true) {
            if (cursor >= length) {
              break;
            }

            label198:
            if (sourceText.charAt(cursor) != '-') {
              if (sourceText.charAt(cursor) == '~') {
                if (cursor + 1 >= length) {
                  break label198;
                }

                if (sourceText.charAt(cursor + 1) != '=') {
                  break label198;
                }
              } else {
              }

              if (sourceText.charAt(cursor) != '#') {
                break;
              }
            } else {
            }

            cursor++;

            while (cursor < length) {
              if (!a(sourceText.charAt(cursor))) {
                continue label201;
              }

              cursor++;
            }
          }

          if (cursor < length) {
            if (sourceText.charAt(cursor) == 'n') {
              if (sourceText.regionMatches(cursor, new String("not "), 0, 4)) {
                cursor += 4;

                while (true) {
                  if (cursor < length) {
                    if (a(sourceText.charAt(cursor))) {
                      cursor++;

                      continue;
                    }

                    break;
                  }

                  break;
                }
              } else {
              }
            } else {
            }
          } else {
          }

          if (cursor >= length) {
            return new int[] {operandStartOffset, cursor};
          }

          var5 = sourceText.charAt(cursor);
          if (var5 == '(') {
            cursor = b(sourceText, cursor, '(', ')');
            cursor++;

            return new int[] {operandStartOffset, cursor};
          }

          if (var5 == '"') {
            break label225;
          }

          if (var5 == '\'') {
            break label225;
          }

          if (!b(var5)) {
            if (!Character.isDigit(var5)) {
              return new int[] {operandStartOffset, cursor};
            }
          } else {
          }

          while (true) {
            if (cursor < length) {
              if (b(sourceText.charAt(cursor))) {
                cursor++;

                continue;
              }

              break;
            }

            break;
          }

          while (cursor < length) {
            label221:
            {
              char character = sourceText.charAt(cursor);
              if (character != '.') {
                if (character != ':') {
                  if (character == '[') {
                    cursor = b(sourceText, cursor, '[', ']');
                    cursor++;
                  } else {
                    if (character != '(') {
                      return new int[] {operandStartOffset, cursor};
                    }

                    cursor = b(sourceText, cursor, '(', ')');
                    cursor++;
                  }
                  break label221;
                }
              } else {
              }

              cursor++;

              while (true) {
                if (cursor >= length) {
                  break;
                }

                if (!b(sourceText.charAt(cursor))) {
                  break;
                }

                cursor++;
              }
            }
          }

          return new int[] {operandStartOffset, cursor};
        }
      }
    }

    cursor = a(sourceText, cursor, var5);

    return new int[] {operandStartOffset, cursor};
  }

  private static boolean a(char whitespaceCandidate) {
    return whitespaceCandidate == ' '
        || whitespaceCandidate == '\t'
        || whitespaceCandidate == '\n'
        || whitespaceCandidate == '\r';
  }

  private static boolean b(char identifierCharacter) {
    return identifierCharacter >= 'a' && identifierCharacter <= 'z'
        || identifierCharacter >= 'A' && identifierCharacter <= 'Z'
        || identifierCharacter >= '0' && identifierCharacter <= '9'
        || identifierCharacter == '_';
  }

  private static int a(
      String sourceText, int cursor, char openingDelimiter, char closingDelimiter) {
    int depth = 0;
    {
      while (true) {
        if (cursor < 0) {
          return -1;
        }

        char character = sourceText.charAt(cursor);
        if (character == closingDelimiter) {
          depth++;
        } else {
          if (character == openingDelimiter) {
            if (--depth == 0) {
              return cursor;
            }
          } else {
            label60:
            {
              if (character != '"') {
                if (character != '\'') {
                  break label60;
                }
              } else {
              }

              cursor = b(sourceText, cursor, character);
            }
          }
        }

        cursor--;
      }
    }
  }

  private static int b(
      String sourceText, int cursor, char openingDelimiter, char closingDelimiter) {
    int depth = 0;
    int length = sourceText.length();

    while (cursor < length) {
      char character = sourceText.charAt(cursor);
      if (character != '"') {
        if (character != '\'') {
          if (character == openingDelimiter) {
            depth++;
          } else {
            if (character == closingDelimiter) {
              if (--depth == 0) {
                return cursor;
              }
            } else {
            }
          }

          cursor++;

          continue;
        }
      } else {
      }

      cursor = a(sourceText, cursor, character);
    }

    return length - 1;
  }

  private static int a(String sourceText, int cursor, char quote) {
    int length = sourceText.length();
    cursor++;

    while (cursor < length) {
      char character = sourceText.charAt(cursor);
      if (character == '\\') {
        cursor += 2;
      } else {
        if (character == quote) {
          return cursor;
        }

        cursor++;
      }
    }

    return length - 1;
  }

  private static int b(String sourceText, int cursor, char quote) {
    while (cursor >= 0) {
      char character = sourceText.charAt(cursor);
      if (character == '\\') {
        cursor--;
      } else {
        if (character == quote) {
          return cursor;
        }

        cursor--;
      }
    }

    return 0;
  }

  private static int a(String sourceText, int cursor, int equalsCount) {
    int length = sourceText.length();
    int contentStart = cursor;
    if (contentStart < length) {
      if (sourceText.charAt(contentStart) == '[') {
        contentStart++;
      } else {
      }
    } else {
    }

    String closingDelimiter = new String("]");
    int var6 = 0;
    {
      while (true) {
        if (var6 >= equalsCount) {
          closingDelimiter = closingDelimiter + new String("]");
          var6 = sourceText.indexOf(closingDelimiter, contentStart);
          if (var6 < 0) {
            return length;
          }

          return var6 + closingDelimiter.length() - 1;
        }

        closingDelimiter = closingDelimiter + new String("=");
        var6++;
      }
    }
  }
}
