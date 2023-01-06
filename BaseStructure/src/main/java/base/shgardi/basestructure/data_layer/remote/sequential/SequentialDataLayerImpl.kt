package base.shgardi.basestructure.data_layer.remote.sequential

import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.auth.Auth
import base.shgardi.basestructure.data_layer.BaseResponseModel
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.domain.usecaes.authentication.RefreshTokenUseCase
import kotlinx.coroutines.delay
import retrofit2.HttpException
import timber.log.Timber
import java.net.SocketException

abstract class SequentialDataLayerImpl<RESPONSE : BaseResponseModel?> :
    SequentialDataLayer<RESPONSE, RESPONSE>() {

    private val refreshTokenUseCase = RefreshTokenUseCase.getInstance()
    private val shgardiAuthenticate = Auth.getInstance()

    override suspend fun getResult(): Resource<RESPONSE> {
        var resource: Resource<RESPONSE> = Resource.error(R.string.anErrorOccured, null)
        try {
            while (refreshTokenUseCase?.isRefreshingToken() == true) delay(200L)
            val response = fetchData()
            resource = if (response?.isError() == true) {
                Resource.error(response.getMessageError())
            } else {
                Resource.success(response)
            }
            return resource
        } catch (ex: HttpException) {
            ex.printStackTrace()
            if (ex.code() == 401
                && shgardiAuthenticate?.isHasAccessTokenAndRefreshToken() == true
            ) {
                if (refreshTokenUseCase?.invoke()?.status == Status.SUCCESS)
                    return getResult()
            }

            val error = onError(ex)
            if (error != null)
                return error

            val errorBody = ex.response()?.errorBody()
            Timber.e("errorBody : $errorBody")

            resource = if (errorBody != null) {
                val errorMessage = onFetchErrorFromBody(errorBody.string())
                Timber.e("errorMessage $errorMessage")
                Resource.error(errorMessage.takeIf { it.isNullOrEmpty().not() })
            } else {
                val errorMessage = onFetchFailure(Throwable(ex))
                Resource.error(errorMessage)
            }

            return resource

        } catch (socketException: SocketException) {
            val errorMessage = onFetchFailure(Throwable(socketException))
            resource = Resource.error(errorMessage)
            return resource
        } catch (exception: Exception) {
            exception.printStackTrace()
        }

        return resource
    }
}