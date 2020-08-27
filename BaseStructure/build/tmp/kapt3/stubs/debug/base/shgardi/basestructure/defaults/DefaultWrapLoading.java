package base.shgardi.basestructure.defaults;

import java.lang.System;

@kotlin.Metadata(mv = {1, 1, 16}, bv = {1, 0, 3}, k = 1, d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u0012\u0010\u000f\u001a\u00020\u00102\b\u0010\u0011\u001a\u0004\u0018\u00010\u0012H\u0016R\u0011\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006R\u001a\u0010\u0007\u001a\u00020\bX\u0086\u000e\u00a2\u0006\u000e\n\u0000\u001a\u0004\b\t\u0010\n\"\u0004\b\u000b\u0010\fR\u0010\u0010\r\u001a\u0004\u0018\u00010\u000eX\u0082\u000e\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0013"}, d2 = {"Lbase/shgardi/basestructure/defaults/DefaultWrapLoading;", "Lbase/shgardi/basestructure/interfaces/IWrapLoading;", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "getContext", "()Landroid/content/Context;", "layoutIdLoading", "", "getLayoutIdLoading", "()I", "setLayoutIdLoading", "(I)V", "loadingView", "Landroid/view/View;", "addLoadingView", "", "root", "Landroid/view/ViewGroup;", "BaseStructure_debug"})
public final class DefaultWrapLoading implements base.shgardi.basestructure.interfaces.IWrapLoading {
    private android.view.View loadingView;
    private int layoutIdLoading;
    @org.jetbrains.annotations.NotNull()
    private final android.content.Context context = null;
    
    public final int getLayoutIdLoading() {
        return 0;
    }
    
    public final void setLayoutIdLoading(int p0) {
    }
    
    @java.lang.Override()
    public void addLoadingView(@org.jetbrains.annotations.Nullable()
    android.view.ViewGroup root) {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final android.content.Context getContext() {
        return null;
    }
    
    public DefaultWrapLoading(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
        super();
    }
}