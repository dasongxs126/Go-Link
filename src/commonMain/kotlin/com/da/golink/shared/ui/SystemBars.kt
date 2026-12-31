package com.da.golink.shared.ui

import androidx.compose.runtime.Composable

/** 由平台同步系统栏图标明暗，系统栏背景由全屏页面内容承接。 */
@Composable
internal expect fun ApplySystemBars(dark: Boolean)
