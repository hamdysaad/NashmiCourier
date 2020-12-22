package base.shgardi.basestructure.data_layer;

import java.lang.System;

@kotlin.Metadata(mv = {1, 1, 16}, bv = {1, 0, 3}, k = 1, d1 = {"\u0000<\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u000b\n\u0002\b\u0002\b&\u0018\u0000*\u0004\b\u0000\u0010\u0001*\u0004\b\u0001\u0010\u00022\u00020\u0003B\r\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u00a2\u0006\u0002\u0010\u0006J\u000e\u0010\r\u001a\b\u0012\u0004\u0012\u00028\u00010\u000eH&J\u0017\u0010\u000f\u001a\u00020\u00102\b\u0010\u0011\u001a\u0004\u0018\u00018\u0000H\u0002\u00a2\u0006\u0002\u0010\u000bJ\u000f\u0010\u0012\u001a\u0004\u0018\u00018\u0000H&\u00a2\u0006\u0002\u0010\tJ\u000f\u0010\u0013\u001a\u0004\u0018\u00018\u0000H\u0014\u00a2\u0006\u0002\u0010\tJ\b\u0010\u0014\u001a\u00020\u0010H\u0014J\u0016\u0010\u0015\u001a\u00020\u00102\f\u0010\u0016\u001a\b\u0012\u0004\u0012\u00028\u00000\u0017H&J\u001d\u0010\u0018\u001a\u0004\u0018\u00018\u00012\f\u0010\u0019\u001a\b\u0012\u0004\u0012\u00028\u00010\u001aH\u0004\u00a2\u0006\u0002\u0010\u001bJ\u0006\u0010\u001c\u001a\u00020\u0010J\u0017\u0010\u001d\u001a\u00020\u00102\b\u0010\u001e\u001a\u0004\u0018\u00018\u0001H&\u00a2\u0006\u0002\u0010\u000bJ\u0017\u0010\u001f\u001a\u00020 2\b\u0010\u0011\u001a\u0004\u0018\u00018\u0000H\u0014\u00a2\u0006\u0002\u0010!R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001e\u0010\u0007\u001a\u0004\u0018\u00018\u0000X\u0086\u000e\u00a2\u0006\u0010\n\u0002\u0010\f\u001a\u0004\b\b\u0010\t\"\u0004\b\n\u0010\u000b\u00a8\u0006\""}, d2 = {"Lbase/shgardi/basestructure/data_layer/BasicNetworkBoundResource;", "ResultType", "ResponseType", "", "contextProviders", "Lbase/shgardi/basestructure/data_layer/ContextProviders;", "(Lbase/shgardi/basestructure/data_layer/ContextProviders;)V", "itemsData", "getItemsData", "()Ljava/lang/Object;", "setItemsData", "(Ljava/lang/Object;)V", "Ljava/lang/Object;", "createCall", "Lretrofit2/Call;", "fetchFromNetwork", "", "data", "getResult", "loadFromDb", "onFetchFailed", "onResource", "resource", "Lbase/shgardi/basestructure/data_layer/Resource;", "processResponse", "response", "Lretrofit2/Response;", "(Lretrofit2/Response;)Ljava/lang/Object;", "recreateCall", "saveCallResult", "item", "shouldFetch", "", "(Ljava/lang/Object;)Z", "BaseStructure_debug"})
public abstract class BasicNetworkBoundResource<ResultType extends java.lang.Object, ResponseType extends java.lang.Object> {
    @org.jetbrains.annotations.Nullable()
    private ResultType itemsData;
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
    
    private final void fetchFromNetwork(ResultType data) {
    }
    
    public abstract void onResource(@org.jetbrains.annotations.NotNull()
    base.shgardi.basestructure.data_layer.Resource<? extends ResultType> resource);
    
    protected void onFetchFailed() {
    }
    
    public abstract void saveCallResult(@org.jetbrains.annotations.Nullable()
    ResponseType item);
    
    @org.jetbrains.annotations.Nullable()
    public abstract ResultType getResult();
    
    @org.jetbrains.annotations.Nullable()
    protected final ResponseType processResponse(@org.jetbrains.annotations.NotNull()
    retrofit2.Response<ResponseType> response) {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public abstract retrofit2.Call<ResponseType> createCall();
    
    protected boolean shouldFetch(@org.jetbrains.annotations.Nullable()
    ResultType data) {
        return false;
    }
    
    @org.jetbrains.annotations.Nullable()
    protected ResultType loadFromDb() {
        return null;
    }
    
    public BasicNetworkBoundResource(@org.jetbrains.annotations.NotNull()
    base.shgardi.basestructure.data_layer.ContextProviders contextProviders) {
        super();
    }
}