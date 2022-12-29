package base.shgardi.basestructure.data_layer

import android.content.Context
import base.shgardi.basestructure.R
import base.shgardi.basestructure.data.service.response.BaseApiResponse
import base.shgardi.basestructure.data_layer.wrappers.resourceswrapper.ResourcesWrapper
import com.google.gson.Gson
import okhttp3.ResponseBody

sealed class DataLayerError {

    fun getMessage(context: Context?): String? {
        return getErrorMessage(this, context)
    }

    fun getErrorMessage(wrapper: ResourcesWrapper): String {
        return when (this) {
            is ErrorString -> this.message ?: wrapper.getString(R.string.anErrorOccured)
            is ErrorStringRes -> wrapper.getString(this.stringRes)
            else -> wrapper.getString(R.string.anErrorOccured)
        }
    }

    companion object {

        fun getErrorMessage(error: DataLayerError?, context: Context?): String? {
            return (when (error) {
                        is ErrorString -> error.message
                        is ErrorStringRes -> context?.getString(error.stringRes)
                        else -> null
                    })?: context?.getString(R.string.anErrorOccured)
        }

        fun create(error: String?): DataLayerError {
            return if (error != null) ErrorString(error)
            else ErrorStringRes(R.string.anErrorOccured)
        }


        fun createFromErrorBody(errorBody: ResponseBody?): DataLayerError {
            return if (errorBody == null) ErrorStringRes(R.string.anErrorOccured)
            else try {
                val errorString = errorBody.string()
                val errorResponse: BaseApiResponse<*>? =
                    Gson().fromJson(errorString, BaseApiResponse::class.java)
                ErrorString(errorResponse?.message)
            } catch (ignored: Exception) {
                ErrorStringRes(R.string.anErrorOccured)
            }
        }

    }
}


class ErrorNull() : DataLayerError()
class ErrorString(val message: String?) : DataLayerError()
class ErrorStringRes(val stringRes: Int) : DataLayerError()

