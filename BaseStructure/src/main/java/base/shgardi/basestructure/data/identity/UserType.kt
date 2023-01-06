package base.shgardi.basestructure.data.identity

enum class UserType(val typeName: String, val typeId: Int) {
    USER("user", 1),
    DRIVER("driver", 2),
    ADMIN("admin", 3),
    STORE("store", 5);

    companion object {
        fun getTypeName(typeId: Int): String {
            return when (typeId) {
                USER.typeId -> USER.typeName
                DRIVER.typeId -> DRIVER.typeName
                ADMIN.typeId -> ADMIN.typeName
                STORE.typeId -> STORE.typeName
                else -> {
                    throw IllegalArgumentException("Unknown user type exception")
                }
            }
        }

        fun getType(typeId: Int): UserType {
            return when (typeId) {
                USER.typeId -> USER
                DRIVER.typeId -> DRIVER
                ADMIN.typeId -> ADMIN
                STORE.typeId -> STORE
                else -> {
                    throw IllegalArgumentException("Unknown user type exception")
                }
            }
        }
    }
}


fun UserType.getAppName(): String {
    return when (this) {
        UserType.USER -> "Shgardi User"
        UserType.DRIVER -> "Shgardi Courier"
        UserType.STORE -> "Shgardi Partner"
        else -> {
            ""
        }
    }
}