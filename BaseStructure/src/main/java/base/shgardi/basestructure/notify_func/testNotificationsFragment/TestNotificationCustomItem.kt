package base.shgardi.basestructure.notify_func.testNotificationsFragment

data class TestNotificationCustomItem(
    var type: TestNotificationType? = null,
    var status: NotificationStatus? = null
)

sealed class NotificationStatus {
    object StatusPassed : NotificationStatus()
    object StatusPending : NotificationStatus()
    object StatusFailed : NotificationStatus()
}
sealed class TestNotificationType {
    object TokenRegistration : TestNotificationType()
    object TestNotification : TestNotificationType()
    object GooglePlayService : TestNotificationType()
    object DeviceSettings : TestNotificationType()
    object BatteryOptimization : TestNotificationType()
    object DontDisturbMode : TestNotificationType()
}
