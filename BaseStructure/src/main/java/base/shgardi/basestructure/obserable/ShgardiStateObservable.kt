package base.shgardi.basestructure.obserable

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

interface ShgardiStateObservable<T> {

    fun collect(coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.Main), action : (T) -> Unit)
    fun collectRepeatOnLifecycle(
        coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.Main),
        lifecycleState : Lifecycle.State = Lifecycle.State.STARTED,
        lifecycleOwner: LifecycleOwner,
        action  : (T) -> Unit  )
}