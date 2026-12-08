# 变更日志

记录面向使用者的变更，版本号按语义化版本管理。时间以提交日期为准。

## [2.1.0] 2026-12-08

### 新增

- 过程文档四份：需求与任务清单、设计决策记录、缺陷与修复记录、测试记录。
- 仓库 Issue 作为任务单，覆盖 README 五项任务，完成后逐条关闭。
- README 增加“过程文档”索引。

### 变更

- 修正 `REPORT.md` 与 `docs/个人软件过程记录.md` 中的提交清单，改为与真实提交历史一致，并补充分支与合并说明。

## [2.0.0] 2026-12-08

### 新增

- `Item` 类：名称、描述、重量、魔法标记；`Room` 支持任意数量物件与总重统计。
- `Player` 类：姓名、当前房间、背包、负重上限；`take`、`drop`（含 `drop all`）、`items` 命令。
- `back` 命令：基于双端队列历史栈实现逐层回退，容量上限 50。
- 魔法饼干与 `eat` 命令：吃掉后负重上限 +5kg。
- `CommandHandler` 接口与 `CommandRegistry` 注册表，替换 `processCommand()` 中的 if-else 分派。
- 14 个测试类、71 个单元测试用例；`pom.xml`（JUnit 5 + surefire）与免 Maven 脚本 `scripts/test.ps1`、`scripts/run.ps1`。
- 文档：`REPORT.md`、`docs/编码规范.md`、`docs/个人软件过程记录.md`、`docs/课程任务要求.md`、`docs/提交指南.md`。

### 变更

- `Room` 的出口由 `HashMap` 改为 `LinkedHashMap`，输出顺序稳定。
- `Parser` 拆出 `parseLine(String)`，解析逻辑可独立测试。
- `CommandWords` 由静态数组改为动态集合，命令字统一小写比较。
- `Command` 字段改为 `final`，命令对象不可变。

### 修复

- 修正命令字大小写不一致、负重边界误判、`drop all` 重量重复统计、输出顺序不稳定、解析不可测试、集合对外可变六处缺陷，详见 `docs/缺陷与修复记录.md`。

## [1.0.0] 初始模板

### 说明

- 样例工程原始版本，包含 `Main`、`Game`、`Room`、`Command`、`CommandWords`、`Parser` 六个类，支持 `go`、`help`、`quit` 三条命令。
