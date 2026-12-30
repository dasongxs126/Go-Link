# 输入框与软键盘协同规则

- 开启 edge-to-edge 的 Compose 页面由宿主或页面容器统一处理底部系统栏与 IME 占位，输入区域自行处理 `imePadding()`，避免重复补偿。 [Compose UI 落地规则](../ui/android-ui-implementation-rules.md)
- 处理输入框与软键盘遮挡问题时，禁止通过固定 `dp` 距离反复试调来适配，不得把某一机型、某一键盘高度下的偏移量作为通用方案。
- 以下 Compose 坐标计算用于标准 Insets/焦点滚动能力无法满足的场景；优先使用系统 IME 避让与 `BringIntoViewRequester`，避免重复补偿。
- 需要手动计算时，以输入框控件本身为锚点：通过 `Modifier.onGloballyPositioned` 与 `boundsInWindow()` 获取目标输入框在窗口内的真实位置，例如输入框底部坐标。
- 使用 `WindowInsets.ime` 获取当前 IME inset；坐标和间距统一换算为 px，并结合实际窗口边界、`adjustResize` 和 Insets 消费情况确定键盘顶部位置。不得将列表底部直接当作窗口底部，也不得对已缩小的可见区域再次扣除 IME 高度。
- 滚动容器的避让距离必须按实时差值计算，例如 `scrollDelta = inputBottom + gapPx - keyboardTop`；仅当 `scrollDelta > 0` 时滚动必要距离，避免过度顶起。
- 键盘避让应作用在承载输入框的滚动内容上，不应默认给整个页面根容器添加 `imePadding()`；页面存在悬浮按钮时，必须先确认悬浮按钮是否需要跟随键盘移动。若产品要求悬浮按钮保持原位并允许被键盘遮挡，则不得让悬浮按钮参与 IME padding。
- 键盘弹起时如需保证输入框完整展示，应动态补充列表底部 spacer，只补充尚未被父容器消费的 IME 遮挡量与设计间距，不得写死大段底部空白。
- 键盘收起后是否恢复原滚动位置，应按页面交互要求明确处理，不能依赖偶然的系统恢复行为。
- 如键盘弹起后的内容已定位到目标区域，且产品要求不可继续上滑，应在对应状态下通过 `NestedScrollConnection` 等方式限制继续向上滚动。
