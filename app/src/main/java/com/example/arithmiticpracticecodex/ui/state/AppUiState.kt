package com.example.arithmiticpracticecodex.ui.state

data class AppUiState(
    val home: HomeUiState = HomeUiState(),
    val practice: PracticeUiState = PracticeUiState()
)
