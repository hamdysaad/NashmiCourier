package base.shgardi.basestructure.data_layer.wrappers.contextwrapper

/**
 * We use this Context wrapper to a common context holder, to do any action need the context in data or domain layer.
 */
@Deprecated("Will be deleted soon")
interface ShgardiContextWrapper {

    fun isInternetConnected(): Boolean
}