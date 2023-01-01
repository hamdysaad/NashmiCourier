package base.shgardi.basestructure.interfaces

interface IRule<T> {

    fun validate(value: T?) : Any?
    fun getMsgStringRes(): Int?
    fun getMsgString(): String?
}