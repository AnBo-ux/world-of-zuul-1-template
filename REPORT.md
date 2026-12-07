# 软件工程实训任务一报告

## 一、项目简介

World of Zuul 是一个 Java 控制台文字冒险游戏。
玩家通过输入命令在房间之间移动，当前支持 go、help 和 quit 三个命令。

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

待完成。

## 六、单元测试

待完成。