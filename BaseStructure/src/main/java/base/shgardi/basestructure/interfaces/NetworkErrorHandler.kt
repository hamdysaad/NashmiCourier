package base.shgardi.basestructure.interfaces


import base.shgardi.basestructure.R
import base.shgardi.basestructure.data_layer.ErrorStringRes
import timber.log.Timber
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * Created by Your name on 1/28/2020.
 */
interface NetworkErrorHandler {

    fun getErrorFromBody(errorBody: String?): String?


    fun getHttpExceptionError(error: Throwable): String?{
        Timber.e(error)
        return  "An error occurred"
    }



    companion object{


        fun getHttpExceptionError(t : Throwable): ErrorStringRes {


            val strRes =  when(t) {

                is SocketTimeoutException -> R.string.no_connection_error_message
                is UnknownHostException -> R.string.no_connection_error_message
                is IOException -> R.string.no_connection_error_message

                else -> R.string.anErrorOccured
            }

            return ErrorStringRes(strRes)
        }
    }
}