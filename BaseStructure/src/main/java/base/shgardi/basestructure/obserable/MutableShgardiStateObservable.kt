package base.shgardi.basestructure.obserable

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

open class MutableShgardiStateObservable<T>(val value : T?) : ShgardiStateObservable<T?> {

    private val stateFlow = MutableStateFlow(value)

    open fun emit(value : T? , coroutineScope: CoroutineScope){
        coroutineScope.launch {
            stateFlow.emit(value)
        }
    }

    override fun collect( coroutineScope: CoroutineScope , action  : (T?) -> Unit ){
        coroutineScope.launch {
            stateFlow.collect { action(it) }
        }
    }

    override fun collectRepeatOnLifecycle(
        coroutineScope: CoroutineScope ,
        lifecycleState : Lifecycle.State  ,
        lifecycleOwner: LifecycleOwner,
        action  : (T?) -> Unit ){
        lifecycleOwner.lifecycleScope.launchWhenResumed {
            stateFlow.collect { action(it) }
        }
    }
}

