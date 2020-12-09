package com.mnasat.nashmi.courier.newInvoice

class CaseScenarioHandler(var listOfCases: ArrayList<Case> = arrayListOf()) {
    fun shouldShow(): Boolean {
        if (listOfCases.isNullOrEmpty())
            return false

        listOfCases.forEach {
            if (it.condition)
                return true
        }
        return false
    }

    fun getValue(): Any? {
        if (listOfCases.isNullOrEmpty())
            return null

        if(shouldShow())
        listOfCases.forEach {
            if (it.condition) {
                it.callback?.invoke()
                return it.value
            }
        }
        return null
    }
}