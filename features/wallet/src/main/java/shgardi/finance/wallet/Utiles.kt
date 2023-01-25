package shgardi.finance.wallet

fun hideBankAccountNumber(number: String): String {
    if (number.isNullOrBlank())
        return ""

    var finalText = ""
    try {
        var hidden = ""
        for (i in 0 until (number.length - 4)) {
            hidden += "*"
        }
        finalText = hidden + number.takeLast(4)
    } catch (e: Exception) {
        finalText = ""
    }
    return finalText
}


const val BANK_ACCOUNTS = 1
const val SELECT_BANK_ACCOUNT_WITH_DRAW = 2

