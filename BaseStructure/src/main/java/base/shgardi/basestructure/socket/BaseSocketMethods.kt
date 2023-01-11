package base.shgardi.basestructure.socket

import kotlinx.coroutines.flow.MutableStateFlow
import timber.log.Timber


abstract class BaseSocketMethods<T , SOCKET : BaseSocket>(val socket: SOCKET) {

   val  stateFlow = MutableStateFlow<T?>(null)

    private val callbacks = mutableListOf<SocketMethodObserver<T>?>()
    private val addFunc = mutableListOf<SocketMethodObserver<T>?>()
    private val addFuncOnce = mutableListOf<SocketMethodObserver<T>?>()

    private val socketSocketListener: (Any?) -> Unit = { jsonObject ->
        val model: T = parseJsonToModel(jsonObject)
        notifyObservers(model)
        stateFlow.value = model
    }

    init {
        initSocketListener()
    }

    private fun initSocketListener() {
        setSocketListener(socketSocketListener , socket)
    }

    abstract fun setSocketListener(socketSocketListener: (Any?) -> Unit, socket: SOCKET)

    abstract fun parseJsonToModel(it: Any?): T

    protected open fun notifyObservers(data: T) {
        try {
            callbacks.clear()
            callbacks.addAll(addFunc)
//            Timber.e("notifyObservers addFunc ${addFunc.size}")
//            Timber.e("notifyObservers callbacks ${callbacks.size}")
            callbacks.forEach { it?.onChange(data) }
            val itr = addFuncOnce.iterator()
            while (itr.hasNext()) {
                itr.next()?.onChange(data)
                itr.remove()
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    fun subscribe(observe: SocketMethodObserver<T>?) {
        addFunc.add(observe)
    }

    fun subscribeOnce(observe: SocketMethodObserver<T>?) {
        addFuncOnce.add(observe)
    }

    fun unsubscribe(observe: SocketMethodObserver<T>?) {
        Timber.e("unsubscribe observe $observe")
        Timber.e("unsubscribe addFunc $addFunc")
        addFunc.remove(observe)
        Timber.e("unsubscribe afte remove addFunc $addFunc")

    }


}