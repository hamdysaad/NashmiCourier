package base.shgardi.basestructure.obserable
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber


private class ShgardiFlowObservable<T> : ShgardiObservable<T> {


    private var flowable : Flow<T>? = null

    private var value: T? = null


    override fun collect(coroutineScope: CoroutineScope, action: (T) -> Unit) {
        Timber.e("flow collect")
        coroutineScope.launch {
            Timber.e("flow coroutineScope $this")
            flowable?.collect {
                action(it)
            }
        }
    }

    override fun collectLatest(coroutineScope: CoroutineScope, action: (T) -> Unit) {
        coroutineScope.launch {
            flowable?.collectLatest {
                action(it)
            }
        }
    }

    fun setFlow(flow: Flow<T>) {
        this.flowable = flow
    }

    fun getFlow() = flowable

    override fun collect(lifecycleOwner: LifecycleOwner, action: (T) -> Unit) {
        collect{
            action(it)
        }
    }


}


fun <T>shgardiFlowObservable(block :  suspend FlowCollector<T>.() -> Unit)  : ShgardiObservable<T> = ShgardiFlowObservable<T>().apply {
    setFlow(flow(block))
}


fun <T>shgardiFlowObservableOf(value : T)  : ShgardiObservable<T> = ShgardiFlowObservable<T>().apply {
    setFlow(flowOf(value))
}