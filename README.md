# XL-LUA 反编译工具

XL-LUA 是一个 Java 命令行工具 可将 Lua 5.0–5.3 字节码反编译为 Lua 源码 也可输出逐条指令的反汇编文本 它还支持 GGLua 的 `0x52` 变体 反编译能读取多个版本 但回装和补丁使用的是 Lua 5.2 写入器 并非按输入版本原样写回 

<p align="center">
  <img src="https://img.shields.io/badge/XL--LUA-v1.0-27272a?style=for-the-badge&labelColor=09090b" alt="XL-LUA v1.0" />
  <img src="https://img.shields.io/badge/Java-8-3f3f46?style=for-the-badge&logo=openjdk&logoColor=ffffff&labelColor=09090b" alt="Java 8 字节码目标" />
  <img src="https://img.shields.io/badge/Gradle-8.14.7-52525b?style=for-the-badge&logo=gradle&logoColor=ffffff&labelColor=09090b" alt="Gradle Wrapper 8.14.7" />
</p>

<p align="center">
  <img src="assets/divider.svg" alt="" width="720" />
</p>

<p align="center">
  <img src="assets/jak.jpg" alt="jak" height="150" />
  <img src="assets/hack.jpg" alt="hack" height="150" />
  <img src="assets/deobf2.png" alt="deobf2" height="150" />
  <img src="assets/deobf.jpg" alt="deobf" height="150" />
</p>

<p align="center">
  <img src="assets/divider.svg" alt="" width="720" />
</p>

## 从源码构建

在项目根目录打开 PowerShell 使用 JDK 21 运行仓库自带的 Gradle Wrapper 项目以 Java 8 为编译目标 无需单独安装 Gradle 

```powershell
.\gradlew.bat jar
$jar = '.\build\libs\xl-lua-rebuilt.jar'
java -jar $jar --help
```

构建产物位于当前项目的 `build/libs/` 目录 根目录的 `XL-LUA反编译工具.jar` 是随仓库附带的文件 不会被构建覆盖 以下命令均使用上面构建的 `$jar`；不带参数运行 `java -jar $jar` 可打开交互菜单 

## 用仓库样例验证反编译

[`closure.lua`](src/test/fixtures/closure.lua) 是源码 不是字节码 下面假设 `luac` 和 `lua` 是 PATH 中的 Lua 5.2 编译器和解释器；已有 `.luac` 文件时 可以跳过编译 直接交给 JAR 

```powershell
New-Item -ItemType Directory -Force .\build\examples | Out-Null
luac -o .\build\examples\closure.luac .\src\test\fixtures\closure.lua
java -jar $jar .\build\examples\closure.luac
lua .\build\examples\closure_decompiled.lua
```

最后一行应输出 `42` 要查看同一文件的指令 运行 `java -jar $jar --disassemble .\build\examples\closure.luac` 结果在 `.\build\examples\closure_disasm.txt` 反编译和反汇编都默认将结果写在输入文件旁边 

---

# 评价 XL-LUA 反编译工具 最爱吹「全自动」、最爱让溜溜梅力大砖飞的套壳神器

> 本文风格仿写自 [评价 Forbric Mod Loader](https://cubk.cn/articles/evaluate-forbric)

XL-LUA 是一个声称「投喂即反编译：自动识别版本、自动适配头部、自动补全扩展指令、直接输出源码」的「全自动版 v1.0」Lua 字节码反编译工具 打开 CLI 一看 迎面而来的是极其亲切的 `[xl 反编译工具] 欢迎使用 QQ 群：461241583` 以及每次反编译、拆卸都要在输出文件第一行硬刻上去的墓志铭 `--XL反编译工具1.0` / `--XL拆卸工具1.0` 

听名字和宣传语 仿佛作者闭关十年手搓了一套横跨 Lua 5.0 到 5.3、能反编译能拆卸能重编译还能打字节码补丁的全能工具链 然而当你真正把源码拆开来看 就会发现这玩意儿本质上就是**拿开源老前辈 `unluac` 当底子 订阅了 Claude Max 之后开启 `/loop` 让溜溜梅力大砖飞迭迭代代 在凌晨三点半（`BUILD_TIMESTAMP = "2026-10-07 03:30"`）搓出来的赛博缝合怪** 本文将带你看看它到底是个什么东西 

首先这是一个正宗老狗屎 堪比我声称我统一了 `unluac`、`LuaDec`、`TDecompile`、`GameGuardian` 和 `luac` 编译器 再把反汇编和字节码补丁一并塞进去 制造了一个叫做 XL-LUA 的全自动反编译神器 然后这个神器有 `unluac` 的底层架构却抹掉了上游名字、有 `luac` 的外部进程依赖却不校验版本、有手搓中文展示文本解析器的十八层波动拳缩进却只认 Lua 5.2 写回 集成百家之短 去其精华 取其糟粕 

---

## 一、底层到底是什么：unluac 的狗屎套壳

从 `src/main/java/xl/` 的包结构一眼就能看穿它的骨相：

- `xl/bytecode/`（63 个类）：`Lua50`、`Lua51`、`Lua52`、`Lua53`、`ChunkHeader`、`OpcodeTable`、`UpvalueReader`……
- `xl/decompile/`（76 个类）：`Decompiler`、`ControlFlowBlock`、`IfThenElseBlock`、`NumericForBlock`、`GenericForBlock`、`RepeatUntilBlock`、`WhileLoopBlock`、`BooleanIndicatorBlock`……

总共 167 个 Java 文件里 光 `bytecode` 和 `decompile` 就占了 139 个 架构、类划分、控制流块重建的套路与开源界的老前辈 **unluac** 如出一辙 作者显然是把 `unluac` 喂给大语言模型 然后对着溜溜梅许愿：「给我加上 GGLua 支持 再加个交互菜单 批量处理 拆卸 回装 源码重编译」 

本来基于 `unluac` 给 GGLua 生态做二次开发是件好事 但令人蒙古的是 整个 CLI 的欢迎语、帮助文档、输出文件头里连个 `unluac` 的影子都找不到 全篇都是「xl 反编译工具」「--XL反编译工具1.0」「投喂即反编译」 不知道的还真以为是溜溜梅消耗十亿代币凭空变出来的国产自研反编译引擎 

---

## 二、溜溜梅力大砖飞的典范：许愿很丰满 实现很骨感

说起 AI 开发大伙都在骂 说实话笔者没什么意见 但有一个严肃的问题：你的提示词工程和验收标准显然只停留在「能编译通过、简单样本不报错」的水平 拆开 `CliApplication` 吹得天花乱坠的四大模式一看 每一个都散发着浓浓的「溜溜梅为了交差 能糊弄就糊弄」的味儿：

### 1. `--assemble`：听起来像自研编译器 其实是个 `luac` 外壳

帮助文档写得非常霸气：

```text
--assemble <源码.lua> [-o 输出]     # 源码重编译为 GGLua 字节码
```

听起来仿佛作者和溜溜梅联手写了一套 Lua 词法/语法分析器和字节码生成器 点开 `xl/assemble/LuaSourceAssembler.java` 一看 好家伙：

```java
candidates.add("luac");
candidates.add("luac5.2");
candidates.add("luac5.3");
...
ProcessBuilder processBuilder =
    new ProcessBuilder(compiler, "-o", tempFile.getAbsolutePath(), sourceFile.getAbsolutePath());
```

原来溜溜梅也知道自己手搓 Lua 编译器十万年之内都写不对 于是直接 `ProcessBuilder` 调系统 `PATH` 里的 `luac` / `luac5.2` / `luac5.3`（或者环境变量 `LUAC`） 编出临时 `.luac` 后再倒腾给 `Lua52ChunkWriter` 顺手拿 `BitwiseCompatibilityRewriter` 做点位运算语法重写 最抽象的是它压根不先跑一遍 `luac -v` 检查版本——如果你的系统 `PATH` 里默认 `luac` 是 Lua 5.4 那祝你好运 直接给你输出一堆在5个地质年代内都无法看懂的东西

### 2. `--rebuild` 与 `--patch`：名义上 5.0–5.3 实际上写死 5.2

虽然简介里写着「支持标准 Lua 5.0–5.3 与 GGLua 0x52 变体」 但无论是 `DisassemblyReassembler`（`--rebuild`）还是 `BytecodePatcher`（`--patch`） 底层写死的都是 `Lua52ChunkWriter` 也就是说 反编译能吃 5.0–5.3 全靠 `unluac` 老本 一旦轮到溜溜梅自己写回写逻辑 就只顾着围着 Lua 5.2 / GGLua 0x52 这一亩三分地打转 你拿个 5.1 或 5.3 的文件去回装、打补丁 就等着看它给你硬套 5.2 头部吧 

### 3. 零依赖的神秘执念：让溜溜梅手搓 JSON 解析器

为了做到「单 jar 走天下」 整个项目不引任何第三方库 于是为了解析 `--patch-spec spec.json` 溜溜梅直接在 `xl/patch/` 里手搓了一个 `JsonReader` 经典的 AI 写代码美学：能引入成熟库解决的问题 偏要烧点 token 现场发明一个轮子 

### 4. 原版 JAR 文件名和帮助示例对不上

仓库根目录摆着的成品叫 `XL-LUA反编译工具.jar` 而 `CliApplication.java` 帮助信息里印出来的却是 `java -jar xl-反编译工具.jar` 一个工具两个名字 主打一个随缘匹配 大概是不同轮次的对话里溜溜梅自己都记混了

![原版 JAR 文件名截图](assets/original-jar-filename.png)

> 免得有人说这名字是我自己改的 截图里的 `XL-LUA反编译工具.jar` 是 XL 自己在群里发的 文件名就是群里的原名
### 5. 把中文展示文本当序列化协议 顺手再叠十八层波动拳

最令人蒙古的还得看 `DisassemblyTextParser` 的反汇编解析逻辑：它没有正经设计哪怕一丁点儿结构化 IR 或者词法状态机 而是直接对着人眼看的中文展示文本 `--拆卸格式:`、`--头部:`、`--头部偏移:`、`--前缀:`、`=== 函数 #`、`常量表:`、`upvalue 表:`、`指令:`、`调试信息:`、`行号表:`、`局部变量:`、`upvalue名:` 一路 `startsWith` / `equals` 盲匹配到底 

更抽象的是这玩意儿连个状态机都懒得维护：遇到 `常量表:`、`upvalue 表:`、`指令:` 三个区块标题直接空转跳过 后面靠 `startsWith("[")` 再加一句 `contains("instack=")` 来硬猜这一行到底是常量表条目还是 upvalue 条目 只要你的 Lua 字符串常量里不小心带了个 `instack=` 恭喜你 直接被当成 upvalue 解析飞了 外加整段逻辑一层套一层叠出十几层 `if / else` 神秘缩进 屏幕不够宽都看不完最后那几个右大括号 堪称大语言模型在没写缩进规范时的行为艺术：

```java
} else {
  if (var2.startsWith(new String("--"))) {
  } else {
    if (var2.startsWith(new String("=== 函数 #"))) {
      this.b(var2);
    } else {
      if (var2.equals(new String("常量表:"))) {
      } else {
        if (var2.equals(new String("upvalue 表:"))) {
        } else {
          if (var2.equals(new String("指令:"))) {
          } else {
            if (var2.startsWith(new String("调试信息:"))) {
              this.e(var2);
            } else {
              if (var2.startsWith(new String("行号表:"))) {
                this.f(var2);
              } else {
                if (var2.startsWith(new String("局部变量:"))) {
                  this.g(var2);
                } else {
                  if (var2.startsWith(new String("upvalue名:"))) {
                    this.h(var2);
                  } else {
                    if (var2.startsWith(new String("["))) {
                      if (var2.contains(new String("instack="))) {
                        this.d(var2);
                      } else {
                        this.c(var2);
                      }
                    } else {
                      if (var2.startsWith(new String("0x"))) {
                        if (this.o != null) {
                          this.i(var2);

                          continue;
                        }
                      } else {
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}
```

没有对比就没有伤害 同样是反汇编组装器 来看看人家上游正版 `unluac` 官方的 [`Assembler.java`](https://github.com/viruscamp/unluac/blob/9c59af46483a932a47224bf2ac84ad8a63094da5/src/unluac/assemble/Assembler.java) 是怎么写的——正经的 `Tokenizer` + `Directive` 枚举 + 干净利落的 `switch` 分发 带重复指令校验和精确行号报错：

```java
public void processFunctionDirective(Assembler a, int line, Directive d) throws AssemblerException, IOException {
  switch(d) {
  case SOURCE:
    if(hasSource) throw new AssemblerException(line, "Duplicate .source directive");
    hasSource = true;
    source = a.getString();
    break;
  case LINEDEFINED:
    if(hasLineDefined) throw new AssemblerException(line, "Duplicate .linedefined directive");
    hasLineDefined = true;
    linedefined = a.getInteger();
    break;
  case MAXSTACKSIZE:
    if(hasMaxStackSize) throw new AssemblerException(line, "Duplicate .maxstacksize directive");
    hasMaxStackSize = true;
    maxStackSize = a.getInteger();
    break;
  case CONSTANT: {
    String name = a.getName();
    String value = a.getAny();
    ...
```

现成的教科书级参考实现就摆在上游仓库里 偏偏不用 非要让溜溜梅对着中文展示文本手搓十八层 `if / else` 属实是把「集成百家之短 去其精华 取其糟粕」贯彻到底了 

---

## 番外：正在和我汴京的作者

![汴京配图](assets/bianjing.png)

> 正在群里和我汴京的作者（配图是表情包）

被拆开看了个底朝天之后 作者本人的回应同样极具节目效果 堪称教科书级别的嘴硬三连：

<p align="center">
  <img src="assets/chat1.png" alt="挺好，但还不是完整 / 我随便搞的一个加密用的" />
</p>

<p align="center">
  <img src="assets/chat3.png" alt="没有还原局部变量名" />
</p>

令人蒙古的是 作者居然能一本正经地点评一句「挺好，但还不是完整」「没有还原局部变量名」 兄弟 Java 字节码只要没带 `LocalVariableTable` 或者过了一遍混淆 局部变量名在编译和混淆阶段就已经彻底蒸发了 字节码里压根不存在的东西 你是指望反编译开启赛博通灵术穿越回你硬盘里把局部变量名给你招魂回来吗

这里顺手贴一下官方文档：根据《Java 虚拟机规范》第 4.7.13 节 局部变量表（`LocalVariableTable`）属于 Class 文件中的可选属性 同时 Oracle 官方 `javac` 文档也明确指出 默认编译配置只生成行号和源文件信息 不生成局部变量调试信息 因此在缺少相关元数据的情况下 反编译器无法从字节码中准确恢复原始局部变量名称 只能通过人工命名、启发式分析或语义推断重新构建变量名称：

<p align="center">
  <img src="assets/jvms-lvt.png" alt="JVMS 4.7.13 LocalVariableTable" />
</p>

<p align="center">
  <img src="assets/javac-g.png" alt="Oracle javac -g 官方文档" />
</p>

更绷不住的是下面这句：

<p align="center">
  <img src="assets/chat2.png" alt="然后呢，也是AI神力" />
</p>

自己拿着 `unluac` 当底子让溜溜梅力大砖飞搓出十八层波动拳缩进 被人扒完底裤之后回手一句「然后呢，也是AI神力」 主打一个你用 AI 拆我、我用 AI 写你 大家都在赛博斗蛐蛐 谁也别说谁 


---

## 三、快速构建与运行

如果你确实需要拿这个狗屎干活（尤其是处理 GGLua 字节码） 以下是真正能跑通的姿势：

```bash
# 构建 jar（产物默认输出在 build/libs/xl-lua-rebuilt.jar）
./gradlew jar

# 反编译字节码
java -jar build/libs/xl-lua-rebuilt.jar input.luac

# 拆卸为指令级文本
java -jar build/libs/xl-lua-rebuilt.jar --disassemble input.luac

# 反汇编回装（仅限 Lua 5.2 / GGLua 0x52）
java -jar build/libs/xl-lua-rebuilt.jar --rebuild input_disasm.txt -o out.luac

# 字节码 JSON 补丁
java -jar build/libs/xl-lua-rebuilt.jar --patch input.luac --patch-spec spec.json
```
