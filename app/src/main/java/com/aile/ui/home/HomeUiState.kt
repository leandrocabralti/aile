package com.aile.ui.home

import com.aile.ui.common.UiState

data class HomeContent(
    val greetingTarget: String
)

typealias HomeUiState = UiState<HomeContent>
