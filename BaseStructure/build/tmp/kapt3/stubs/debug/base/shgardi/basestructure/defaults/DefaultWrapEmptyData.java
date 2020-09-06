package base.shgardi.basestructure.defaults;

import java.lang.System;

@kotlin.Metadata(mv = {1, 1, 16}, bv = {1, 0, 3}, k = 1, d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u0012\u0010\u000f\u001a\u00020\u00102\b\u0010\u0011\u001a\u0004\u0018\u00010\u0012H\u0016J\u001c\u0010\u000f\u001a\u00020\u00102\b\u0010\u0011\u001a\u0004\u0018\u00010\u00122\b\u0010\u0013\u001a\u0004\u0018\u00010\u0014H\u0016R\u0011\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u001a\u0010\t\u001a\u00020\nX\u0086\u000e\u00a2\u0006\u000e\n\u0000\u001a\u0004\b\u000b\u0010\f\"\u0004\b\r\u0010\u000e\u00a8\u0006\u0015"}, d2 = {"Lbase/shgardi/basestructure/defaults/DefaultWrapEmptyData;", "Lbase/shgardi/basestructure/interfaces/IWrapEmptyData;", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "getContext", "()Landroid/content/Context;", "databinding", "Lbase/shgardi/basestructure/databinding/DefaultEmptyDataLayoutBinding;", "layoutId", "", "getLayoutId", "()I", "setLayoutId", "(I)V", "addEmptyView", "", "root", "Landroid/view/ViewGroup;", "msge", "", "BaseStructure_debug"})
public final class DefaultWrapEmptyData implements base.shgardi.basestructure.interfaces.IWrapEmptyData {
    private base.shgardi.basestructure.databinding.DefaultEmptyDataLayoutBinding databinding;
    private int layoutId;
    @org.jetbrains.annotations.NotNull()
    private final android.content.Context context = null;
    
    public final int getLayoutId() {
        return 0;
    }
    
    public final void setLayoutId(int p0) {
    }
    
    @java.lang.Override()
    public void addEmptyView(@org.jetbrains.annotations.Nullable()
    android.view.ViewGroup root, @org.jetbrains.annotations.Nullable()
    java.lang.String msge) {
    }
    
    @java.lang.Override()
    public void addEmptyView(@org.jetbrains.annotations.Nullable()
    android.view.ViewGroup root) {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final android.content.Context getContext() {
        return null;
    }
    
    public DefaultWrapEmptyData(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
        super();
    }
}