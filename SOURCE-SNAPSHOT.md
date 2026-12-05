# 本地维护源码同步

- 插件/工程：JiuJiublbl，版本 3.0.6。
- 分线：最新版JiuJiublbl；GitHub分支 `source-sync/20261127-bilibilivideo`。
- 更新日期：2026-12-05（Asia/Shanghai）。修复分支 fix/jiujiublbl-412-20261205，基线56ec77c50f4643f2d281e571e0bdd69ba4059cc3，不宣称完整作者未经修改原始源码。
- 本次仅调整公开视频请求Cookie与HTTP风控错误分类；未更新默认分支或合并上游。仅部署本机测试服，未部署正式服。
- dependencies/libraries/libs等目录内JAR如存在，仅为原工程所需编译输入，不是本次安装成品。缓存、构建输出、日志、数据库与本地密钥不纳入。
- 同步验证：文件与本地选定工程逐字节核对；不以GitHub同步代表重新构建或运行验收。构建方法沿用工程原说明。
