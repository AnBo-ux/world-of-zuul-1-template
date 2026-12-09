# 软件工程实训任务一报告

## 一、项目与运行方法

World of Zuul 是一个控制台文字冒险游戏。玩家在校园房间之间移动，通过命令查看和操作物品。程序入口为 Main.main()。

源码采用 Java 8 语法，文件编码为 UTF-8。项目保留 src 和 test 目录，Eclipse 与 Maven 使用相同的源码路径。

### Eclipse 运行

1. 使用 File → Import → Existing Projects into Workspace 导入项目根目录。
2. 确认 Java Build Path 中 src 为业务源码、test 为测试源码，JRE System Library 可用。
3. 运行 cn.edu.whut.sept.zuul.Main，在 Console 中输入命令。

项目提供 .project、.classpath 和 .settings 配置，不包含本机 JDK 的绝对路径。导入后如缺少 JavaSE-1.8 对应的 JRE，可在 Eclipse 中选择已安装的兼容 JDK。

### 命令行运行与检查

运行测试需安装 JDK，并使 java、javac 可在终端使用；文档质量检查使用 --release 8，需要 JDK 9 或更高版本。验证环境为 JDK 24。

```powershell
powershell -ExecutionPolicy Bypass -File test/run-tests.ps1
powershell -ExecutionPolicy Bypass -File test/run-quality-checks.ps1
```

测试脚本编译 src 和 test，运行测试程序，再验证游戏流程。编译结果位于 target/dispatch-check。
质量检查脚本每次创建 target/quality-check-时间戳-唯一编号，避免旧目录的权限或占用影响检查，并输出生成路径。

安装 Maven 并确认 mvn 可在终端使用后，可编译业务源码：

```powershell
mvn compile
java -cp target/classes cn.edu.whut.sept.zuul.Main
```

测试采用独立的 Java 测试程序，不依赖 JUnit。完整测试应运行 run-tests.ps1，mvn compile 不执行测试。

## 二、原版代码分析

原版有六个类，仅支持 go、help 和 quit。

| 类 | 职责 |
|---|---|
| Main | 创建 Game 并调用 play |
| Game | 创建地图、保存当前位置、处理游戏循环 |
| Parser | 读取输入并提取前两个词 |
| CommandWords | 保存合法命令词 |
| Command | 保存命令词和参数 |
| Room | 保存房间描述及出口 |

```mermaid
classDiagram
    Main ..> Game : 创建
    Game --> Parser : 持有
    Game --> Room : 当前位置
    Game ..> Command : 处理
    Parser --> CommandWords : 校验
    Parser ..> Command : 创建
    Room --> Room : 出口
```

Game 的构造方法建立入口、教室、酒吧、实验室和办公室五个房间，并设置出口。play() 显示欢迎信息，再反复调用 Parser.getCommand() 和 processCommand()，直到退出。

原版运行时，从入口输入 go south 到达实验室，再输入 go east 到达办公室。办公室只有西侧出口，因此 go north 会提示 There is no door!。输入 quit 后显示告别信息。

## 三、源码注释

包说明写在 package-info.java 中。类和方法采用 Javadoc，参数、返回值及异常使用对应标签，字段和关键语句说明保存的数据或处理目的。

注释覆盖原版源码和新增类，也覆盖测试代码。对回退历史、物品转移、容量溢出和传送落点作了说明。修改注释不改变执行语句。

## 四、设计问题与修正

### 命令分派

原版 processCommand() 用 if/else 判断命令。添加命令时，既要修改这里，又要修改合法命令数组，容易漏改。

修改后，CommandHandler 定义执行接口，CommandWords 用 LinkedHashMap 保存命令词与处理方法。Game.registerCommands() 负责注册，Parser 和帮助列表使用同一张表。processCommand() 只负责调用注册表。

新增命令时，编写处理方法并注册，不必继续增加分派分支。LinkedHashMap 保留注册顺序，使帮助列表顺序稳定。

### 输入与资源处理

原版直接调用 nextLine()，输入结束时会抛异常。修改后先检查 hasNextLine()，用 null 表示输入结束，由游戏循环正常退出。

原版会把 go south extra 当作 go south 执行。修改后，超过两个词的输入整体无效，不执行其中一部分。

每行的临时 Scanner 使用 try-with-resources 关闭。读取标准输入的 Scanner 不在解析过程中关闭；传入扫描器的构造方法便于测试，并由调用方管理该扫描器。

### 数据与边界

玩家当前位置集中保存在 Player 中，避免 Game 和 Player 各存一份位置。移动历史仍由 Game 管理。

Room 和 Player 对外返回物品列表的只读副本，防止外部绕过方法直接修改集合。重量使用 long 累加，容量增加前检查溢出。

## 五、功能设计

### 房间物品与 look

Item 保存名称、描述和重量，重量单位为克。名称和描述不能为空白，重量不能为负数。

Room 用 List 保存物品，同名物品可共存。look 显示当前房间、出口及全部物品；没有物品时显示 Items: none。进入房间也使用同一个显示方法。

固定物品如下，另有一块随机放置的魔法饼干：

| 房间 | 固定物品 | 重量 |
|---|---|---|
| 入口 | map、key | 100 g、50 g |
| 实验室 | laptop | 2000 g |
| 酒吧 | bottle | 500 g |
| 教室、办公室 | 无固定物品 | 0 g |

教室和办公室也可能出现饼干，因此不能始终视为空房间。

### 连续 back

成功移动前将出发房间压入 Deque。back 弹出最近离开的房间，重复使用可退回起点；历史为空时显示提示。

失败的移动、look、help 和物品操作不记录历史。back 不接受参数，也不把当前位置重新压栈，避免在两个房间间循环返回。

### 玩家背包

Player 保存姓名、当前位置、背包和负重上限。默认姓名为 Explorer，初始上限为 2500 克。

- take 名称：拾取当前房间第一件同名物品，超重时拒绝且物品留在原处。
- drop 名称：丢弃背包中第一件同名物品到当前房间。
- drop all：丢弃全部物品。
- items：显示房间和背包的物品、各自总重量及负重上限。

名称区分大小写，当前解析器只接受一个参数，示例物品使用单个英文词。all 是 drop 的保留参数。同名物品不合并，指定名称时每次只处理一件。

例如，map、key 和 laptop 合计 2150 克，再拾取 500 克的 bottle 会超重。丢弃 laptop 后可以拾取 bottle，背包重量变为 650 克。

### 魔法饼干

MagicCookie 继承 Item。开局在五个普通房间中随机选择一个放置饼干，名称为 cookie，重量为零，满负重时也可拾取。

玩家先 take cookie，再 eat cookie。成功食用后上限增加 1000 克，饼干从背包移除，不能重复利用。地上的饼干和普通同名物品不能直接产生效果。增加容量可能溢出时，保留饼干和原上限。

### 随机传送

实验室南侧出口连接 TransportRoom。进入后从原有五个普通房间中随机选择落点，也可能回到实验室。

Room.getArrivalRoom() 对普通房间返回自身，TransportRoom 重写该方法。Game 只保存传送前的位置，back 可以返回进入传送房间之前的位置，不会再次触发传送。

传送沿用原房间对象，保留物品状态、背包和饼干效果。再次进入传送房间会重新选择落点。

## 六、当前代码结构

| 类型 | 职责 |
|---|---|
| Main | 提供启动入口 |
| Game | 建图、注册命令、运行游戏并记录移动历史 |
| Parser | 将输入解析为 Command |
| Command | 保存命令词和参数 |
| CommandHandler | 定义命令执行接口 |
| CommandWords | 管理命令注册、校验、帮助列表和分派 |
| Room | 保存出口和物品 |
| TransportRoom | 选择传送落点 |
| Item | 保存物品信息 |
| MagicCookie | 表示可增加负重的饼干 |
| Player | 管理玩家位置和背包 |

图中列出主要字段和方法，省略构造方法及部分访问器。`+` 表示 public，`-` 表示 private，`$` 表示静态成员。`TakeResult` 是 Player 内部的拾取结果枚举。

```mermaid
classDiagram
    class Main {
        +main(String[] args) void$
    }
    class Game {
        -Player player
        -CommandWords commands
        -Deque~Room~ roomHistory
        +play() void
        -registerCommands() void
        -processCommand(Command command) boolean
        -goRoom(Command command) void
        -back(Command command) boolean
    }
    class Parser {
        -CommandWords commands
        -Scanner reader
        +getCommand() Command
    }
    class Command {
        -String commandWord
        -String secondWord
        +getCommandWord() String
        +getSecondWord() String
        +isUnknown() boolean
    }
    class CommandHandler {
        <<interface>>
        +execute(Command command) boolean
    }
    class CommandWords {
        -Map handlers
        +register(String word, CommandHandler handler) void
        +isCommand(String aString) boolean
        +execute(Command command) boolean
        +showAll() void
    }
    class Player {
        -String name
        -Room currentRoom
        -int maxWeight
        -List~Item~ inventory
        +take(String itemName) TakeResult
        +drop(String itemName) boolean
        +dropAll() int
        +eatCookie() boolean
        +getCarriedWeight() long
    }
    class Room {
        -String description
        -HashMap exits
        -List~Item~ items
        +setExit(String direction, Room neighbor) void
        +getExit(String direction) Room
        +getLongDescription() String
        +getArrivalRoom() Room
        +getTotalWeight() long
    }
    class TransportRoom {
        -List~Room~ destinations
        -Random random
        +getArrivalRoom() Room
    }
    class Item {
        -String name
        -String description
        -int weight
        +getWeight() int
        +getLongDescription() String
    }
    class MagicCookie {
        +int CAPACITY_BONUS$
    }
    Main ..> Game : 创建
    Game --> Parser : 持有
    Game --> CommandWords : 注册并执行
    Parser --> CommandWords : 校验
    Parser ..> Command : 创建
    CommandWords --> CommandHandler : 调用
    CommandHandler ..> Command : 接收
    Game --> Player : 持有
    Game --> "0..*" Room : 历史房间
    Game ..> TransportRoom : 创建
    Game ..> MagicCookie : 放置
    Player --> "1" Room : 当前位置
    Player --> "0..*" Item : 背包
    Player ..> MagicCookie : 食用
    Room --> Room : 出口
    Room --> "0..*" Item : 保存物品
    Room <|-- TransportRoom
    TransportRoom --> "1..*" Room : 可选落点
    Item <|-- MagicCookie
```

## 七、测试与质量检查

测试使用显式断言，条件不满足时抛出 AssertionError，不需要添加 -ea。涉及随机行为的测试使用固定种子，正常游戏仍随机选择。

| 测试程序 | 检查内容 |
|---|---|
| CommandDispatchTest | 注册、覆盖、参数传递、帮助列表和退出标志 |
| ParserInputTest | 空白、多余参数、未知命令、EOF 和无换行末行 |
| LookItemsTest | 物品字段、非法值、多物品、只读副本和查看行为 |
| BackHistoryTest | 连续回退、循环路径、新路线和错误命令 |
| PlayerInventoryTest | 拾取丢弃、重量边界、同名物品及转移守恒 |
| MagicCookieTest | 随机放置、食用消耗、重复食用和容量溢出 |
| TransportRoomTest | 落点范围、重复传送、历史和背包状态 |

脚本还验证帮助、正常移动、缺少方向、无出口、未知输入、错误退出参数和正常退出。

### 代表性用例

下列用例于 2026 年 12 月 9 日复核。每行独立创建一局游戏，使用 Game(new Random(1)) 固定随机源，未食用饼干前的负重上限为 2500 克。命令按列出的顺序执行，未列出的物品保持初始状态。

| 编号 | 输入或操作 | 预期结果 | 实际结果 |
|---|---|---|---|
| T01 | look | 显示入口、出口、map 和 key | 显示地图 100 g、钥匙 50 g 及出口，符合预期 |
| T02 | go south extra，再输入 look | 拒绝多余参数，玩家仍在入口 | 提示未知命令，未进入实验室 |
| T03 | go south → go east → back → back → back | 经实验室到办公室，再逐步退回入口，最后提示无历史 | 房间顺序一致，末次显示 There is no previous room. |
| T04 | take map → take key → go south → take laptop → back → go west → take bottle → items | 拒绝超重拾取，bottle 留在酒吧，背包重 2150 g | 显示 Too heavy!，房间重 500 g，背包为 2150 / 2500 g |
| T05 | take map → take key → drop all → items | 两件物品回到入口，背包清空 | 显示丢弃 2 件，房间重 150 g，背包为 0 / 2500 g |
| T06 | take cookie → eat cookie → eat cookie → items | 首次食用将上限增至 3500 g，再次食用失败 | 饼干被消耗，再次提示不能食用，背包为 0 / 3500 g |
| T07 | take map → go south → go south → items → back → back | 触发传送，背包保留地图，随后返回实验室和入口 | 固定种子下落点为实验室，背包为 100 / 2500 g，返回顺序符合预期 |
| T08 | 输入源立即结束，不提供命令 | 正常退出，不抛出读取异常 | 显示告别信息，进程正常结束 |

T01 所用种子会在入口放置饼干，因此显示信息还包含 cookie。T06 使用同一条件直接拾取。T07 的落点只适用于这一固定种子，正常启动的游戏不保证相同落点。

测试还覆盖恰好达到负重上限、超过上限一克、普通同名物品不能触发饼干效果，以及容量增加溢出时不消耗饼干等边界，具体断言见对应测试程序。

### 工具检查

编译器检查使用 javac --release 8 -Xlint:all,-options -Werror，检查业务源码和测试源码。文档检查使用 javadoc --release 8 -Xdoclint:all -Werror -private，包含私有成员。

初次文档检查发现 Main 的隐式构造方法没有说明。Main 只提供静态入口，因此添加带注释的私有构造方法。复查后通过。

验证结果：七个测试程序及游戏回归检查全部通过，编译器静态检查和 Javadoc 检查通过，Maven 离线编译成功。

上述工具只能发现其检查范围内的问题，不能代替业务测试，也不提供完整的测试覆盖率结论。

## 八、版本维护与交付

代码按设计修正或具体功能建立分支，在分支上完成修改和测试，再提交、推送并合并到 master。合并使用 --no-ff，保留功能分支和合并记录。

业务源码、测试源码、报告、测试脚本和可移植的项目配置纳入版本管理。target、out、bin 等生成目录和编辑器本地文件由 .gitignore 排除。

交付文件包括 README.md、REPORT.md、src、test、pom.xml、.project、.classpath 和 .settings。生成的 class 文件和 Javadoc 页面不作为源码提交。
