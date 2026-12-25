# 定心 (DingXinApp)

极简、清冷风的本地坚持记录 Android 应用（Kotlin + Jetpack Compose + SQLite）。

## 功能特点

- **打卡**：专注今日操作，展示当前连续天数、本周破戒容错额度（周一至周日）以及「今日守住 / 破戒」操作。
- **记录**：集中查看项目统计（当前连续 / 历史最长 / 累计守住 / 累计破戒）、月历视图及本月记录，支持回溯编辑。
- **每周一次破戒容错**：自然周（周一至周日）内首次破戒保留连续天数，第 2 次起中断连续并保留历史最长纪录。
- **纯本地存储**：使用本地 SQLite（`dingxin.db`），无需登录或联网。

## 技术栈

- Kotlin 1.9.24
- Jetpack Compose (BOM 2024.06.00) & Material 3
- Android Gradle Plugin 8.3.2 / Compile SDK 34 / Min SDK 26
- SQLiteOpenHelper & JUnit 4
