package com.shgardi.courier.talqa.presentation.main

import com.shgardi.basecore.presentation.bases.BaseUiState
import com.shgardi.courier.talqa.dateTimeUtils.toDecimalPoints

data class TalqaMainUiState(
    val program: Program? = null,
    var isHasProgram: Boolean = false
) : BaseUiState() {

    data class Program(
        var programId: Long?,
        private var monthlySalary: Double,
        var startingDate: String,
        var endingDate: String,
        private val totalProgramSalary: Double,
    ){

        fun getTotalProgramSalary(): String{
            return totalProgramSalary.toDecimalPoints()
        }

        fun getMonthlySalary(): String{
            return monthlySalary.toDecimalPoints()
        }

    }

}