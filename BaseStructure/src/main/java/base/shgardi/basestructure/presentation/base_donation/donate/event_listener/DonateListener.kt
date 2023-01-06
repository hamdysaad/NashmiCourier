package base.shgardi.basestructure.presentation.base_donation.donate.event_listener

interface DonateListener {
    fun donate(isValid: Boolean) {}
    fun notValidAmount()
    fun navigateToWalletCharge()
    fun clearRBFocus()
    fun clearETFocus()
}