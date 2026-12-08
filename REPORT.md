# 《World of Zuul》样例工程分析、重构与功能扩充报告

> 课程：软件工程实践一（个人软件过程）
> 学号 / 姓名：1024005147 / 郭昊
> 仓库地址：https://github.com/GUOPANG-hao/world-of-zuul-1-template
> 完成时间：2026 年 12 月

## 一、任务与完成情况概览

本次实践以 `world-of-zuul-1-template` 样例工程为对象，按课程要求完成四件事：读懂并标注样例代码、用 UML 描述工程结构、改进设计缺陷、扩充游戏功能并编写单元测试。完成情况如下。

- 代码标注：19 个业务类全部按 javadoc 规范标注，类、方法、参数、返回值、关键语句层次均有说明，注释与代码行数比约 47%。
- 结构描述：用 mermaid 类图给出包内 19 个类及其关系，并配合文字说明运行时对象图与一次命令的调用链。
- 设计改进：把 `Game.processCommand()` 中的 if-else 命令分派改写为命令模式，新增 `CommandHandler` 接口、`CommandRegistry` 注册表和 9 个命令处理类，主控方法不再随命令数量增长。
- 功能扩充：实现四项功能——房间存放物件与 `look`、独立 `Player` 类与 `take`/`drop`/`items` 及负重上限、`back` 逐层回退、魔法饼干与 `eat` 提升负重。
- 单元测试：14 个测试类、71 个测试用例，`mvn test` 全部通过，覆盖物件、房间、玩家、解析器、注册表与 9 个命令处理类。

代码规模：业务代码 19 个文件、1471 行；测试代码 14 个文件、1012 行。

## 二、样例工程结构分析

### 2.1 原始工程的类组成

样例工程只有一个包 `cn.edu.whut.sept.zuul`，包含 6 个类，职责如下。

- `Main`：程序入口，创建 `Game` 并调用 `play()`。
- `Game`：既是“世界构建者”，又是“命令分派者”，还是“状态持有者”，同时承担了创建房间、解析输入、执行命令三件事。
- `Room`：房间，只保存描述字符串和“方向 → 房间”的出口映射。
- `Command`：命令数据对象，保存命令字与第二参数。
- `CommandWords`：用静态数组保存 `go`、`quit`、`help` 三个合法命令字。
- `Parser`：用 `Scanner` 读取标准输入，切词并校验命令字。

### 2.2 扩充后的 UML 类图

```mermaid
classDiagram
    class Main {
        +main(String[] args)
    }

    class Game {
        -Map~String,Room~ rooms
        -CommandRegistry registry
        -Deque~Room~ history
        -Parser parser
        -Player player
        +play()
        +getPlayer() Player
        +getCurrentRoom() Room
        +getRoom(String) Room
        ~moveTo(Room)
        ~goBack() boolean
        ~printHelp()
        -createRooms()
        -registerCommands()
        -processCommand(Command) boolean
    }

    class Player {
        -String name
        -Room currentRoom
        -List~Item~ items
        -double maxWeight
        +canCarry(Item) boolean
        +takeItem(Item) boolean
        +findItem(String) Item
        +dropItem(String) Item
        +dropAllItems() List~Item~
        +increaseMaxWeight(double)
        +getTotalWeight() double
    }

    class Room {
        -String description
        -Map~String,Room~ exits
        -List~Item~ items
        +setExit(String, Room)
        +getExit(String) Room
        +addItem(Item)
        +findItem(String) Item
        +removeItem(String) Item
        +getLongDescription() String
        +getTotalWeight() double
    }

    class Item {
        -String name
        -String description
        -double weight
        -boolean magic
        +createMagicCookie() Item
        +getInfo() String
    }

    class Command {
        -String commandWord
        -String secondWord
        +isUnknown() boolean
        +hasSecondWord() boolean
    }

    class CommandWords {
        -Set~String~ validCommands
        +add(String)
        +isCommand(String) boolean
        +showAll()
    }

    class CommandRegistry {
        -Map~String,CommandHandler~ handlers
        -CommandWords commandWords
        +register(String, CommandHandler)
        +getHandler(String) CommandHandler
    }

    class Parser {
        -CommandWords commands
        +getCommand() Command
        +parseLine(String) Command
    }

    class CommandHandler {
        <<interface>>
        +execute(Game, Command) boolean
    }

    class HelpCommand
    class GoCommand
    class LookCommand
    class BackCommand
    class TakeCommand
    class DropCommand
    class ItemsCommand
    class EatCommand
    class QuitCommand

    Main --> Game : 创建并启动
    Game *-- Parser
    Game *-- CommandRegistry
    Game *-- Player
    Game o-- "1..5" Room : 组成迷宫
    Player --> Room : 当前所在
    Player o-- "0..*" Item : 随身携带
    Room o-- "0..*" Item : 房间内放置
    Room --> Room : 出口相邻
    Parser --> CommandWords : 校验命令字
    Parser ..> Command : 创建
    CommandRegistry o-- CommandWords : 单一数据源
    CommandRegistry o-- "9" CommandHandler : 登记
    CommandHandler <|.. HelpCommand
    CommandHandler <|.. GoCommand
    CommandHandler <|.. LookCommand
    CommandHandler <|.. BackCommand
    CommandHandler <|.. TakeCommand
    CommandHandler <|.. DropCommand
    CommandHandler <|.. ItemsCommand
    CommandHandler <|.. EatCommand
    CommandHandler <|.. QuitCommand
    GoCommand ..> Game : moveTo()
    BackCommand ..> Game : goBack()
```

### 2.3 运行时对象图与一次命令的调用链

`Game` 是唯一的中枢对象，它持有 `Player`（内含当前房间与背包）、5 个 `Room`（通过出口互相引用，构成有向图）、`CommandRegistry`（内含 9 个命令处理对象）与 `Parser`。房间对象之间互相引用，形成的是图而不是树，因此 `back` 命令不能用“亲子关系”实现，必须借助额外的历史栈。

以玩家输入 `go east` 为例，调用链为：

1. `Parser.getCommand()` 打印提示符、读取一行、调用 `parseLine()` 切词并校验 `go` 是否为合法命令字，返回 `Command("go", "east")`。
2. `Game.processCommand()` 判断命令不是未知命令，向 `CommandRegistry` 取命令字对应的处理对象。
3. `GoCommand.execute()` 校验参数、向当前房间查询 `east` 出口。
4. 出口存在时调用 `Game.moveTo()`：把当前房间压入历史栈，切换玩家所在房间，打印新房间描述。

### 2.4 原始工程中发现的问题

阅读样例代码后整理了 8 处可以改进的地方，前四项在本次实践中已修正，后四项列在第八章作为后续方向。

1. **命令分派用 if-else 链**：`processCommand()` 每加一个命令就要加一个分支，违反开闭原则，方法会持续膨胀；命令的执行逻辑、状态修改、终端输出全部混在一个类里。
2. **`Game` 职责过重**：既创建世界、又解析输入、又执行命令、又保存状态，属于典型的“上帝类”，任何一处改动都要动这个类。
3. **没有玩家的抽象**：玩家位置用 `Game.currentRoom` 一个字段表示，无法承载背包、负重上限等属性，`take`、`drop` 这类需求无处安放。
4. **房间不能放东西**：`Room` 只有出口，没有物件容器，需求中的“一个房间可以存放任意数量的物件”无从实现。
5. **命令字有两处数据源**：`CommandWords` 的静态数组与 `Game` 中的 if 分支分别维护“有哪些命令”，容易漏改。
6. **`Parser` 不可测试**：构造函数直接绑定 `System.in`，且解析与读取混在一个方法里，单元测试无法在不模拟标准输入的情况下验证切词逻辑。
7. **输出顺序不稳定**：出口用 `HashMap` 保存，`Exits:` 的顺序在一次运行内固定但不由代码控制，同一房间可能打印出不同顺序。
8. **缺少单元测试与构建配置**：仓库只有裸 `src` 目录、没有构建脚本，改动代码后无法自动回归。

## 三、代码标注与编码规范

### 3.1 标注的层次

按 javadoc 规范，注释覆盖四个层次：

- 类层次：说明该类的职责、它维护的状态、与其他类的协作方式，例如 `Game` 的类注释按“构建世界、注册命令、维护状态”三方面分条描述。
- 方法层次：说明做什么、前置条件、副作用，`@param`、`@return` 与异常说明齐全；对 `goBack()` 这类有返回语义的方法，明确写出“起点无历史时返回 false”。
- 字段层次：对 `history`、`HISTORY_LIMIT` 等非直观字段单独注释，说明其数据结构选择与容量上限的原因。
- 语句层次：仅对“为什么这样做”的代码加行内说明，例如魔法饼干吃掉后为何先 `dropItem` 再 `increaseMaxWeight`。

### 3.2 编码规范要点

命名、格式、注释、异常与提交信息的具体约定写在 `docs/编码规范.md` 中，核心几条如下。

- 类名大驼峰、方法与变量小驼峰、常量全大写下划线分隔；包名全小写。
- 一个类一个文件，只暴露必要的方法；集合类字段与返回值使用 `final` 与不可修改视图，防止外部绕过规则直接改状态。
- 缩进 4 空格，左大括号不换行（与样例工程风格一致），单行不超过 120 字符。
- 所有对外方法必须有 javadoc；不为显而易见的代码写重复注释。
- 参数非法时抛 `IllegalArgumentException` 并给出可读消息，例如负重上限为负、物件名为空。
- 提交信息采用 `类型: 说明` 的格式（`feat`、`fix`、`refactor`、`test`、`docs`、`chore`）。

### 3.3 规范检查手段

- 编译期检查：全部代码以 `javac -Xlint:all` 编译，当前零警告，说明没有未使用的导入、序列化、废弃 API 等问题。
- 仓库保留了 `.github/workflows/linter.yml`（`github/super-linter`）。注意 fork 仓库的 Actions 默认关闭，需在仓库 `Actions` 页面手动启用后，推送到非 master 分支或发起 PR 才会自动检查风格；本次以本地 `javac -Xlint:all` 零告警作为主要依据。
- 格式化与导入顺序由 IDE 统一，避免出现整文件重排导致的无效 diff。

## 四、设计改进：用命令模式替换 if-else 分派

### 4.1 问题分析

原始实现把“识别命令”和“执行命令”耦合在一个方法里：

```java
String commandWord = command.getCommandWord();
if (commandWord.equals("help")) {
    printHelp();
} else if (commandWord.equals("go")) {
    goRoom(command);
} else if (commandWord.equals("quit")) {
    wantToQuit = quit(command);
}
```

这段代码有三个问题。第一，新增命令必须修改这个方法，违反开闭原则，命令越多分支越长，本次扩充后命令从 3 个增加到 9 个，若继续用 if-else，该方法会有 9 个分支、约 30 行纯分派代码。第二，每个命令的执行逻辑分散在 `Game` 的私有方法里，命令之间共享 `Game` 的私有字段，任何命令都能改任何状态，职责边界模糊。第三，分派逻辑与终端输出耦合，无法脱离控制台测试单个命令。

### 4.2 解决思路

引入命令模式，把“一条命令”抽象成对象，并让命令字与处理对象通过注册表关联。

- 新增接口 `CommandHandler`，只有一个方法 `boolean execute(Game game, Command command)`，返回值表示是否结束游戏，这与原 `processCommand()` 的语义保持一致。
- 每个命令一个实现类：`HelpCommand`、`GoCommand`、`QuitCommand`、`LookCommand`、`BackCommand`、`TakeCommand`、`DropCommand`、`ItemsCommand`、`EatCommand`。类中只保留该命令自身的参数校验、提示输出和对外部状态的请求。
- 新增 `CommandRegistry`，内部用 `LinkedHashMap` 保存“命令字 → 处理对象”，同时把命令字追加到 `CommandWords`。这样“有哪些命令”只有一份数据源，帮助信息与解析校验自动同步。
- `Game` 只保留三件事：构建世界、注册命令、维护状态。状态变更收口为 `moveTo()`、`goBack()` 两个包级方法，命令类只能通过这些入口改状态，不能随意操作 `Player` 的字段。

重构后的分派代码只有三行核心逻辑：

```java
CommandHandler handler = registry.getHandler(command.getCommandWord());
if (handler == null) {
    System.out.println("I don't know what you mean...  Type 'help' to see the command words.");
    return false;
}
return handler.execute(this, command);
```

命令注册集中在 `registerCommands()` 一处：

```java
registry.register("look", new LookCommand());
registry.register("back", new BackCommand());
registry.register("take", new TakeCommand());
```

### 4.3 扩展成本对比

新增一个命令（例如“跳跃”）在重构前后的改动量对比：

- 重构前：在 `CommandWords` 静态数组加一项；在 `processCommand()` 加一个 `else if` 分支；在 `Game` 里加一个私有方法；若该方法还要改状态，继续往 `Game` 里加字段。
- 重构后：新建一个实现 `CommandHandler` 的类；在 `registerCommands()` 加一行注册。`processCommand()`、`Parser`、`CommandWords` 一行都不用改。

### 4.4 重构带来的其他收益

- `Parser` 拆出 `parseLine(String)`，切词与大小写归一等逻辑可以脱离标准输入测试，`ParserTest` 的 4 个用例即建立在此之上。
- `CommandWords` 从静态数组改为动态集合，并统一按小写保存，命令字匹配不再受输入大小写影响。
- `Room` 的出口改用 `LinkedHashMap`，`Exits:` 的输出顺序与代码中设置出口的顺序一致，便于测试断言与人工核对。
- `Command` 的字段改为 `final`，命令对象一经创建不可变，避免执行过程中被意外修改。

## 五、功能扩充

四项功能均在 `Game` 的场景中可用，并且都可以通过命令组合验证；下文每项给出需求、设计要点与验证方式。

### 5.1 房间存放物件与 look 命令

需求：一个房间可以存放任意数量的物件，每个物件有描述和重量，玩家可以随时查看房间信息与物件信息。

设计：新增 `Item` 类保存名称、描述、重量和魔法标记；`Room` 增加 `List<Item>` 容器，提供 `addItem`、`findItem`、`removeItem` 与 `getTotalWeight`。物件的名字统一存为小写，查找时忽略大小写，因此 `take MAP` 与 `take map` 等价。`Room.getLongDescription()` 的输出由“场景描述 + 出口 + 物件”三段组成，`look` 命令复用它，保证“进入房间”和“原地观察”看到的界面一致。

验证：在起点执行 `look`，可见 `Exits: east south west` 与 `Items: map stone`。

### 5.2 Player 类与 take / drop / items

需求：玩家拥有姓名与当前房间，可携带任意数量物件但总重量有上限；能拾取、丢弃（单件或全部）物件；超重时给出提示；能列出房间与背包的物件及重量。

设计：`Player` 保存姓名、当前房间、背包列表与负重上限，默认上限 `DEFAULT_MAX_WEIGHT = 10.0` 千克。规则的判断全部收敛到 `canCarry(Item)`：只要“已有总重 + 新物件重量 ≤ 上限”就允许携带，恰好等于上限也算可以，比较时使用 `1e-6` 容差吸收浮点累加误差。`takeItem`、`dropItem`、`dropAllItems` 负责状态变更，`getItemString()` 负责生成“明细 + 总重/上限”的展示文本。三个命令类只负责校验参数、调用 `Player` 的接口、打印提示，不重复实现重量规则。

验证：起点拾取 `stone`（15.0 千克）失败并提示当前负重与上限；拾取 `map` 成功后 `items` 显示 `map (0.2 kg)` 与 `total 0.2/10.0 kg`；`drop all` 后房间物件恢复为 `map stone`。

### 5.3 back 命令：逐层回退到起点

需求：`back` 把玩家带回上一个房间，重复使用可逐层回退，直到回到起点。

设计：由于房间之间是图结构（`outside`、`lab`、`office` 之间存在多条通路），不能靠“父房间指针”回退，因此在 `Game` 中维护一个双端队列 `history` 作为栈：`moveTo()` 每次进入新房间前把当前房间压栈，`goBack()` 弹出栈顶作为目标房间。历史长度上限 50，超过后丢弃最早记录，保证长时间游玩时内存有界。栈空时 `goBack()` 返回 `false`，命令类据此输出“已在起点”的提示。

验证：`go south`（lab）→ `go east`（office）→ `back` 回到 lab → `back` 回到 outside → 再次 `back` 提示已在起点。

### 5.4 魔法饼干与 eat 命令

需求：在某些房间放置魔法饼干，玩家找到并吃掉后负重能力提升。

设计：`Item` 增加 `magic` 标记，并提供工厂方法 `createMagicCookie()`；饼干放在地图最深处 `office`，玩家需要先走到 `south` 再 `east` 才能拿到，形成一条小型探索路径。`EatCommand` 的处理顺序是：查找背包物件 → 校验是否为魔法物件 → 从背包移除 → 调用 `Player.increaseMaxWeight(Item.MAGIC_COOKIE_BONUS)` 提升 5 千克。普通物件被 `eat` 时提示“不可食用”，物件不会消失。

验证：吃掉饼干后 `items` 显示 `total 0.0/15.0 kg`；此时再回起点拾取 15 千克的石头成功，负重恰好达到上限，说明上限提升与边界判断都正确。

## 六、单元测试

### 6.1 测试组织

测试代码放在与源码同名的包 `cn.edu.whut.sept.zuul` 下，便于访问包级方法（如 `Game.moveTo`）。共 14 个测试类、71 个用例，按被测对象分三类。

- 领域模型：`ItemTest`、`RoomTest`、`PlayerTest`。
- 解析与注册：`CommandTest`、`CommandWordsTest`（并入 `CommandRegistryTest`）、`ParserTest`、`CommandRegistryTest`。
- 命令与集成：`GoCommandTest`、`BackCommandTest`、`TakeCommandTest`、`DropCommandTest`、`EatCommandTest`、`InfoCommandTest`、`GameTest`。

命令类会直接向终端输出，测试用 `ConsoleCapture` 临时把 `System.out` 换成内存流，执行后断言提示文本，再恢复原始输出流，因此不需要修改业务代码就能测试交互。

### 6.2 重点用例

- 负重边界：物件重量恰好等于剩余容量时允许携带；超出 0.001 千克时拒绝，确认容差不会放宽判定。
- 上限提升：先断言 15 千克的石头不可携带，吃掉饼干后再断言可以携带，正反两面验证 `increaseMaxWeight` 的效果。
- 回退：单层回退、两层连续回退到起点、起点再次回退三条路径分别断言位置与提示。
- 状态一致性：拾取失败时房间与背包都不变；`drop all` 后背包清空且物件全部回到当前房间。
- 未知命令：`Parser` 对空串、纯空格、`null`、非法命令字四种输入都返回未知命令，且不改变玩家位置。

### 6.3 运行方式与结果

```
mvn clean test
```

执行结果为 71 个用例全部通过、0 失败、0 跳过，耗时约 0.1 秒。由于测试全部基于内存对象，不依赖标准输入与文件系统，可在任意机器上重复运行。

## 七、版本管理与个人软件过程

### 7.1 分支与提交策略

一开始没想到要开分支，所有改动都直接在 `master` 上提交，每次提交只改一件事，提交前跑一遍测试。做完主体功能之后才发现，仓库里只有一条直线，看不出“先要做什么、后来改了什么”，于是补了一个 `docs/process-docs` 分支：文档改动先提到这个分支上，再发起 Pull Request 合并回 `master`，合并时保留分支和 PR 记录。这次之后的做法是：小的改动直接提交，需要连着改几天的内容先开分支。

提交信息没有用严格的格式，基本都是“做了什么”的一句话，比如“加 Item 和 Player，房间也能放东西了”“补单元测试，71 个都跑过了”。好处是自己回头能看懂，坏处是不统一，同一件事有时写“加”、有时写“补”。

### 7.2 任务单与推进记录

课程说明里提到过程痕迹，就在仓库的 Issues 里按 README 的五项任务各建了一条，正文写清这条要做什么、做完对应哪些文件，做完之后补一句结论再关闭，这样“要做什么—做到哪一步—结论如何”在仓库里能查。五条议题是：

1. 任务1：阅读样例工程并绘制 UML 类图
2. 任务2：按 javadoc 规范标注全部源码
3. 任务3：改进命令分派设计，if-else 改为命令模式
4. 任务4：功能扩充（房间物件、Player、back、魔法饼干）
5. 任务5：编写单元测试并接入构建

### 7.3 提交历史

`master` 上的提交（不含 fork 时带过来的 3 条模板提交）按时间顺序如下。

1. `先把 maven 配起来`——加 `pom.xml` 与 `.gitignore`，把 `src`、`test` 定为源码与测试目录，接上 JUnit 5。
2. `课程要求和代码规范先记下来`——先把要做的事和写代码的规则落成文档。
3. `加 Item 和 Player，房间也能放东西了`——新增 `Item`、`Player`，改造 `Room`。
4. `processCommand 里 if else 太长，改成命令模式，顺便把几个命令补上`——新增 `CommandHandler`、`CommandRegistry` 与 9 个命令类。
5. `补单元测试，71 个都跑过了`——覆盖领域模型、解析、注册表与全部命令。
6. `报告写完了，过程记录也补上`——提交 `REPORT.md`，更新 `README.md` 与 `docs/`。
7. `脚本中文乱码，改成带 BOM 的才正常`——修 `scripts/*.ps1` 在 Windows PowerShell 5.1 下的乱码。
8. `报告里忘了写学号姓名，补一下`。
9. 文档提交（分支 `docs/process-docs` 上 4 条）——先写了需求、设计取舍、缺陷、测试几份文档，后来觉得太啰嗦，合并成一份 `docs/开发笔记.md`，README 的目录也跟着改。
10. `Merge pull request #6`——上面这些文档改动通过 PR 合并回 `master`。

### 7.4 质量与度量

- 每次提交前自检：编译通过、71 个用例通过、`javac -Xlint:all` 无新增告警。
- 过程数据：业务代码 19 个类 1471 行，测试代码 14 个类 1012 行，用例 71 个，开发期发现并修复缺陷 6 处。
- 过程记录：`docs/` 下留了编码规范、开发笔记与个人软件过程记录三份，分别对应“怎么写”“怎么想”“花了多少时间”三件事。


## 八、遗留问题与后续改进方向

- 游戏提示信息仍为英文，与样例工程保持一致；若要中文化，应把提示文本抽到资源文件，而不是散落在各个命令类里。
- 物件重量用 `double` 表示，累加时依赖容差比较；更严谨的做法是用整数克或 `BigDecimal`。
- 尚未实现“具有传输功能的房间”，实现时可在 `Room` 上增加传送标记，或在 `Game.moveTo()` 中判断目标房间是否为传送房间。
- 没有存档功能，游戏状态只存在内存中；后续可把 `Player` 与房间物件序列化为 JSON 持久化。
- 命令参数只支持“命令字 + 一个参数”，`eat magic cookie` 这类多词参数无法表达，需要在 `Parser` 中引入参数列表。
- 尚未接入图形界面与网络多人模式，这两项属于课程提示中的高阶扩展，留待软件工程实践二的小组项目。
