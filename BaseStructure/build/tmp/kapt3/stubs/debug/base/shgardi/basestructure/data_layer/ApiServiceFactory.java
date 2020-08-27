package base.shgardi.basestructure.data_layer;

import java.lang.System;

@kotlin.Metadata(mv = {1, 1, 16}, bv = {1, 0, 3}, k = 1, d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\b&\u0018\u0000 \u00032\u00020\u0001:\u0001\u0003B\u0005\u00a2\u0006\u0002\u0010\u0002\u00a8\u0006\u0004"}, d2 = {"Lbase/shgardi/basestructure/data_layer/ApiServiceFactory;", "", "()V", "Companion", "BaseStructure_debug"})
public abstract class ApiServiceFactory {
    @org.jetbrains.annotations.Nullable()
    private static base.shgardi.basestructure.interfaces.NetworkErrorHandler errorHandler;
    public static final base.shgardi.basestructure.data_layer.ApiServiceFactory.Companion Companion = null;
    
    public ApiServiceFactory() {
        super();
    }
    
    @kotlin.Metadata(mv = {1, 1, 16}, bv = {1, 0, 3}, k = 1, d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u0019\u0010\t\u001a\u0002H\n\"\u0004\b\u0000\u0010\n2\u0006\u0010\u000b\u001a\u00020\f\u00a2\u0006\u0002\u0010\rJ\u0014\u0010\u000e\u001a\u00020\u000f2\n\b\u0002\u0010\u000b\u001a\u0004\u0018\u00010\fH\u0002J\u0014\u0010\u0010\u001a\u00020\u00112\n\b\u0002\u0010\u000b\u001a\u0004\u0018\u00010\fH\u0002R\u001c\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0086\u000e\u00a2\u0006\u000e\n\u0000\u001a\u0004\b\u0005\u0010\u0006\"\u0004\b\u0007\u0010\b\u00a8\u0006\u0012"}, d2 = {"Lbase/shgardi/basestructure/data_layer/ApiServiceFactory$Companion;", "", "()V", "errorHandler", "Lbase/shgardi/basestructure/interfaces/NetworkErrorHandler;", "getErrorHandler", "()Lbase/shgardi/basestructure/interfaces/NetworkErrorHandler;", "setErrorHandler", "(Lbase/shgardi/basestructure/interfaces/NetworkErrorHandler;)V", "getService", "T", "apiConfig", "Lbase/shgardi/basestructure/data_layer/APIConfig;", "(Lbase/shgardi/basestructure/data_layer/APIConfig;)Ljava/lang/Object;", "initializeHeaders", "Lokhttp3/Interceptor;", "provideOkHttpClient", "Lokhttp3/OkHttpClient;", "BaseStructure_debug"})
    public static final class Companion {
        
        @org.jetbrains.annotations.Nullable()
        public final base.shgardi.basestructure.interfaces.NetworkErrorHandler getErrorHandler() {
            return null;
        }
        
        public final void setErrorHandler(@org.jetbrains.annotations.Nullable()
        base.shgardi.basestructure.interfaces.NetworkErrorHandler p0) {
        }
        
        public final <T extends java.lang.Object>T getService(@org.jetbrains.annotations.NotNull()
        base.shgardi.basestructure.data_layer.APIConfig apiConfig) {
            return null;
        }
        
        private final okhttp3.OkHttpClient provideOkHttpClient(base.shgardi.basestructure.data_layer.APIConfig apiConfig) {
            return null;
        }
        
        private final okhttp3.Interceptor initializeHeaders(base.shgardi.basestructure.data_layer.APIConfig apiConfig) {
            return null;
        }
        
        private Companion() {
            super();
        }
    }
}