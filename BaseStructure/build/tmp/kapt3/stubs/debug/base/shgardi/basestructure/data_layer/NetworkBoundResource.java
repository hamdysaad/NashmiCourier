package base.shgardi.basestructure.data_layer;

import java.lang.System;

@kotlin.Metadata(mv = {1, 1, 16}, bv = {1, 0, 3}, k = 1, d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0010\u000b\n\u0002\b\u0003\b&\u0018\u0000*\u0004\b\u0000\u0010\u0001*\u0004\b\u0001\u0010\u00022\u00020\u0003B\r\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u00a2\u0006\u0002\u0010\u0006J\u0012\u0010\u0010\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00028\u00000\u000f0\u0011J\u0014\u0010\u0012\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00028\u00010\u00130\u0011H&J\u0016\u0010\u0014\u001a\u00020\u00152\f\u0010\u0016\u001a\b\u0012\u0004\u0012\u00028\u00000\u0011H\u0002J\u000f\u0010\u0017\u001a\u0004\u0018\u00018\u0000H&\u00a2\u0006\u0002\u0010\tJ\u0010\u0010\u0018\u001a\n\u0012\u0004\u0012\u00028\u0000\u0018\u00010\u0011H\u0014J\b\u0010\u0019\u001a\u00020\u0015H\u0014J\u001b\u0010\u001a\u001a\u00028\u00012\f\u0010\u001b\u001a\b\u0012\u0004\u0012\u00028\u00010\u001cH\u0004\u00a2\u0006\u0002\u0010\u001dJ\u0006\u0010\u001e\u001a\u00020\u0015J\u0015\u0010\u001f\u001a\u00020\u00152\u0006\u0010 \u001a\u00028\u0001H&\u00a2\u0006\u0002\u0010\u000bJ\u0016\u0010!\u001a\u00020\u00152\f\u0010\"\u001a\b\u0012\u0004\u0012\u00028\u00000\u000fH\u0002J\u0017\u0010#\u001a\u00020$2\b\u0010%\u001a\u0004\u0018\u00018\u0000H\u0014\u00a2\u0006\u0002\u0010&R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001e\u0010\u0007\u001a\u0004\u0018\u00018\u0000X\u0086\u000e\u00a2\u0006\u0010\n\u0002\u0010\f\u001a\u0004\b\b\u0010\t\"\u0004\b\n\u0010\u000bR\u001a\u0010\r\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00028\u00000\u000f0\u000eX\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\'"}, d2 = {"Lbase/shgardi/basestructure/data_layer/NetworkBoundResource;", "ResultType", "ResponseType", "", "contextProviders", "Lbase/shgardi/basestructure/data_layer/ContextProviders;", "(Lbase/shgardi/basestructure/data_layer/ContextProviders;)V", "itemsData", "getItemsData", "()Ljava/lang/Object;", "setItemsData", "(Ljava/lang/Object;)V", "Ljava/lang/Object;", "result", "Landroidx/lifecycle/MediatorLiveData;", "Lbase/shgardi/basestructure/data_layer/Resource;", "asLiveData", "Landroidx/lifecycle/LiveData;", "createCall", "Lbase/shgardi/basestructure/data_layer/ApiResponse;", "fetchFromNetwork", "", "dbSource", "getResult", "loadFromDb", "onFetchFailed", "processResponse", "response", "Lbase/shgardi/basestructure/data_layer/ApiSuccessResponse;", "(Lbase/shgardi/basestructure/data_layer/ApiSuccessResponse;)Ljava/lang/Object;", "recreateCall", "saveCallResult", "item", "setValue", "newValue", "shouldFetch", "", "data", "(Ljava/lang/Object;)Z", "BaseStructure_debug"})
public abstract class NetworkBoundResource<ResultType extends java.lang.Object, ResponseType extends java.lang.Object> {
    @org.jetbrains.annotations.Nullable()
    private ResultType itemsData;
    private final androidx.lifecycle.MediatorLiveData<base.shgardi.basestructure.data_layer.Resource<ResultType>> result = null;
    private final base.shgardi.basestructure.data_layer.ContextProviders contextProviders = null;
    
    @org.jetbrains.annotations.Nullable()
    public final ResultType getItemsData() {
        return null;
    }
    
    public final void setItemsData(@org.jetbrains.annotations.Nullable()
    ResultType p0) {
    }
    
    public final void recreateCall() {
    }
    
    private final void setValue(base.shgardi.basestructure.data_layer.Resource<? extends ResultType> newValue) {
    }
    
    private final void fetchFromNetwork(androidx.lifecycle.LiveData<ResultType> dbSource) {
    }
    
    protected void onFetchFailed() {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final androidx.lifecycle.LiveData<base.shgardi.basestructure.data_layer.Resource<ResultType>> asLiveData() {
        return null;
    }
    
    public abstract void saveCallResult(ResponseType item);
    
    @org.jetbrains.annotations.Nullable()
    public abstract ResultType getResult();
    
    protected final ResponseType processResponse(@org.jetbrains.annotations.NotNull()
    base.shgardi.basestructure.data_layer.ApiSuccessResponse<ResponseType> response) {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public abstract androidx.lifecycle.LiveData<base.shgardi.basestructure.data_layer.ApiResponse<ResponseType>> createCall();
    
    protected boolean shouldFetch(@org.jetbrains.annotations.Nullable()
    ResultType data) {
        return false;
    }
    
    @org.jetbrains.annotations.Nullable()
    protected androidx.lifecycle.LiveData<ResultType> loadFromDb() {
        return null;
    }
    
    public NetworkBoundResource(@org.jetbrains.annotations.NotNull()
    base.shgardi.basestructure.data_layer.ContextProviders contextProviders) {
        super();
    }
}