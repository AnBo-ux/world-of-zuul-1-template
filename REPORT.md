# 软件工程实训任务一报告

## 一、项目简介

World of Zuul 是一个 Java 控制台文字冒险游戏。
玩家通过输入命令在房间之间移动，并可进入传送房间随机到达其他位置。原版支持 go、help 和 quit 三个命令，扩展版增加 look 查看命令、back 连续返回命令，以及 take、drop、items 背包相关命令和 eat cookie 食用命令。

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

## 十一、功能扩展三：玩家背包与负重限制

本项在 feature/player-inventory 分支开发，作为一项完整的背包功能计数，目前功能扩展进度为 3/5。

### 需求与设计

- 新增 Player 类，保存姓名、当前位置、背包和负重上限。默认玩家名为 Explorer，上限为 2500 克。
- Game 不再单独保存当前位置，go、back、look 和背包操作统一使用 Player 的当前位置，避免两个位置字段不同步。移动历史仍由 Game 保存。
- take 名称：从当前房间拾取第一个同名物品。找不到或超重时提示，两个集合均保持不变。重量等于上限时允许拾取。
- drop 名称：把背包中第一个同名物品放入当前房间。drop all 丢弃全部物品，空背包时数量为 0。
- items：显示当前房间和背包的全部物品、房间总重量、背包总重量及上限。带参数时仅显示用法。
- 背包使用 List 保存物品，不设置固定数量上限，通过总重量限制负重。同名物品可共存，每次拾取和指定丢弃只处理第一个匹配项。
- 对外返回只读快照，防止外部绕过负重检查修改背包。重量求和使用 long，避免 int 溢出使检查失效。
- Room 新增物品查找、对象移除和总重量计算。转移复用同一个 Item 对象，不复制物品。
- take、drop、items 通过已有注册表接入，processCommand 无需添加条件分支。新增代码和包说明已添加中文 Javadoc。

当前控制台语法仍为一个命令词加一个参数，示例物品名称为单个英文词并区分大小写。all 是 drop 的保留参数，用于批量丢弃。

### 当前 UML 类关系

```mermaid
classDiagram
    Main ..> Game : 创建
    Game --> Parser : 持有
    Game --> CommandWords : 注册并分派
    Parser --> CommandWords : 校验与帮助
    Parser ..> Command : 创建
    CommandWords --> CommandHandler : 执行
    CommandHandler ..> Command : 接收
    Game --> Player : 持有
    Game --> "0..*" Room : 移动历史
    Player --> "1" Room : 当前位置
    Player --> "0..*" Item : 背包
    Room --> Room : 出口
    Room --> "0..*" Item : 房间物品
```

### 操作示例

```text
take map
take key
go south
take laptop
back
go west
take bottle
items
drop laptop
take bottle
items
drop all
items
quit
```

预期：携带 map、key、laptop 时总重 2150 克，拾取 bottle 会超过 2500 克上限，被拒绝且 bottle 留在酒吧。
丢弃 laptop 后成功拾取 bottle，背包总重为 650 克。drop all 将三件物品放入当前房间，背包清空。
丢弃后的物品继续保存在对应房间，移动或 back 不会将其恢复到初始位置。

### 测试与结果

新增 PlayerInventoryTest，覆盖姓名与起始位置、非法构造参数、空背包、未找到物品、大小写匹配、同名物品、恰好达到上限、超限失败状态不变、零重量、整型溢出边界、只读快照、指定丢弃、全部丢弃、丢弃后重新拾取、跨房间物品转移、back 后状态保留和命令错误参数。
更新原有帮助列表预期，将新测试加入 test/run-tests.ps1。

验证结果：命令分派、输入解析、look、back、背包测试及游戏回归检查全部通过。test/run-quality-checks.ps1 的 javac 静态检查和 javadoc 文档检查也通过。

## 十二、功能扩展四：魔法饼干增加负重能力

在 feature/magic-cookie 分支实现，本项作为独立功能计数，完成后进度为 4/5。

### 需求与实现

- 新增 MagicCookie，继承 Item，名称为 cookie，重量为 0 克，每块增加负重上限 1000 克。Item 原有字段与方法不变，移除 final 以支持该物品类型。
- 每局初始化时，在入口、教室、酒吧、实验室、办公室五个可达房间中等概率随机选择一个，放置一块饼干。只在初始化时放置，不会随 look 或 back 重生。
- Game 默认构造方法仍创建随机游戏，新增接收 Random 的构造方法，使测试可以使用固定种子复现位置。既有游戏测试固定种子，避免随机物品影响空房间和重量预期。
- 玩家先使用 take cookie 拾取，再使用 eat cookie 食用。地上的饼干不能直接食用，零重量允许满负重玩家拾取。
- Player 根据 MagicCookie 类型识别效果，普通同名 Item 不会增加容量。成功食用后从背包移除一块，重复食用不会再次生效。
- 执行前检查容量整数溢出，达到表示范围上限时拒绝食用，保留饼干和原有容量。
- eat 缺少参数或参数不是 cookie 时显示用法，多余参数仍由 Parser 拒绝。items 自动显示新的负重上限。
- 新增代码补齐中文 Javadoc，包说明、帮助列表及测试脚本同步更新。

### 当前结构补充

本图补充上一项完整 UML，其他关系不变。

```mermaid
classDiagram
    Item <|-- MagicCookie
    Game ..> MagicCookie : 随机放置
    Game ..> Random : 选择房间
    Player ..> MagicCookie : 食用并消耗
```

### 操作示例

使用 look 和 go 在五个房间寻找 cookie，找到后执行：

```text
take cookie
items
eat cookie
items
eat cookie
quit
```

预期：负重上限从 2500 克增加为 3500 克，背包中的饼干消失，再次食用时提示不能食用且上限不再增长。

### 测试

新增 MagicCookieTest，覆盖未拾取不能吃、同名普通物品不能触发、丢弃后不能吃、重新拾取、成功消耗、防止重复使用、不同饼干分别生效、负重已满仍可拾取、容量溢出失败不消耗及整型边界成功。
游戏测试使用 40 个固定种子，覆盖全部五个随机位置，验证饼干可达、每局仅放一块、食用后不再存在、items 显示新上限以及错误命令后的继续运行。

验证结果：MagicCookieTest、此前全部单元检查和游戏回归检查通过。javac 的 Java 8 目标静态检查通过。
原 Javadoc 输出目录不可写，本次改用 target/cookie-javadoc，保持相同的 -Xdoclint:all -Werror -private 配置，文档检查通过。
本次执行时优先使用 D:/java/bin 下的 JDK，未修改系统环境变量。

## 十三、功能扩展五：随机传送房间

本项在 feature/transport-room 分支开发，功能扩展进度为 5/5。五项分别为物品查看、连续返回、玩家背包、魔法饼干和随机传送房间。

### 需求与实现

- 新增 TransportRoom 继承 Room，进入后在给定普通房间中等概率选择落点。目的地列表复制保存，拒绝空列表、null 和其他传送房间，避免无落点或连锁传送。
- Room 增加 getArrivalRoom，普通房间返回自身，TransportRoom 重写该方法。Game 通过多态计算实际落点，不向 processCommand 增加新分支。
- 地图在实验室新增 south 出口连接传送房间，进入后随机落在入口、教室、酒吧、实验室或办公室。允许随机落回出发的实验室，仍作为一次成功移动记录。
- 控制台显示传送提示，并展示实际到达房间的位置、出口和物品。玩家不会停留在传送中间房间。
- 每次进入只将移动前的位置压栈一次，back 返回进入传送房间之前的位置，不会重新触发传送。再次进入会重新随机选择。
- 背包、负重、饼干效果和房间物品均保留，传送直接使用原有房间对象。
- 沿用可注入 Random 的构造方式，初始化首先随机放置饼干，只有实际进入传送房间才额外消耗随机数，原有饼干位置测试保持稳定。
- 新增代码补充中文 Javadoc，包说明、测试脚本和当前 UML 同步更新。

### 当前完整 UML 类关系

```mermaid
classDiagram
    Main ..> Game : 创建
    Game --> Parser : 持有
    Game --> CommandWords : 注册并分派
    Parser --> CommandWords : 校验与帮助
    Parser ..> Command : 创建
    CommandWords --> CommandHandler : 执行
    CommandHandler ..> Command : 接收
    Game --> Player : 持有
    Game --> "0..*" Room : 移动历史
    Game ..> TransportRoom : 创建传送入口
    Player --> "1" Room : 当前位置
    Player --> "0..*" Item : 背包
    Player ..> MagicCookie : 食用
    Room --> Room : 出口
    Room --> "0..*" Item : 房间物品
    Room <|-- TransportRoom
    TransportRoom --> "1..*" Room : 普通房间落点
    TransportRoom --> Random : 随机选择
    Item <|-- MagicCookie
```

### 操作示例

```text
go south
go south
look
back
look
back
quit
```

预期：第一次向南进入实验室，第二次进入南侧传送房间并显示随机落点。第一次 back 返回实验室，第二次 back 返回大学入口。

### 测试与结果

新增 TransportRoomTest：验证普通房间进入行为不变、单一落点、目的地列表防御性复制、对象及物品状态保留、重复随机选择、空目的地及非法目的地拒绝。
集成测试使用 40 个固定种子覆盖全部五个落点，比较完整的移动和返回序列，验证传送次数、历史边界、重复进入、非法移动不触发、背包和饼干负重效果不变。

test/run-tests.ps1 中命令分派、输入解析、look、back、背包、魔法饼干、随机传送测试与游戏回归检查全部通过。
使用 JDK 24 的 javac --release 8 -Xlint:all,-options -Werror 检查全部业务和测试代码，通过。
使用 javadoc --release 8 -Xdoclint:all -Werror -private 检查全部业务代码，通过，输出到 target/transport-javadoc，避免原生成目录的写入问题。

本阶段只完成实现和本地验证，提交、推送及合并由后续确认执行。
