package com.shgardi.courier.talqa.main

data class TalqaMainUiState(
    var programId: Int?,
    var monthlySalary: String,
    var startingDate: String,
    var endingDate: String,
    val totalProgramSalary: Int,
    var isHasProgram: Boolean = false
)