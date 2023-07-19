package com.shgardi.courier.talqa.presentation.main

import com.shgardi.basecore.presentation.bases.BaseUiState

data class TalqaMainUiState(
    var programId: Int?,
    var monthlySalary: String,
    var startingDate: String,
    var endingDate: String,
    val totalProgramSalary: Int,
    var isHasProgram: Boolean = false
): BaseUiState()