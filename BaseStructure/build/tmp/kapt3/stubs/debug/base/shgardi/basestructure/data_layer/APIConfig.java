package base.shgardi.basestructure.data_layer;

import java.lang.System;

@kotlin.Metadata(mv = {1, 1, 16}, bv = {1, 0, 3}, k = 1, d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b&\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H&J\u0010\u0010\u0007\u001a\u00020\u00042\u0006\u0010\b\u001a\u00020\tH&J\u0014\u0010\n\u001a\b\u0012\u0004\u0012\u0002H\f0\u000b\"\u0004\b\u0000\u0010\fH&J\b\u0010\r\u001a\u00020\u000eH&J\n\u0010\u000f\u001a\u0004\u0018\u00010\u0010H&J\u0016\u0010\u0011\u001a\u0010\u0012\u0004\u0012\u00020\u000e\u0012\u0004\u0012\u00020\u000e\u0018\u00010\u0012H&\u00a8\u0006\u0013"}, d2 = {"Lbase/shgardi/basestructure/data_layer/APIConfig;", "", "()V", "addOKHttpConfig", "", "client", "Lokhttp3/OkHttpClient$Builder;", "addRetrofitConfig", "retrofitBuilder", "Lretrofit2/Retrofit$Builder;", "getApiService", "Ljava/lang/Class;", "T", "getBaseUrl", "", "getErrorHandler", "Lbase/shgardi/basestructure/interfaces/NetworkErrorHandler;", "getHeaders", "Ljava/util/HashMap;", "BaseStructure_debug"})
public abstract class APIConfig {
    
    @org.jetbrains.annotations.NotNull()
    public abstract java.lang.String getBaseUrl();
    
    @org.jetbrains.annotations.NotNull()
    public abstract <T extends java.lang.Object>java.lang.Class<T> getApiService();
    
    @org.jetbrains.annotations.Nullable()
    public abstract java.util.HashMap<java.lang.String, java.lang.String> getHeaders();
    
    @org.jetbrains.annotations.Nullable()
    public abstract base.shgardi.basestructure.interfaces.NetworkErrorHandler getErrorHandler();
    
    public abstract void addOKHttpConfig(@org.jetbrains.annotations.NotNull()
    okhttp3.OkHttpClient.Builder client);
    
    public abstract void addRetrofitConfig(@org.jetbrains.annotations.NotNull()
    retrofit2.Retrofit.Builder retrofitBuilder);
    
    public APIConfig() {
        super();
    }
}