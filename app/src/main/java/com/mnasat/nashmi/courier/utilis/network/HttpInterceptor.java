package com.mnasat.nashmi.courier.utilis.network;

import android.os.ConditionVariable;
import android.support.annotation.NonNull;
import android.text.TextUtils;

import com.appizona.yehiahd.fastsave.FastSave;
import com.mnasat.nashmi.courier.utilis.ConstantsKt;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.util.concurrent.atomic.AtomicBoolean;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

import static com.mnasat.nashmi.courier.utilis.ConstantsKt.USER_ACCESS_TOKEN;
import static com.mnasat.nashmi.courier.utilis.LocalizationUtilsKt.getAppLanguage;
import static com.mnasat.nashmi.courier.utilis.RefreshTokenUtilsKt.logOut;
import static com.mnasat.nashmi.courier.utilis.RefreshTokenUtilsKt.refreshToken;

public class HttpInterceptor implements Interceptor {

    // these two static variables serve for the pattern to refresh a token
    private final static ConditionVariable LOCK = new ConditionVariable(true);
    private static final AtomicBoolean mIsRefreshing = new AtomicBoolean(false);
    private static final long REFRESH_WAIT_TIMEOUT = 2000;
    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request request = chain.request();
        Request newRequest = request.newBuilder()
                .addHeader("Authorization", "Bearer " + FastSave.getInstance().getString(USER_ACCESS_TOKEN, ""))
                .addHeader("Accept-Language", getAppLanguage())
                .build();
        // 1. sign this request


        // 2. proceed with the request
        Response response = chain.proceed(request);

        // 3. check the response: have we got a 401?
        if (response.code() == HttpURLConnection.HTTP_UNAUTHORIZED) {

            if (!TextUtils.isEmpty(FastSave.getInstance().getString(USER_ACCESS_TOKEN,""))) {
                /*
                 *  Because we send out multiple HTTP requests in parallel, they might all list a 401 at the same time.
                 *  Only one of them should refresh the token, because otherwise we'd refresh the same token multiple times
                 *  and that is bad. Therefore we have these two static objects, a ConditionVariable and a boolean. The
                 *  first thread that gets here closes the ConditionVariable and changes the boolean flag.
                 */
                if (mIsRefreshing.compareAndSet(false, true)) {
                    LOCK.close();

                    /* we're the first here. let's refresh this token.
                     *  it looks like our token isn't valid anymore.
                     *  REFRESH the actual token here
                     */
                    refreshToken();
                    LOCK.open();
                    mIsRefreshing.set(false);
                } else {
                    // Another thread is refreshing the token for us, let's wait for it.
                    boolean conditionOpened = LOCK.block(REFRESH_WAIT_TIMEOUT);

                    // If the next check is false, it means that the timeout expired, that is - the refresh
                    // stuff has failed.
                    if (conditionOpened) {

                        // another thread has refreshed this for us! thanks!
                        // sign the request with the new token and proceed
                        // return the outcome of the newly signed request
                        response = chain.proceed(newRequest);
                    }
                }
            }
        }

        // check if still unauthorized (i.e. refresh failed)
        if (response.code() == HttpURLConnection.HTTP_UNAUTHORIZED) {
            // clean your access token and prompt for request again.
            logOut();
        }

        // returning the response to the original request
        return response;
    }
}
