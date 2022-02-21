package base.shgardi.basestructure.app_base;

import java.lang.System;

@kotlin.Metadata(mv = {1, 1, 16}, bv = {1, 0, 3}, k = 1, d1 = {"\u00006\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0005\n\u0002\u0010 \n\u0000\b&\u0018\u0000*\u0004\b\u0000\u0010\u0001*\b\b\u0001\u0010\u0002*\u00020\u00032\u000e\u0012\u0004\u0012\u0002H\u0001\u0012\u0004\u0012\u0002H\u00020\u0004B5\u0012\b\u0010\u0005\u001a\u0004\u0018\u00010\u0006\u0012$\b\u0002\u0010\u0007\u001a\u001e\u0012\u0018\u0012\u0016\u0012\u0004\u0012\u00028\u0000\u0018\u00010\tj\n\u0012\u0004\u0012\u00028\u0000\u0018\u0001`\n\u0018\u00010\b\u00a2\u0006\u0002\u0010\u000bJ\u0012\u0010\u0012\u001a\f\u0012\u0006\u0012\u0004\u0018\u00018\u0000\u0018\u00010\u0013H\u0016R\u0016\u0010\f\u001a\u0004\u0018\u00010\r8VX\u0096\u0004\u00a2\u0006\u0006\u001a\u0004\b\u000e\u0010\u000fR\u0016\u0010\u0010\u001a\u0004\u0018\u00010\r8VX\u0096\u0004\u00a2\u0006\u0006\u001a\u0004\b\u0011\u0010\u000f\u00a8\u0006\u0014"}, d2 = {"Lbase/shgardi/basestructure/App_base/AppBaseRVAdapter;", "T", "BINDING", "Landroidx/databinding/ViewDataBinding;", "Lbase/shgardi/basestructure/base/BaseRVAdapter;", "context", "Landroid/content/Context;", "resource", "Lbase/shgardi/basestructure/data_layer/Resource;", "Ljava/util/ArrayList;", "Lkotlin/collections/ArrayList;", "(Landroid/content/Context;Lbase/shgardi/basestructure/data_layer/Resource;)V", "errorMessage", "", "getErrorMessage", "()Ljava/lang/String;", "retryAgainText", "getRetryAgainText", "getItems", "", "BaseStructure_debug"})
public abstract class AppBaseRVAdapter<T extends java.lang.Object, BINDING extends androidx.databinding.ViewDataBinding> extends base.shgardi.basestructure.base.BaseRVAdapter<T, BINDING> {
    
    @org.jetbrains.annotations.Nullable()
    @java.lang.Override()
    public java.lang.String getErrorMessage() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    @java.lang.Override()
    public java.lang.String getRetryAgainText() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    @java.lang.Override()
    public java.util.List<T> getItems() {
        return null;
    }
    
    public AppBaseRVAdapter(@org.jetbrains.annotations.Nullable()
    android.content.Context context, @org.jetbrains.annotations.Nullable()
    base.shgardi.basestructure.data_layer.Resource<? extends java.util.ArrayList<T>> resource) {
        super(null, null);
    }
}