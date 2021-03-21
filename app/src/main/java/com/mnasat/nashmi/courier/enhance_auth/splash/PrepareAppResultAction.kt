package com.mnasat.nashmi.courier.enhance_auth.splash

import com.mnasat.nashmi.courier.model.appVersion.AppVersionResponse


sealed class PrepareAppResultAction


class PrepareAppForceUpdate(val data: AppVersionResponse.Response?) : PrepareAppResultAction()
class PrepareAppLogoutAction() : PrepareAppResultAction()
class PrepareAppErrorAction(val message: String?) : PrepareAppResultAction()
class PrepareAppCompleteProfileAction(val mobile: String) : PrepareAppResultAction()
class PrepareAppSuspendAction() : PrepareAppResultAction()
class PrepareAppCreatePasswordAction() : PrepareAppResultAction()
class PrepareAppCreateOpenHomeAction() : PrepareAppResultAction()
class PrepareAppLoadingAction() : PrepareAppResultAction()

