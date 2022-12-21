package base.shgardi.basestructure.data_layer

import base.shgardi.basestructure.R

open class ShgardiStatusCallback<T>() {


    private var onLoadingCallback: ((T?) -> Unit)? = null
    private var onSuccussCallback: ((T?) -> Unit)? = null
    private var onErrorCallback: ((DataLayerError) -> Unit)? = null
    private var onErrorWithDataCallback: ((DataLayerError? , T?) -> Unit)? = null

    private var resource: Resource<T?>? = null

    open fun getResource() = resource


    open  fun onLoading(callback: (T?) -> Unit) : ShgardiStatusCallback<T>{
        onLoadingCallback = callback
        if (resource?.status == Status.LOADING)
            onLoadingCallback?.invoke(resource?.data)

        return this
    }


    open  fun onSuccess(callback: (T?) -> Unit) : ShgardiStatusCallback<T>{
        onSuccussCallback = callback
        if (resource?.status == Status.SUCCESS)
            onSuccussCallback?.invoke(resource?.data)

        return this
    }

    open fun onError(callback: (DataLayerError) -> Unit) : ShgardiStatusCallback<T> {
        onErrorCallback = callback
        if (resource?.status == Status.ERROR)
            onErrorCallback?.invoke(resource?.dataLayerError ?: ErrorStringRes(R.string.anErrorOccured))


        return this
    }

    open fun onErrorWithData(callback: (DataLayerError? ,  T?) -> Unit) : ShgardiStatusCallback<T> {
        onErrorWithDataCallback = callback
        if (resource?.status == Status.ERROR)
            onErrorWithDataCallback?.invoke(resource?.dataLayerError ?: ErrorStringRes(R.string.anErrorOccured) , resource?.data)

        return this
    }


    open fun setLoading(data: T? = null) {
        resource = Resource.loading(null)
        onLoadingCallback?.invoke(data)
    }

    fun setSuccess(data: T) {
        resource = Resource.success(data)
        onSuccussCallback?.invoke(data)
    }


    open  fun setError(dataLayerError: DataLayerError?) {
        val error = dataLayerError ?: ErrorStringRes(R.string.anErrorOccured)
        resource = Resource.error(error)
        onErrorCallback?.invoke(error)
    }

    open fun setError(error: Resource<T?>) {
        resource = error
        onErrorWithDataCallback?.invoke(error.dataLayerError, error.data)
    }


    companion object{


        fun <T>loading(): ShgardiStatusCallback<T> {
            return ShgardiStatusCallback<T>().apply {
                setLoading(null)
            }
        }

        fun <T> error(dataLayerError: DataLayerError? = null): ShgardiStatusCallback<T> {
            return ShgardiStatusCallback<T>().apply {
                setError(dataLayerError)
            }
        }

        fun <T> error(error: Resource<T?>): ShgardiStatusCallback<T> {
            return ShgardiStatusCallback<T>().apply {
                setError(error)
            }
        }

        fun <T> success( data : T): ShgardiStatusCallback<T> {
            return ShgardiStatusCallback<T>().apply {
                setSuccess(data)
            }
        }
    }

}