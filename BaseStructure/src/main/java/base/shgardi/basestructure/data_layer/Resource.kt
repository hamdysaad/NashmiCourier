package base.shgardi.basestructure.data_layer

import androidx.annotation.StringRes
import base.shgardi.basestructure.R
import base.shgardi.basestructure.data_layer.wrappers.resourceswrapper.ResourcesWrapper

data class Resource<out T>(
    var status: Status,
    val data: T? = null,
    var message: String? = null,
    @StringRes var strRes: Int? = null,
    val dataLayerError: DataLayerError? = null
) {

    fun getErrorMessage(wrapper: ResourcesWrapper): String {
        return when {
            message != null -> message!!
            strRes != null -> wrapper.getString(strRes!!)
            dataLayerError != null -> dataLayerError.getErrorMessage(wrapper)
            else -> wrapper.getString(R.string.anErrorOccured)
        }
    }

    suspend fun <R> map( map: suspend (T) -> R): Resource<R> {
        return if (status == Status.SUCCESS && data != null) success(map(data))
        else Resource(
            status = status,
            message = message,
            strRes = strRes,
            dataLayerError = dataLayerError,
            data = null
        )
    }

    companion object {
        fun <T> success(data: T?): Resource<T> {
            return Resource(
                Status.SUCCESS,
                data,
                null
            )
        }

        fun <T> error(msg: String?, data: T? = null): Resource<T> {
            return Resource(
                status = Status.ERROR,
                data = data,
                message = msg,
                dataLayerError = ErrorString(msg)
            )
        }

        fun <T> error(dataLayerError: DataLayerError, data: T? = null): Resource<T> {
            return Resource(
                status = Status.ERROR,
                data = data,
                dataLayerError = dataLayerError
            )
        }

        fun <T> error(@StringRes strRes: Int, data: T? = null): Resource<T> {
            return Resource(
                status = Status.ERROR,
                data = data,
                strRes = strRes
            )
        }

        fun <T> loading(data: T? = null): Resource<T> {
            return Resource(
                Status.LOADING,
                data,
                null
            )
        }

        fun <T> empty(): Resource<T> {
            return Resource(
                Status.EMPTY,
                null,
                null
            )
        }
    }
}