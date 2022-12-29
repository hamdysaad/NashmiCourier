package base.shgardi.basestructure.base.authentication

import base.shgardi.basestructure.base.authentication.completeProfile.User

interface ShgardiProfilePref {
    fun getUserInfo(): User
    fun setUserInfo(user: User)
    fun clear()
}