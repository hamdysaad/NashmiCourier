package base.shgardi.basestructure.defaults;

import java.lang.System;

@kotlin.Metadata(mv = {1, 1, 16}, bv = {1, 0, 3}, k = 1, d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0007\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\u0018\u00002\u00020\u0001B\u0019\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u00a2\u0006\u0002\u0010\u0006J$\u0010\u0013\u001a\u00020\u00142\b\u0010\u0015\u001a\u0004\u0018\u00010\u00162\b\u0010\u0017\u001a\u0004\u0018\u00010\u00052\u0006\u0010\u0018\u001a\u00020\u0019H\u0016R\u0011\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u0010\u0010\t\u001a\u0004\u0018\u00010\nX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u001a\u0010\u000b\u001a\u00020\fX\u0086\u000e\u00a2\u0006\u000e\n\u0000\u001a\u0004\b\r\u0010\u000e\"\u0004\b\u000f\u0010\u0010R\u0013\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0012\u00a8\u0006\u001a"}, d2 = {"Lbase/shgardi/basestructure/defaults/DefaultWrapError;", "Lbase/shgardi/basestructure/interfaces/IWrapError;", "context", "Landroid/content/Context;", "retryText", "", "(Landroid/content/Context;Ljava/lang/String;)V", "getContext", "()Landroid/content/Context;", "databinding", "Lbase/shgardi/basestructure/databinding/DefaultErrorLayoutBinding;", "layoutId", "", "getLayoutId", "()I", "setLayoutId", "(I)V", "getRetryText", "()Ljava/lang/String;", "addErrorView", "", "root", "Landroid/view/ViewGroup;", "msge", "onRetryClick", "Lbase/shgardi/basestructure/interfaces/OnRetryClick;", "BaseStructure_debug"})
public final class DefaultWrapError implements base.shgardi.basestructure.interfaces.IWrapError {
    private base.shgardi.basestructure.databinding.DefaultErrorLayoutBinding databinding;
    private int layoutId;
    @org.jetbrains.annotations.NotNull()
    private final android.content.Context context = null;
    @org.jetbrains.annotations.Nullable()
    private final java.lang.String retryText = null;
    
    public final int getLayoutId() {
        return 0;
    }
    
    public final void setLayoutId(int p0) {
    }
    
    @java.lang.Override()
    public void addErrorView(@org.jetbrains.annotations.Nullable()
    android.view.ViewGroup root, @org.jetbrains.annotations.Nullable()
    java.lang.String msge, @org.jetbrains.annotations.NotNull()
    base.shgardi.basestructure.interfaces.OnRetryClick onRetryClick) {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final android.content.Context getContext() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.String getRetryText() {
        return null;
    }
    
    public DefaultWrapError(@org.jetbrains.annotations.NotNull()
    android.content.Context context, @org.jetbrains.annotations.Nullable()
    java.lang.String retryText) {
        super();
    }
}