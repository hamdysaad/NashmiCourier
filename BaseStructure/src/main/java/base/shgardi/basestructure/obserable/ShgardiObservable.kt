package base.shgardi.basestructure.obserable

import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

interface ShgardiObservable<T> {

    fun collect(lifecycleOwner: LifecycleOwner , action: (T) -> Unit)
    fun collect(coroutineScope: CoroutineScope  = CoroutineScope(Dispatchers.Main), action: (T) -> Unit)
    fun collectLatest(coroutineScope: CoroutineScope  = CoroutineScope(Dispatchers.Main), action: (T) -> Unit)
}


