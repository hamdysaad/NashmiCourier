package com.mnasat.nashmi.courier.presentation.splash

import base.shgardi.basestructure.data_layer.models.response.AppVersionResponse


sealed class PrepareAppResultAction


class PrepareAppForceUpdate(val data: AppVersionResponse.Response?) : PrepareAppResultAction()
object PrepareAppLogoutAction : PrepareAppResultAction()
class PrepareAppErrorAction(val message: String?) : PrepareAppResultAction()
class PrepareAppCompleteProfileAction(val mobile: String) : PrepareAppResultAction()
data class PrepareAppSuspendAction(
    val isTempSuspension: Boolean = false,
    val time: Long = 0,
    val reason: String = ""
) : PrepareAppResultAction()

object PrepareAppCreatePasswordAction : PrepareAppResultAction()
object PrepareAppCreateOpenHomeAction : PrepareAppResultAction()
object PrepareAppLoadingAction : PrepareAppResultAction()
object PrepareAppChangePassword : PrepareAppResultAction()

