# 软件工程实训任务一报告

## 一、项目简介

World of Zuul 是一个 Java 控制台文字冒险游戏。
玩家通过输入命令在房间之间移动，原版支持 go、help 和 quit 三个命令，扩展版增加 look 查看命令和 back 连续返回命令。

## 二、代码结构分析

| 类名 | 主要职责 |
|---|---|
| Main | 程序入口，创建并启动游戏 |
| Game | 初始化地图，控制游戏循环并处理命令 |
| Parser | 读取控制台输入并解析为命令对象 |
| CommandWords | 保存合法命令词，提供校验和列表输出 |
| Command | 保存命令词及可选的第二个词 |
| Room | 保存房间描述及各方向连接的相邻房间 |

### UML 类图

```mermaid
classDiagram
    Main ..> Game : 创建并启动
    Game --> Parser : 持有
    Game --> Room : 保存当前位置
    Game ..> Command : 处理
    Parser --> CommandWords : 校验命令词
    Parser ..> Command : 创建
    Room --> Room : 出口连接
```

### 程序执行流程

1. Main 创建 Game 对象并调用 play()。
2. Game 初始化房间、出口和解析器。
3. Parser 读取用户输入，生成 Command 对象。
4. Game 根据命令执行帮助、移动或退出操作。
5. 游戏循环运行，直到用户输入不带参数的 quit 命令。

## 三、原版运行验证

| 操作 | 实际结果 |
|---|---|
| help | 显示 go、quit、help |
| go south | 从大学入口进入实验室 |
| go east | 从实验室进入管理办公室 |
| go north | 办公室没有北侧出口，提示 There is no door! |
| go west，再输入 go north | 经实验室返回大学入口 |
| quit | 输出告别信息并退出 |

## 四、源码标注

参考 Game 类的 Javadoc 示例，为全部 6 个 Java 类补充中文注释，
说明类职责、字段含义、方法功能、参数、返回值及关键逻辑。
本阶段仅修改注释，没有改变程序逻辑。

## 五、设计改进与功能扩充

### 第一项：命令分派结构改进

原版 Game.processCommand() 使用 if/else 分派命令，每添加一个命令都需要修改该方法，还需同步维护合法命令数组。
本阶段引入 CommandHandler 函数式接口，由 CommandWords 使用 LinkedHashMap 保存命令词与处理对象。
Game.registerCommands() 集中注册 go、quit、help，通过 Lambda 表达式和方法引用绑定原有命令行为。
Parser 接收同一份 CommandWords，命令校验、帮助列表与执行共用注册表。
processCommand() 只调用注册表执行命令；未知命令输出提示并继续游戏。
新增命令时编写处理行为并注册即可，无需扩充 processCommand() 的条件分支。

本阶段属于结构改进，尚未新增游戏功能，不计入计划中的五项功能扩展。
在功能分支 refactor/command-dispatch 开发，验证完成后由本人提交并合并。

#### 本阶段类关系

```mermaid
classDiagram
    Main ..> Game : 创建
    Game --> Parser : 持有
    Game --> CommandWords : 注册并分派
    Parser --> CommandWords : 校验与帮助
    Parser ..> Command : 创建
    CommandWords --> CommandHandler : 保存并执行
    CommandHandler ..> Command : 接收参数
    Game --> Room : 当前房间
    Room --> Room : 出口连接
```

### 第二项：输入解析和结束处理改进

问题分析：Parser 原先直接调用 nextLine，输入源结束时会抛出 NoSuchElementException，游戏异常中止。
同时，go south extra 会被截断为 go south 并执行，隐藏了输入错误。每行创建的临时 Scanner 也未及时关闭。

修正方案：
- 读取前使用 hasNextLine 检查 EOF，结束时返回 null，Game 主循环识别后正常结束并显示告别信息。
- 超过两个词时将整条输入标记为未知命令，不执行前两个词，沿用现有未知命令提示。
- 使用 try-with-resources 关闭每行的临时扫描器，不关闭共享的标准输入。
- 增加可传入 Scanner 的构造方法，支持独立测试，传入扫描器的生命周期由调用方管理。
- 区分空行与 EOF，保留两词命令原有的参数校验行为，例如 quit now 仍提示 Quit what?。

本项在 fix/parser-input 分支完成，属于输入健壮性改进，不计入五项功能扩展。
类关系不变，Parser 仅增加一个可指定输入源的构造方法。

其余功能扩展待分阶段完成。

## 六、单元测试

### 第一项改进的验证

测试文件：test/cn/edu/whut/sept/zuul/CommandDispatchTest.java。
测试使用显式断言，失败抛出 AssertionError，不依赖第三方测试框架，也不需要启用 -ea。
覆盖命令注册、重复注册替换、参数传递、返回退出信号、大小写匹配、空命令与未知命令、
非法注册拒绝、帮助列表及 Parser 对动态注册命令的识别。

完整运行验证覆盖 help、缺少移动方向、合法移动、无出口、未知输入、空行、带参数 quit 和正常退出。

项目根目录运行：

```powershell
powershell -ExecutionPolicy Bypass -File test/run-tests.ps1
```

需要 JDK 8 或兼容版本，脚本将编译结果写入 target/dispatch-check，不覆盖 Eclipse 的编译目录。
当前环境使用 JDK 24，以 Java 8 目标编译通过，单元检查及游戏回归检查均通过。
后续新增功能的测试将在各阶段补充。
### 第二项改进的验证

测试文件：test/cn/edu/whut/sept/zuul/ParserInputTest.java。
覆盖正常双词命令、前后空白、制表符、空行、纯空白、未知命令、多余参数、输入结束、重复 EOF、无换行末行及输入源未被关闭。
游戏流程测试覆盖立即 EOF、执行命令后 EOF、多余参数不触发移动或退出、错误后继续接受下一条指令及原有 quit 参数提示。
运行方法仍为 test/run-tests.ps1，同时执行第一项回归测试。
本阶段验证结果：命令分派测试、输入边界测试和原有游戏流程回归检查均通过。

## 七、代码质量工具检查

本阶段在 chore/code-quality 分支使用 JDK 24 自带的 javac 和 javadoc 进行静态检查。

| 工具及配置 | 检查范围 | 初次结果 | 处理后结果 |
|---|---|---|---|
| javac --release 8 -Xlint:all,-options | 全部业务代码和测试代码，检查类型安全、弃用 API、资源使用等编译器可识别的问题 | 0 错误、0 警告 | 0 错误、0 警告 |
| javadoc --release 8 -Xdoclint:all -private | 全部业务类，包括私有成员的文档缺失、标签、HTML 和引用 | 0 错误、1 警告 | 0 错误、0 警告 |

发现的问题：Main 使用隐式公开构造方法，工具提示该构造方法没有注释。
Main 只承担静态启动入口的职责，不需要实例化，因此增加带中文说明的私有构造方法，明确禁止创建实例。
main 方法及游戏功能保持不变。

复查命令（需 JDK 9 或更高版本，按 Java 8 目标检查）：

```powershell
powershell -ExecutionPolicy Bypass -File test/run-quality-checks.ps1
powershell -ExecutionPolicy Bypass -File test/run-tests.ps1
```

质量检查脚本使用 -Werror，发现代码或文档警告时检查失败。
仅关闭新 JDK 对 Java 8 目标级别过旧的 options 提示，不屏蔽代码问题。
检查生成的类文件和 HTML 文档位于 target/quality-check，不提交生成物。
初次检查日志保存在本地 target/quality-check/javac-before.log 和 javadoc-before.log。

工具未报告问题不代表不存在缺陷。上述检查不提供测试覆盖率、完整的空指针分析或业务正确性证明，仍需配合代码阅读及回归测试。

## 八、包级 Javadoc 补充

新增 src/cn/edu/whut/sept/zuul/package-info.java，说明整个游戏包的用途、主要类的职责及命令处理流程。
使用 Javadoc 的 @link 标签关联包内类型，补齐包级标注，不改变任何游戏执行逻辑。
验证结果：javac 静态检查和 javadoc 文档检查均通过，生成的包说明页面已包含新增说明。

## 九、功能扩展一：查看房间与物品

在 feature/look-items 分支实现，本项计为五项功能扩展中的第一项。拾取、丢弃和背包留待后续阶段。

### 需求与实现

- 新增不可变 Item 类，保存名称、描述和以克为单位的非负整数重量，拒绝空白名称、空白描述和负重量。
- Room 使用 List 保存物品，没有固定数量上限，同名物品不会覆盖。对外提供只读快照以保护内部集合。
- 房间完整描述包含位置、出口和全部物品，空房间显示 Items: none。进入房间与执行 look 使用同一描述方法。
- Game 通过命令注册表注册 look，不修改 processCommand 的分派逻辑。look 不移动玩家、不消耗物品，带参数时显示 Usage: look。
- 入口放置 map（100 g）和 key（50 g），实验室放置 laptop（2000 g），酒吧放置 bottle（500 g），教室和办公室为空房间。
- 新增代码补充中文 Javadoc，包说明及测试脚本同步更新。

### 当前类关系

```mermaid
classDiagram
    Main ..> Game : 创建
    Game --> Parser : 持有
    Game --> CommandWords : 注册并分派
    Parser --> CommandWords : 校验与帮助
    Parser ..> Command : 创建
    CommandWords --> CommandHandler : 执行
    CommandHandler ..> Command : 接收
    Game --> Room : 当前房间
    Game ..> Item : 创建示例物品
    Room --> Room : 出口
    Room "1" --> "0..*" Item : 保存物品
```

### 操作示例

```text
help
look
go south
look
go east
look
look map
quit
```

预期依次在帮助中看到 look，查看入口的 map 和 key，查看实验室的 laptop，查看空办公室，最后验证错误参数提示与正常退出。

### 测试

新增 LookItemsTest，覆盖物品字段及非法值、零重量、空房间、同名物品、多物品、只读快照、重复查看、当前房间切换、出口显示、命令注册和错误参数后继续操作。
使用 test/run-tests.ps1 执行全部测试，使用 test/run-quality-checks.ps1 检查业务及测试代码编译警告与业务代码 Javadoc。

本阶段结果：LookItemsTest、CommandDispatchTest、ParserInputTest 和游戏回归检查均通过，javac 静态检查和 javadoc 文档检查均通过。

## 十、功能扩展二：连续返回历史房间

本项在 feature/back-history 分支开发，计为五项功能扩展中的第二项。

### 需求与实现

- Game 使用 Deque<Room> 和 ArrayDeque 保存当前游戏的移动历史，栈顶为最近离开的房间。
- 仅成功执行 go 时，将移动前的房间压栈。无出口、缺少方向、多余参数不会增加历史。
- 注册 back 命令，通过弹栈返回前一房间，支持重复使用直到起点。回退本身不压栈，避免两房间间反复切换。
- 无历史时显示 There is no previous room.，保持位置不变。带参数时显示 Usage: back，不消耗历史。
- 回退后继续 go，会在剩余历史上记录新移动。历史保存房间对象，因此物品状态和出口关系得以保留。
- look、help、未知命令不改变历史。帮助列表由共享命令表自动包含 back。
- 没有新增业务类，Game 增加历史字段与 back 方法，processCommand 保持查表分派。

### 当前结构补充

以下为上一项完整类关系图的补充，其他类关系保持不变。

```mermaid
classDiagram
    class Game {
        -Deque~Room~ roomHistory
        -boolean back(Command command)
    }
    Game --> "0..*" Room : 保存移动历史
```

### 操作示例

```text
go south
go east
back
back
back
quit
```

预期：入口到实验室再到办公室，第一次 back 返回实验室，第二次返回入口，第三次提示无历史。每次成功回退显示房间、出口和物品信息。

### 测试与结果

新增 BackHistoryTest，比较房间显示的完整顺序，覆盖初始无历史、多次回退至起点、重复经过同一房间、回退后选择新路线、无效移动、带参数 back、其他命令不入历史以及独立游戏不共享历史。
更新 LookItemsTest 和游戏回归脚本的帮助列表预期，不改变上一项查看功能的测试目标。

执行 test/run-tests.ps1：命令分派、输入解析、物品查看、历史回退及游戏回归检查均通过。
执行 test/run-quality-checks.ps1：javac 静态检查与 javadoc 文档检查通过，新增和修改代码均补充中文注释。
