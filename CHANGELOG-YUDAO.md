# 芋道兼容版变更记录

## 1.9.14-jdk17-20261218

- 目标环境为 Spring Boot 3.5.15 和 JDK 17、25。
- Boot 3 路线在 JDK 17 上完成默认 7 个模块的分批回归，506 项通过。DynamoDB 测试将 MinIO 数据目录放在容器内的 512 MiB 临时内存盘，Docker 24 环境运行时指定 `-Dapi.version=1.43`。流式回归通过消费端确认来控制分片顺序，避免跨秒时误判。
- 上游提交 `fb1313c18628`，兼容分支提交 `4690eb2f8ac7`。

## 后续开发 · 2026-12-18

- Boot 3 路线在 JDK 17 上完成默认 7 个模块的分批回归，506 项通过。DynamoDB 测试将 MinIO 数据目录放在容器内的 512 MiB 临时内存盘，Docker 24 环境运行时指定 `-Dapi.version=1.43`。流式回归通过消费端确认来控制分片顺序，避免跨秒时误判。

- Boot 3 路线在 JDK 17 上完成默认 7 个模块的分批回归，506 项通过。DynamoDB 测试将 MinIO 数据目录放在容器内的 512 MiB 临时内存盘，Docker 24 环境运行时指定 `-Dapi.version=1.43`。

- 开发版 `1.9.14-jdk17-SNAPSHOT` 已同步上游 `fb1313c18`，对接芋道 LangChain4j 1.26.0 和 Spring AI 2.1.2 源码线。回归覆盖工具回合、序列化、嵌套子图恢复和 Skill 文本解析。
- 续接到结束节点时保留父检查点标识。

## 1.9.11-jdk17-20261202
- 目标环境为 Spring Boot 3.5.15 和 JDK 17、25。
- 升级到 1.9.11，修复嵌套子图恢复，并更新 Jetty Studio 的 CORS 和静态资源处理。
- 上游提交 `898f7e4e4100`，兼容分支提交 `60bf81b4280c`。

## 1.9.10-jdk17-20261128

- 目标环境为 Spring Boot 3.5.15 和 JDK 17、25。
- 同步 1.9.10 源码线的上游文档增量。复验芋道 Spring AI 与 LangChain4j 适配器的工具调用、消息序列化及多轮检查点。
- 上游提交 `3179af3f3a38`，兼容分支提交 `5d05cd005dc4`。

## 1.9.10-jdk17-preview-20261120 · 2026-11-20

[Git tag](https://github.com/yudaocode/yudao-langgraph4j/tree/v1.9.10-jdk17-preview-20261120) · [Maven Central BOM](https://central.sonatype.com/artifact/cn.iocoder.langgraph4j/langgraph4j-bom/1.9.10-jdk17-preview-20261120)

- Boot 3 和 4 的默认构建纳入芋道 LangChain4j adapter 和 AgentExecutor，使用 `cn.iocoder.langchain4j` 的 1.25.0 源码线。
- 独立消费者在 JDK 17、25 验证双 adapter 共用一份 graph core、聊天消息检查点序列化和连续两轮工具调用。

适用于 Boot 3.5.15 和 JDK 17／25。本版依赖已发布的 Spring AI `2.1.0-jdk17-preview-20261118` 和 LangChain4j `1.25.0-preview-20261120`。

上游提交 `f36ee0679`，兼容分支源码 `5b36688ce`。
