# 芋道兼容版变更日志

## 1.9.14-jdk8-20261218

- 目标环境为 Spring Boot 2.7.18 和 JDK 8。
- JDK 8 默认 32 个模块分批完成安装，779 项通过，SkillsToolTest 中 1 项跳过。Studio Quarkus 测试进程不再继承构建 JVM 的 MAVEN_OPTS，避免把 JDK 17 参数误当成 Maven 命令行选项。流式回归通过消费端确认来控制分片顺序，避免跨秒时误判。
- 上游提交 `fb1313c18628`，兼容分支提交 `2b8e79ef5eeb`。

## 后续开发 · 2026-12-18

- JDK 8 默认 32 个模块分批完成安装，779 项通过，SkillsToolTest 中 1 项跳过。Studio Quarkus 测试进程不再继承构建 JVM 的 MAVEN_OPTS，避免把 JDK 17 参数误当成 Maven 命令行选项。流式回归通过消费端确认来控制分片顺序，避免跨秒时误判。

- JDK 8 默认 32 个模块分批完成安装，779 项通过，SkillsToolTest 中 1 项跳过。Studio Quarkus 测试进程不再继承构建 JVM 的 MAVEN_OPTS，避免把 JDK 17 参数误当成 Maven 命令行选项。

- 开发版 `1.9.14-jdk8-SNAPSHOT` 已同步上游 `fb1313c18`，对接芋道 LangChain4j 1.26.0 和 Spring AI 2.1.2 源码线。回归覆盖工具回合、序列化、嵌套子图恢复和 Skill 文本解析。
- 续接到结束节点时保留父检查点标识。

## 1.9.11-jdk8-20261202
- 目标环境为 Spring Boot 2.7.18 和 JDK 8。
- 升级到 1.9.11，修复嵌套子图恢复，并更新 Jetty Studio 的 CORS 和静态资源处理。
- 上游提交 `898f7e4e4100`，兼容分支提交 `2711592cac17`。

## 1.9.10-jdk8-20261128

- 目标环境为 Spring Boot 2.7.18 和 JDK 8。
- 同步 1.9.10 源码线的上游文档增量。复验芋道 Spring AI 与 LangChain4j 适配器的工具调用、消息序列化及多轮检查点。
- 上游提交 `3179af3f3a38`，兼容分支提交 `8eb59a368e49`。
