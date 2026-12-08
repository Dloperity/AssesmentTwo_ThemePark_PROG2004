# Theme Park Management System

[English](#english) | [简体中文](#简体中文)

## English

A Java project that models one day of theme park operation. It includes staff and visitor management, attraction queues, visit history, safety checks, file save/load, data recovery and concurrent tasks.

### Run

Tested on Windows with **Oracle JDK 17.0.14**. All 23 Java source files are in `src`. The entry point, examples and test methods are in `AssignmentTwo.java`.

**VS Code:** Open the project root folder, install Java support, then open `src/AssignmentTwo.java` and select **Run Java** or press **F5**. Enter your choices in the integrated terminal.

**Windows terminal:** Run these commands from the project root:

```text
javac -encoding UTF-8 -d bin src\*.java
java "-Dfile.encoding=UTF-8" -cp bin AssignmentTwo
```

The included VS Code settings use `src` for source files, `bin` for compiled files and the project root as the working folder.

### Main menu

| Choice | Function |
| --- | --- |
| 1 / 2 / 3 | Staff / visitor / facility CRUD examples |
| 4 | Waiting queue and cancellation |
| 5 | Run cycles and view history |
| 6 | Operators and safety checks |
| 7 | ID lookup and statistics |
| 8 / 9 | Export / import and recovery |
| 10 | Concurrent operation |
| 11 | Classes, identity and sorting |
| 12 | Run all examples |
| 13 | Manage a park with sample data |
| 0 | Exit |

Choices 1–11 use separate sample data. After an example, enter **0** and press Enter to return. Choice 12 runs all examples before waiting for 0. Results stay on screen until you return.

Choice 13 accepts your own input. Enter 0 after each result to return to the management menu. Selecting `0 Back` inside a submenu returns directly. Changes remain when you leave and reopen choice 13 during the same run; save them before closing the program.

Lists show separate records, with `(empty)` for empty lists. Queue and history rows keep each visitor's ID, name, age and ticket type. Attraction rows show capacity, operator, queue size, visits, cycles and safety status where applicable.

### Try it

- View visitors: `13` → `2` → `2`.
- Add a visitor: `13` → `2` → `1`, then enter an unused ID, name, age and ticket type.
- Find that visitor: management menu `2` → `3` → visitor ID.
- View all records and totals: management menu `9`.
- Save, load or recover data: management menu `10`.

Sample IDs: staff **101–103**, visitors **201–206**, facilities **R1, R2, S1, T1**. R2 is closed after a failed inspection. Records still used by queues, histories or inspections cannot always be deleted; the program reports the reason.

### Files and checks

| Path | Purpose |
| --- | --- |
| `examples/park-valid.txt` | Complete sample data |
| `examples/park-damaged.txt` | Damaged sample for recovery |
| `data/examples/exported-park.txt` | Output from choice 8 |
| `data/examples/recovered-park.txt` | Recovered output from choice 9 |

Choice 9 works without first selecting 8. Manual recovery shows a preview and warnings before replacing the current park. Cancelling or failing to load keeps the current data. Text files use UTF-8, including Chinese names such as 赵刚. Output folders are created when needed.

```text
java "-Dfile.encoding=UTF-8" -cp bin AssignmentTwo --all
java "-Dfile.encoding=UTF-8" -cp bin AssignmentTwo --verify
java "-Dfile.encoding=UTF-8" -cp bin AssignmentTwo --interactive
```

- `--all`: 11 examples and 83 checks.
- `--verify`: 83 example checks, 17 input/file error checks and 8 console input checks, 108 checks in total.
- `--interactive`: start management with an empty park.

`--all` and `--verify` exit when finished without waiting for 0. Both require the project root as the working folder to read the samples.

The 8 console checks cover returning with 0, keeping the next choice unread, retrying bad input, end of input, integer limits, positive values, yes/no input and names with spaces. Input-error messages in this mode are expected; the final line should be `ALL 108 PROJECT CHECKS PASSED.`

### Quick checks

| Action | Expected result |
| --- | --- |
| Run example 4, then enter 1 at `0 Back` | The result stays on screen; only 0 returns to the menu |
| Open 13, add a visitor with an unused ID, then find it | The saved details appear; changes remain after leaving and reopening 13 |
| Save and reload through management menu 10 | Queues, history and totals are restored; confirm before replacing current data |
| Preview `examples/park-damaged.txt` and cancel | Warnings are shown; the current park remains in use |
| Run example 10 | Final totals show 18 service events and 6 different visitors |

For task analysis and class design, see the Chinese [design notes](项目设计说明.md). Source files, sample data, VS Code settings and notes are included. Generated `bin`, `data`, `verification` and `.class` files are excluded by `.gitignore`.

## 简体中文

本项目使用 Java 模拟主题公园一天的运营，包含员工与游客管理、设施队列、访问历史、安全检查、文件保存与加载、损坏数据恢复和并发运行。

### 运行方法

当前版本已在 Windows、**Oracle JDK 17.0.14** 环境下验证。23 个 Java 源文件全部位于 `src`，主入口、功能示例和测试方法保存在 `AssignmentTwo.java` 中。

**VS Code：** 打开项目根目录，安装 Java 支持，打开 `src/AssignmentTwo.java`，选择 **Run Java** 或按 **F5**，在集成终端输入选项。

**Windows 终端：** 在项目根目录执行：

```text
javac -encoding UTF-8 -d bin src\*.java
java "-Dfile.encoding=UTF-8" -cp bin AssignmentTwo
```

自带的 VS Code 配置将 `src` 设为源码目录、`bin` 设为编译输出目录，并使用项目根目录作为工作目录。

### 主菜单

| 选项 | 功能 |
| --- | --- |
| 1 / 2 / 3 | 员工 / 游客 / 设施的增删改查示例 |
| 4 | 等待队列与取消排队 |
| 5 | 运行周期与访问历史 |
| 6 | 操作员与安全检查 |
| 7 | 按 ID 查询与统计 |
| 8 / 9 | 导出 / 导入和恢复 |
| 10 | 并发运行 |
| 11 | 类设计、身份判断与排序 |
| 12 | 运行全部示例 |
| 13 | 打开带示例数据的手动管理 |
| 0 | 退出 |

选项 1—11 使用独立的示例数据。展示结束后，输入 **0** 并回车才返回；选项 12 在全部示例结束后统一等待 0。返回前，结果会停留在屏幕上。

选项 13 可以亲自输入资料。每次查看结果后输入 0 返回管理菜单；子菜单直接选择 `0 Back` 时，不要求再次输入。返回主菜单再进入 13，会保留本次运行中的修改，关闭程序前需要保留的数据请先保存。

列表逐条显示，空列表显示 `(empty)`。队列与历史保留游客的 ID、姓名、年龄和票种；设施列表显示容量、操作员、等待人数、服务人次、轮次，以及适用的安全状态。

### 操作示例

- 查看游客：`13` → `2` → `2`。
- 新增游客：`13` → `2` → `1`，依次输入未使用的 ID、姓名、年龄和票种。
- 按 ID 查询：管理菜单 `2` → `3` → 游客 ID。
- 查看所有资料与统计：管理菜单 `9`。
- 保存、加载或恢复：管理菜单 `10`。

示例员工 ID 为 **101—103**，游客为 **201—206**，设施为 **R1、R2、S1、T1**。R2 因检查未通过而关闭。仍被队列、历史或检查记录引用的对象可能无法删除，程序会说明原因。

### 文件与检查

| 路径 | 用途 |
| --- | --- |
| `examples/park-valid.txt` | 完整示例数据 |
| `examples/park-damaged.txt` | 损坏文件恢复示例 |
| `data/examples/exported-park.txt` | 选项 8 生成的导出文件 |
| `data/examples/recovered-park.txt` | 选项 9 生成的恢复文件 |

选项 9 可以直接运行，不要求先选择 8。手动恢复会先展示预览和警告，确认后才替换当前公园；取消或加载失败时保留当前数据。文件使用 UTF-8，可保存“赵刚”等中文姓名，所需输出目录会自动创建。

```text
java "-Dfile.encoding=UTF-8" -cp bin AssignmentTwo --all
java "-Dfile.encoding=UTF-8" -cp bin AssignmentTwo --verify
java "-Dfile.encoding=UTF-8" -cp bin AssignmentTwo --interactive
```

- `--all`：运行 11 个示例，共 83 项检查。
- `--verify`：83 项功能检查、17 项输入与文件错误检查，再加 8 项控制台输入检查，共 108 项。
- `--interactive`：从空公园进入管理菜单。

`--all` 和 `--verify` 结束后直接退出，不等待输入 0。运行这两种方式时，请使用项目根目录作为工作目录，以便读取示例。

新增的 8 项控制台检查覆盖输入 0 返回、保留下一条选择、错误输入重试、输入结束、整数范围、正数限制、确认输入和带空格的姓名。此模式中的输入错误提示属于预设测试，最后应显示 `ALL 108 PROJECT CHECKS PASSED.`。

### 快速检查

| 操作 | 预期结果 |
| --- | --- |
| 运行示例 4，在 `0 Back` 输入 1 | 结果继续停留，只有输入 0 才返回菜单 |
| 进入 13，新增一个未使用 ID 的游客，再按 ID 查询 | 显示新增资料；离开后重新进入 13，修改仍保留 |
| 在管理菜单 10 保存并重新加载 | 队列、历史和统计恢复；替换当前数据前需要确认 |
| 预览 `examples/park-damaged.txt` 后取消 | 显示警告，继续使用当前公园 |
| 运行示例 10 | 最终为 18 次服务、6 名不同游客 |

任务分析和类设计见[项目设计说明](项目设计说明.md)。仓库保留源码、示例、VS Code 配置和说明文件；生成的 `bin`、`data`、`verification` 和 `.class` 文件通过 `.gitignore` 排除。
