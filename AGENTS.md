# Agent guidance

This file is read by automated agents (security scanners, code
analyzers, AI assistants) operating on this repository. It
points them at the human-authored references they should
consult before producing output.

## Security

Security model: [SECURITY.md](./SECURITY.md)

Agents that scan this repository should consult `SECURITY.md`
for the project's threat model, in-scope / out-of-scope
declarations, and known non-findings before reporting issues.

## Command processing (write requests)

Write requests are being moved from the legacy command
pipeline to the typed command infrastructure in
[`fineract-command`](./fineract-command) (FSIP-5). Both styles
exist in the code today and the legacy one is still far more
common. In a feature whose write requests already go through
`CommandDispatcher`, keep to that style and do not add legacy
handlers next to it.

The new style uses:

- request and response DTOs in the feature's `data` package
- a `Command<Request>` subclass in its `command` package
- a `CommandHandler<Request, Response>` in its `handler`
  package
- a REST resource that injects `CommandDispatcher`, sets the
  request as the command payload and returns
  `dispatcher.dispatch(command).get()`
- business services that take the typed request, never a
  `JsonCommand`

It does not use the legacy API: `NewCommandSourceHandler`,
`@CommandType`, `CommandWrapper`, `CommandWrapperBuilder`,
`PortfolioCommandSourceWritePlatformService`, `JsonCommand` or
`FromJsonHelper`.

Reference implementations (copy the annotations on their
handlers as well):

- payment types:
  `fineract-core/src/main/java/org/apache/fineract/portfolio/paymenttype/`
- documents and images:
  `fineract-document/src/main/java/org/apache/fineract/infrastructure/documentmanagement/`

Background and instructions:

- [fineract-command/REFACTORING.md](./fineract-command/REFACTORING.md):
  how to migrate a feature
- [fineract-command/README.md](./fineract-command/README.md):
  why the new infrastructure exists
- `fineract-doc/src/docs/en/chapters/command/`: architecture,
  dispatcher and handlers
- [FSIP-5](https://cwiki.apache.org/confluence/spaces/FINERACT/pages/340036085/FSIP-5+New+Command+Processing+Infrastructure)
  on the project wiki

Where the documentation and the reference implementations
disagree, follow the reference implementations.

## Skills

Step-by-step instructions for some common tasks are kept as
skills, one `SKILL.md` per folder under
[`.agents/skills`](./.agents/skills). Most agents that support
skills load them from there; Claude Code loads them from
`.claude/skills`, which links to the same files. An agent that
does not load skills should read the matching `SKILL.md`
before it starts the task:

- [fineract-testing](./.agents/skills/fineract-testing/SKILL.md):
  choosing, writing, running and verifying tests
- [fineract-database](./.agents/skills/fineract-database/SKILL.md):
  Liquibase changelogs, schema and seed data changes, and the
  database checks in CI

<!-- dcits-harness:start -->
## 九天揽月框架开发导航

本项目用 InfCode 理解、接入和修改九天揽月框架相关代码。第一次打开，先用[框架接入](.infcode/skills/dcits-framework/SKILL.md)按[首次定位](docs/dcits/start.md)确认目标模块的版本和框架调用点。已有明确开发目标时从下表直接进入。

用户要求安装九天 Harness 时，按安装包的 `docs/dcits/setup/INSTALL-PROMPT.txt` 执行。用户要求初始化已有工程或接入审计时，按[接入与撤回](docs/dcits/infcode.md)检查本机配置。新克隆的工程即使已有技能也需要个人接入。普通开发会话不自动登录或更改 Hook。

### 按问题找入口

| 当前要解决的问题 | 用哪项技能 | 先看哪里 |
|---|---|---|
| 依赖已声明，组件却没装配 | [框架接入](.infcode/skills/dcits-framework/SKILL.md) | 运行模块的解析版本、资源范围和注册方式 |
| 接口字段与生成类型不一致 | [契约核对](.infcode/skills/dcits-contract/SKILL.md) | Luna 模板、发布制品、当前引用的字段层级 |
| 流程名怎样到达 Java 方法 | [调用追踪](.infcode/skills/dcits-trace/SKILL.md) | Comet 的处理器选择、实例查找与 handle 调用 |
| 接入 Java Flow 或 Gravity 组件 | [联机开发](.infcode/skills/dcits-online/SKILL.md) | 服务映射、扩展签名、流程委派、节点与方法绑定 |
| 新增或修改一个框架扩展 | [编码实现](.infcode/skills/dcits-implement/SKILL.md) | 生成区和手写区、变更点与验证入口 |
| Mapper 或实体未生效 | [数据访问](.infcode/skills/dcits-repository/SKILL.md) | 命名空间、映射资源与加载范围 |
| 请求头丢失或嵌套调用相互影响 | [上下文](.infcode/skills/dcits-context/SKILL.md) | 当前请求、异步边界、恢复和清理 |
| 工具重载、空值或类型转换不确定 | [公共工具](.infcode/skills/dcits-commons/SKILL.md) | 实际导入、重载与返回语义 |
| 入口分支或连线条件选择不符 | [条件判断](.infcode/skills/dcits-rule/SKILL.md) | 条件求值点、优先级、默认路径 |
| 列表元素丢失、重复或错位 | [集合映射](.infcode/skills/dcits-multi/SKILL.md) | 参数 ID、子属性与输出对应关系 |
| 错误码或响应内容不一致 | [错误码](.infcode/skills/dcits-errorcode/SKILL.md) | 编码来源、消息参数、响应映射 |
| 异常被包装或结果被覆盖 | [异常传播](.infcode/skills/dcits-exception/SKILL.md) | 节点异常、空响应、外层处理 |
| 改一个签名会影响哪些入口 | [影响分析](.infcode/skills/dcits-impact/SKILL.md) | 调用者、资源引用、动态绑定 |
| 复核改动或定位偏差 | [代码审查](.infcode/skills/dcits-review/SKILL.md) · [行为验证](.infcode/skills/dcits-verify/SKILL.md) · [缺陷定位](.infcode/skills/dcits-diagnose/SKILL.md) | 触发输入、首个差异、未验证条件 |

### 选择资料

先读[开发边界](.infcode/rules/dcits-core.md)。涉及某个环节时再读 [Luna](.infcode/rules/dcits-luna.md)、[流程绑定](.infcode/rules/dcits-flow.md)、[Comet](.infcode/rules/dcits-comet.md) 或[一致性](.infcode/rules/dcits-consistency.md)。

[平台调用关系](docs/dcits/architecture.md) · [框架实例](docs/dcits/walkthrough.md) · [开发操作](docs/dcits/process.md) · [模板索引](docs/dcits/templates.md) · [接入与撤回](docs/dcits/infcode.md)

只读定位时追到框架调用应用扩展的位置，核实签名、参数、返回和清理。说明依据和版本，区分静态候选与运行结果。明确要求写代码时只改目标扩展和必要绑定，保留团队约定及现有差异。
<!-- dcits-harness:end -->
