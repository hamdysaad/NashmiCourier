package base.shgardi.basestructure.obserable

import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.MutableLiveData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber

open class MutableShgardiObservable<T> : ShgardiObservable<T?> {


    private var action: (() -> Unit)? = null

     private var mutableLiveData =  MutableLiveData<T?>()


    override fun collect(coroutineScope: CoroutineScope, action: (T?) -> Unit) {
        Timber.e("flow collect")
       mutableLiveData.observeForever{
           action(it)
       }
    }

    override fun collectLatest(coroutineScope: CoroutineScope, action: (T?) -> Unit) {
        collect{
            action(it)
        }
    }


    override fun collect(lifecycleOwner: LifecycleOwner, action: (T?) -> Unit) {
       mutableLiveData.observe(lifecycleOwner){
           action(it)
       }
    }

    fun emit(value : T? , coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.Main)){
        mutableLiveData.value = value
    }
}



fun <T>shgardiObservable(action: () -> T?) :  ShgardiObservable<T?> = MutableShgardiObservable<T>().apply{
    emit(action())
}