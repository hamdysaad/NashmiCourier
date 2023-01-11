package base.shgardi.basestructure.presentation.base_donation.event_listener

interface DonateListener {
    fun donateNow() {}
    fun donate(isValid: Boolean) {}
    fun notValidAmount()
    fun navigateToWalletCharge()
    fun clearRBFocus()
    fun clearETFocus()
}