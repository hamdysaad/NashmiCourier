package base.shgardi.basestructure.socket

fun interface  SocketMethodObserver<T> {
    fun onChange(data : T)
}