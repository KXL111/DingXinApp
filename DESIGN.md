# 定心界面规范

首页只回答今天要守住什么、还有几项、怎样确认。历史查看与统计放在记录页，保留每个习惯自己的颜色。

## 颜色与排版

- 使用 `ui/theme/Color.kt` 的暖白 BgFrost、白色 CardSurface、蓝灰 SlatePrimary 和 InkObsidian。待确认用习惯浅色，确认后使用实色、勾和文字。容错用琥珀，连续中断用暗红，并写明状态。
- 主标题 27sp，习惯名与月份 18sp，连续天数 26sp，辅助说明 13sp。数字使用等宽数字特性。说明最多两行，编辑、撤销及补记入口保持可见。
- 主页面左右 20dp，顶部 24dp，卡片间距 16dp，按 4dp 递增。卡片采用 MaterialTheme.shapes.large，操作按钮用 small。主操作高 48dp。保留日历四种记录图例。

## 交互与检查

- 点按切页 125ms，滑动吸附 130ms。底栏指示器在绘制阶段跟手，面板进入 160ms、退出 115ms。状态变化以文字和颜色表达，无持续装饰动画。
- 修改后运行 `gradle :app:testFastUnitTest :app:assembleFast`。模拟器检查空列表、长名称、多习惯、确认与撤销、破戒记录、月历和新增面板。用独立演示数据验证写操作。
- 同设备同数据先预热，再运行 `adb shell dumpsys gfxinfo com.dingxin.streak reset`，重复底栏切换、横滑和面板开合。对比截图、帧耗时中位数、P90 和慢帧比例。
