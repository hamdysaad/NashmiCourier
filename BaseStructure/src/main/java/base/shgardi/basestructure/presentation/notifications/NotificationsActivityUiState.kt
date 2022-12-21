package base.shgardi.basestructure.presentation.notifications


//We don't need loading state here, it will be inside the fragments
//We will not add the error state here, errors will be trigger as events
data class NotificationsActivityUiState(
    val unreadNotificationsCount: Int = 0,
    val unreadInboxCount: Int = 0
)
