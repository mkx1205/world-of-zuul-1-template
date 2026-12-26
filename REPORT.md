# 软件工程实践一报告

## 1. 开发环境

- 开发语言：Java
- JDK：17
- 开发工具：IntelliJ IDEA
- 版本管理：Git、GitHub
- 个人仓库：https://github.com/mkx1205/world-of-zuul-1-template

## 2. 原始工程运行记录

通过运行 Main 类的 main 方法启动游戏。

首次运行日期：2026.12.15

### 手动检查结果

| 输入 | 实际结果 | 是否符合预期 |
| --- | --- | --- |
| help | 显示帮助信息及 go、quit、help 命令 | 是 |
| go | 提示 Go where? | 是 |
| go north | 提示 There is no door!，仍在大学入口 | 是 |
| go east | 进入 lecture theater，显示 west 出口 | 是 |
| go west | 返回大学入口 | 是 |
| hello | 提示 I don't know what you mean... | 是 |
| quit | 显示告别信息，进程退出代码为 0 | 是 |

本次检查验证了原程序的帮助、移动、错误输入处理和退出功能。
这些检查属于原始工程的手动功能检查，扩充功能的单元测试见第 5 部分。

## 3. 原始工程结构分析

### 3.1 启动与主控流程

程序入口为 Main.main()。该方法创建 Game 对象，再调用 play() 启动游戏。

Game 的构造方法调用 createRooms()，创建并连接 outside、theater、
pub、lab、office 五个房间，将 outside 设为起点，并创建 Parser 对象。

play() 首先输出欢迎信息，随后循环读取和处理命令。
Parser.getCommand() 获取命令，processCommand() 根据命令调用对应方法。
当命令处理结果为 true 时，循环结束。

### 3.2 移动逻辑

goRoom() 首先检查是否提供了方向参数。
如果没有方向，则输出 Go where?。
如果指定方向没有出口，则输出 There is no door!，当前位置不变。
如果出口存在，则更新 currentRoom，并显示新房间信息。

### 3.3 初步发现的改进点

1. processCommand() 使用 if / else if 分派命令，
   新增命令需要修改该方法，可考虑改进命令分派结构。
2. quit() 的注释与实现不一致：
   带参数时只输出 Quit what? 并继续游戏，没有进行退出确认。

### 3.4 房间与出口设计

Room 类保存房间描述 description，以及出口映射 exits。
exits 使用 HashMap<String, Room>，以方向字符串为键，
以相邻房间对象为值。

setExit() 用于设置指定方向的出口；
getExit() 用于查询相邻房间，没有对应出口时返回 null。

出口连接是单向的，双向通行需要分别设置两个房间的出口。

getLongDescription() 将房间描述与出口信息组合后返回，
Game 可以直接使用该结果显示当前位置。
出口表是私有字段，其他类通过方法访问，体现了封装。

HashMap 不保证遍历顺序，因此出口显示顺序不应作为测试通过的条件。

### 3.5 输入解析与命令识别

Parser 使用 Scanner 读取控制台输入，再按空白拆分，
最多提取命令词和一个参数。

CommandWords 维护 go、quit、help 三个有效命令，
通过 isCommand() 判断输入是否合法，并通过 showAll() 输出命令列表。

合法输入被封装为 Command 对象。
如果命令无法识别，Parser 将 Command 的命令词设为 null，
Game 通过 Command.isUnknown() 判断并输出提示。

当前命令识别区分大小写，第三个及之后的词会被忽略。

### 3.6 原始工程类图

```mermaid
classDiagram
    Main ..> Game : 创建并启动
    Game --> Parser : 持有
    Game --> Room : 保存当前位置
    Game ..> Command : 处理
    Parser --> CommandWords : 持有
    Parser ..> Command : 创建
    Room --> "0..*" Room : 出口连接
```

Main 是程序入口；Game 负责初始化和游戏主循环；
Parser 读取并解析输入；CommandWords 管理有效命令；
Command 保存命令词和参数；Room 保存房间描述及出口关系。

### 改进后的工程类图

```mermaid
classDiagram
    class CommandHandler {
        <<interface>>
        +execute(Command command) boolean
    }

    Main ..> Game : 创建并启动
    Game --> Parser : 持有
    Game --> Player : 管理玩家
    Game --> "0..*" Room : 保存位置历史
    Game --> "0..*" CommandHandler : 注册并调用
    Game ..> Command : 分派
    Parser --> CommandWords : 持有
    Parser ..> Command : 创建
    Player --> Room : 当前位置
    Player --> "0..*" Item : 背包物品
    Room --> "0..*" Room : 出口连接
    Room --> "0..*" Item : 房间物品
```

与原结构相比：
- 新增 Item，单独描述物品。
- 新增 Player，统一保存玩家位置、背包和负重上限。
- Game 使用栈结构保存移动历史，支持连续回退。
- 新增 CommandHandler 接口，通过注册表分派命令。
- 注册表中的命令词传入解析器，用于命令识别和帮助列表输出。

## 4. 设计改进与功能扩充

### 房间物品与 look 命令

新增 Item 类，保存物品名称、描述及以克为单位的重量。
重量允许为零，负重量会被拒绝。

Room 使用独立的 List<Item> 保存各房间的物品，
通过 addItem() 添加物品，通过 getItemString() 生成物品信息。
完整房间描述包含位置、出口和物品列表，空房间显示 Items: none。

新增 look 命令，用于查看当前房间，当前位置保持不变。
look 不接受第二个词，带参数时输出提示。

初始物品包括大学入口的 map、key，以及实验室的 book。

### 连续回退 back 命令

使用 Deque<Room> 和 ArrayDeque 保存移动历史。
成功移动前将原房间压入栈顶，失败移动不记录历史。

back 命令弹出最近的历史房间并更新当前位置，
连续执行可沿实际移动路线返回起点。
回退操作本身不向历史中添加记录。

没有历史或命令带有参数时，输出提示，
当前位置和历史保持不变。

为便于同包测试执行命令，processCommand() 改为包级访问，
并增加包级的 getCurrentRoom() 查询方法。

### 玩家与背包系统

新增 Player 类，统一管理玩家姓名、当前位置、背包和负重上限。
当前位置从 Game 迁移到 Player，Game 继续维护移动历史。

初始负重上限为 600 克，允许恰好达到上限，超过上限则拒绝拾取。
背包按物品实际重量计算当前负重，拒绝重复加入同一个物品对象。

新增命令：
- take 名称：拾取当前房间的指定物品。
- drop 名称：将背包中的指定物品放入当前房间。
- items：显示房间物品及总重量、背包物品及负重信息。

拾取时先检查背包是否接收成功，再从房间移除物品，
确保超重时物品仍留在原房间。
当前支持逐个丢弃物品，尚未实现批量丢弃和魔法饼干功能。

### 命令分派结构改进

原 processCommand() 使用连续的 if / else if 分派命令，
每新增一个命令都需要修改该方法。

新增 CommandHandler 函数式接口，统一约定：
执行命令后，返回 true 表示结束游戏，false 表示继续。

Game 使用 LinkedHashMap 保存命令词与处理器的对应关系，
在 registerCommands() 中通过 Lambda 表达式或方法引用注册行为。
processCommand() 只负责查找处理器、处理未知命令及调用处理器。

注册完成后，Game 将注册表的命令词传给 Parser，
再由 Parser 创建 CommandWords。
命令识别和帮助列表都使用注册信息，不再单独维护静态命令数组。

新增命令仍需实现并注册处理逻辑，但无需修改分派方法。
当前处理方法仍位于 Game，后续可按复杂程度进一步拆分。

重构后 Maven 全部 25 个测试通过。
手动检查确认帮助列表包含全部 8 个命令，
look、未知命令提示和 quit 行为正常。

## 5. 单元测试

### 第一项扩充的验证

使用 Maven 管理构建和 JUnit 5 测试依赖。
生产代码位于 src，测试代码位于 test。

- ItemTest：3 个测试通过，覆盖属性保存、零重量和负重量。
- RoomTest：5 个测试通过，覆盖空房间、多个物品、
  房间物品隔离、完整描述和拒绝 null 物品。

手动检查通过：帮助列表显示 look，查看物品和空房间正常，
look 带参数时提示错误，移动后物品信息正确，quit 正常退出。

当前单元测试覆盖物品和房间行为，look 命令交互由手动检查覆盖。

### 回退功能验证

GameBackTest 的 4 个测试全部通过，覆盖：

1. 起点无历史时，回退不改变位置。
2. 失败移动不创建历史记录。
3. 连续回退按路线返回，历史耗尽后位置不变。
4. 带参数的 back 不改变位置，也不消耗历史。

手动检查结果与上述规则一致，quit 正常退出。

### 背包功能与回归测试

新增 PlayerTest，共 8 个测试，检查空背包、负重边界、
超重拒绝、重复添加、移除释放容量、缺失物品、null 和零容量。

新增 GameInventoryTest，共 5 个测试，检查拾取与丢弃的物品转移、
超重时状态保持、恰好达到上限、重复拾取及无效命令。

通过 Maven 生命周期 test 统一执行全部测试：
Tests run: 25, Failures: 0, Errors: 0, Skipped: 0。
构建结果为 BUILD SUCCESS。

手动检查确认：携带地图和钥匙时无法再拾取书；
丢弃钥匙后可以拾取书，背包重量为 600 克，
房间内保留 50 克的钥匙。

## 6. 个人过程记录与总结

### 开发阶段与版本记录

| 提交编号 | 阶段成果 |
| --- | --- |
| e1d562e | 原工程运行记录、结构分析与初始类图 |
| a371616 | 完善 Javadoc，修正退出命令注释 |
| 5c9e1c3 | 房间物品与 look 命令、Maven 配置及测试 |
| 5da6a0e | 连续 back 回退及边界测试 |
| b1675c8 | 玩家背包、负重限制及物品转移测试 |
| 5349298 | 命令注册表重构，统一命令识别与帮助列表 |

### 遇到的问题及处理

| 问题 | 原因或表现 | 处理方式 |
| --- | --- | --- |
| 无法创建 Git 提交 | 未配置提交者姓名和邮箱 | 为当前仓库配置 user.name 和 user.email |
| 推送连接中断 | Git 提示 Connection was reset | 重新推送后成功 |
| Maven 配置提示 test 无法解析 | 配置中的测试目录尚未创建 | 创建 test 并重新加载 Maven |
| Main 无法直接启动 | 旧运行配置未关联正确模块 | 检查模块配置，从 Main.main() 重新创建运行配置 |

### 验证与改进方式

先运行原程序并记录基本行为，再逐项增加功能。
每项扩充通过手动检查和相关单元测试后提交、推送。

将当前位置迁移到 Player 后，重新运行回退测试；
重构命令分派后，重新执行全部 25 个测试，
并手动检查帮助、查看、未知命令和退出行为。

### 学习总结

本次实践中，我觉得较难理解的是命令注册表与 Lambda 表达式的配合。
通过对照重构前后的代码，我理解了注册表保存的是“命令词与处理行为”
的对应关系：程序收到命令后，先查找处理器，再执行对应逻辑，
因此不必继续增加 if / else if 分支。

测试帮助我确认了负重恰好达到上限时可以拾取、超重时物品不会丢失，
以及连续回退和无效命令不会错误地改变状态。迁移玩家位置和重构命令
分派后，重新运行已有测试，也为判断原有功能是否受到影响提供了依据。

下次开发前，我会先拆分任务并明确验收条件，记录预计耗时、实际耗时
和中断情况。调试时先确定复现步骤，再检查相关状态，每次集中修改
一个问题，并在验证后及时提交，使开发过程更容易追踪。
