package com.shgardi.courier.talqa.presentation.main

import com.shgardi.basecore.presentation.bases.BaseUiState

data class TalqaMainUiState(
    val program: Program? = null,
    var isHasProgram: Boolean = false
) : BaseUiState() {

    data class Program(
        var programId: Long?,
        var monthlySalary: String,
        var startingDate: String,
        var endingDate: String,
    ) {
//
//        fun getMonthlySalary(): String {
//            return monthlySalary
//        }

    }

}