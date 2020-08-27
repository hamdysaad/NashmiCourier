package base.shgardi.basestructure.interfaces;

import java.lang.System;

/**
 * Created by Your name on 1/28/2020.
 */
@kotlin.Metadata(mv = {1, 1, 16}, bv = {1, 0, 3}, k = 1, d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\u0003\n\u0000\bf\u0018\u00002\u00020\u0001J\u0014\u0010\u0002\u001a\u0004\u0018\u00010\u00032\b\u0010\u0004\u001a\u0004\u0018\u00010\u0003H&J\u0012\u0010\u0005\u001a\u0004\u0018\u00010\u00032\u0006\u0010\u0006\u001a\u00020\u0007H\u0016\u00a8\u0006\b"}, d2 = {"Lbase/shgardi/basestructure/interfaces/NetworkErrorHandler;", "", "getErrorFromBody", "", "errorBody", "getHttpExceptionError", "error", "", "BaseStructure_debug"})
public abstract interface NetworkErrorHandler {
    
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.String getErrorFromBody(@org.jetbrains.annotations.Nullable()
    java.lang.String errorBody);
    
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.String getHttpExceptionError(@org.jetbrains.annotations.NotNull()
    java.lang.Throwable error);
    
    /**
     * Created by Your name on 1/28/2020.
     */
    @kotlin.Metadata(mv = {1, 1, 16}, bv = {1, 0, 3}, k = 3)
    public final class DefaultImpls {
        
        @org.jetbrains.annotations.Nullable()
        public static java.lang.String getHttpExceptionError(base.shgardi.basestructure.interfaces.NetworkErrorHandler $this, @org.jetbrains.annotations.NotNull()
        java.lang.Throwable error) {
            return null;
        }
    }
}