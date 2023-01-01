package base.shgardi.basestructure.data_layer


abstract class BaseResponseModel {

    abstract fun getSuccess(): Any?
    abstract fun getError(): String?
    abstract fun isEmpty(): Boolean?
    abstract fun isError(): Boolean
    abstract fun getMessageError(): String?
}