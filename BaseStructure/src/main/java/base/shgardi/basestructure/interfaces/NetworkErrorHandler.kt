package base.shgardi.basestructure.interfaces


import timber.log.Timber

/**
 * Created by Your name on 1/28/2020.
 */
interface NetworkErrorHandler {

    fun getErrorFromBody(errorBody: String?): String?


    fun getHttpExceptionError(error: Throwable): String?{
        Timber.e(error)
        return  "An error occurred"
    }
}