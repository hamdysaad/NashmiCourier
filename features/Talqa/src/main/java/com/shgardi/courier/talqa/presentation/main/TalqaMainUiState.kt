package com.shgardi.courier.talqa.presentation.main

import com.shgardi.base.utils.exts.toDecimalPoints
import com.shgardi.basecore.presentation.bases.BaseUiState

data class TalqaMainUiState(
    val program: Program? = null,
    var isHasProgram: Boolean = false
) : BaseUiState() {

    data class Program(
        var programId: Long?,
        private var monthlySalary: Double,
        var startingDate: String,
        var endingDate: String,
    ) {

        fun getMonthlySalary(): String {
            return monthlySalary.toDecimalPoints()
        }

    }

}