package com.mnasat.nashmi.courier.data.remote

import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import org.koin.core.KoinComponent
import timber.log.Timber

class LimitApiInterceptor  constructor(val array  : Array<LimitModel>) : Interceptor, KoinComponent {


    val map = HashMap<String , CountDownTimerModel?>()


    @Synchronized
    override fun intercept(chain: Interceptor.Chain): Response {

        val request = chain.request() //original request

        Timber.e(request.url.toString())
        Timber.e(request.url.toUrl().path)

        val limitModel = containPath(request.url.toString())

        if( limitModel != null && isLimmited(request.url.toString() , limitModel) ){

            Timber.e("LIMITED ")

            return Response.Builder()
                    .request(request)
                    .body(ResponseBody.create("text/json".toMediaTypeOrNull(), "{}"))
                    .protocol(Protocol.HTTP_1_1)
                    .code(204)
                    .message("you exceeded the limit requests")
                    .build()
        }

        return chain.proceed(request)
    }

    private fun containPath(path: String): LimitModel? {

        array.forEach {

            if(path.contains(it.path)) return it
        }

        return null
    }

    private fun isLimmited(path: String, limitModel: LimitModel): Boolean {



        if( map[path] == null) {

            var cd : CountDownTimer

            Handler(Looper.getMainLooper()).post {

                cd = object : CountDownTimer(limitModel.duration , 1 * 1000L){
                    override fun onTick(p0: Long) {
                       // Timber.e("onTick p0 = $p0")
                    }

                    override fun onFinish() {
                        map[path] = null
                    }
                }

                map[path] = CountDownTimerModel(cd , 0)
                map[path]?.cd?.start()
            }
            map[path]?.incrementCount()

            return false
        }


        return if((map[path]?.count ?: 0) < limitModel.limit){
            map[path]?.incrementCount()
            false

        }else true

    }

}

class CountDownTimerModel(var cd :  CountDownTimer , var count : Int){

    fun incrementCount() {count++}
}

class LimitModel (val path : String , val limit : Int ,val duration : Long)