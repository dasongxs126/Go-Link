package com.da.golink.camera.model

/** 演示机身及其在连接面板中使用的资料。 */
internal enum class Body(val title: String, val battery: Int, val lens: String, val shutter: String) {
    Z8("Nikon Z8", 86, "Z 24–70mm f/2.8 S", "8,214"),
    Zf("Nikon Zf", 62, "Z 40mm f/2", "3,082"),
    Z6("Nikon Z6Ⅲ", 75, "Z 50mm f/1.8 S", "1,562"),
    Z9("Nikon Z9", 94, "Z 70–200mm f/2.8 S", "6,720"),
}

/** 相机热点和加入局域网是两种不同的 Wi-Fi 连接方式。 */
internal enum class LinkMode(val label: String) {
    AP("Wi-Fi AP"),
    STA("Wi-Fi STA"),
    USB("USB"),
}

/** 界面中的样片编号对应相机卡上的文件。 */
internal data class Photo(val body: Body, val id: Int) {
    val format = when (id % 6) {
        1, 4 -> "RAW"
        5 -> "MOV"
        else -> "JPG"
    }
    val name = "DSC_${8421 - id}.${if (format == "RAW") "NEF" else format}"
}

/** 每次启动恢复样例数据，所有偏好和操作只在当前会话生效。 */
internal data class CameraUiState(
    val current: Body? = Body.Z8,
    val history: List<Body> = listOf(Body.Z8, Body.Zf, Body.Z6),
    val channel: LinkMode = LinkMode.AP,
    val local: Set<Photo> = listOf(2, 5, 7, 10).map { Photo(Body.Z8, it) }.toSet(),
    val captures: Map<Body, Int> = emptyMap(),
    val queue: List<Photo> = emptyList(),
    val progress: Int = 0,
    val paused: Boolean = false,
    val interrupted: Boolean = false,
    val preferences: Map<String, String> = emptyMap(),
    val exposure: Map<String, String> = emptyMap(),
    val presets: List<Map<String, String>> = emptyList(),
)
