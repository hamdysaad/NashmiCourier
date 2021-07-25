package com.mnasat.nashmi.courier.presentation.splash

import com.mnasat.nashmi.courier.model.appVersion.AppVersionResponse


sealed class PrepareAppResultAction


class PrepareAppForceUpdate(val data: AppVersionResponse.Response?) : PrepareAppResultAction()
object PrepareAppLogoutAction : PrepareAppResultAction()
class PrepareAppErrorAction(val message: String?) : PrepareAppResultAction()
class PrepareAppCompleteProfileAction(val mobile: String) : PrepareAppResultAction()
object PrepareAppSuspendAction : PrepareAppResultAction()
object PrepareAppCreatePasswordAction : PrepareAppResultAction()
object PrepareAppCreateOpenHomeAction : PrepareAppResultAction()
object PrepareAppLoadingAction : PrepareAppResultAction()
object PrepareAppChangePassword : PrepareAppResultAction()

