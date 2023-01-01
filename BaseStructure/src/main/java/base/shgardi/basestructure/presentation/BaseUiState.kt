package base.shgardi.basestructure.presentation

import androidx.annotation.StringRes
import androidx.databinding.Observable
import androidx.databinding.PropertyChangeRegistry
import base.shgardi.basestructure.R

open class BaseUiState(
    open val isLoading: Boolean = false,
    open val isError: Boolean = false,
    open val errorMessage: String? = null,
    @StringRes open val errorResId: Int = R.string.anErrorOccured
) : Observable {
    open val callbacks: PropertyChangeRegistry = PropertyChangeRegistry()
    override fun addOnPropertyChangedCallback(
        callback: Observable.OnPropertyChangedCallback
    ) {
        callbacks.add(callback)
    }

    override fun removeOnPropertyChangedCallback(
        callback: Observable.OnPropertyChangedCallback
    ) {
        callbacks.remove(callback)
    }

    /**
     * Notifies observers that all properties of this instance have changed.
     */
    fun notifyChange() {
        callbacks.notifyCallbacks(this, 0, null)
    }

    /**
     * Notifies observers that a specific property has changed. The getter for the
     * property that changes should be marked with the @Bindable annotation to
     * generate a field in the BR class to be used as the fieldId parameter.
     *
     * @param fieldId The generated BR id for the Bindable field.
     */
    fun notifyPropertyChanged(fieldId: Int) {
        callbacks.notifyCallbacks(this, fieldId, null)
    }
}