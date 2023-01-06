package base.shgardi.basestructure.presentation.rate

sealed class RateOrderEvents {

    object BACK : RateOrderEvents()
    object NEXT : RateOrderEvents()
    data class DISMISS(val isRated: Boolean = false) : RateOrderEvents()
}
