package base.shgardi.basestructure.App_base.toolbar;

import java.lang.System;

@kotlin.Metadata(mv = {1, 1, 16}, bv = {1, 0, 3}, k = 1, d1 = {"\u00006\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0010\u000e\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\b&\u0018\u0000*\b\b\u0000\u0010\u0001*\u00020\u00022\b\u0012\u0004\u0012\u0002H\u00010\u0003B\u0005\u00a2\u0006\u0002\u0010\u0004J\n\u0010\u0014\u001a\u0004\u0018\u00010\u0015H\u0016J\b\u0010\u0016\u001a\u00020\u0017H&J\b\u0010\u0018\u001a\u00020\u0017H&R\u0016\u0010\u0005\u001a\u0004\u0018\u00010\u00068gX\u00a6\u0004\u00a2\u0006\u0006\u001a\u0004\b\u0007\u0010\bR\u0016\u0010\t\u001a\u0004\u0018\u00010\u00068gX\u00a6\u0004\u00a2\u0006\u0006\u001a\u0004\b\n\u0010\bR\u0014\u0010\u000b\u001a\u0004\u0018\u00010\fX\u00a6\u0004\u00a2\u0006\u0006\u001a\u0004\b\r\u0010\u000eR\u001a\u0010\u000f\u001a\u0004\u0018\u00010\u00068WX\u0096\u0004\u00a2\u0006\n\n\u0002\u0010\u0011\u001a\u0004\b\u0010\u0010\bR\u0010\u0010\u0012\u001a\u0004\u0018\u00010\u0013X\u0082\u000e\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0019"}, d2 = {"Lbase/shgardi/basestructure/App_base/toolbar/BasicToolbarFragment;", "T", "Landroidx/databinding/ViewDataBinding;", "Lbase/shgardi/basestructure/App_base/toolbar/BaseToolbarFragment;", "()V", "endIcon", "", "getEndIcon", "()Ljava/lang/Integer;", "startIcon", "getStartIcon", "title", "", "getTitle", "()Ljava/lang/String;", "titleIcon", "getTitleIcon", "Ljava/lang/Integer;", "toolbarLayoutBings", "Lbase/shgardi/basestructure/databinding/ToolbarLayoutBinding;", "createToolbarView", "Landroid/view/View;", "onEndIconClick", "", "onStartIconClick", "BaseStructure_debug"})
public abstract class BasicToolbarFragment<T extends androidx.databinding.ViewDataBinding> extends base.shgardi.basestructure.App_base.toolbar.BaseToolbarFragment<T> {
    private base.shgardi.basestructure.databinding.ToolbarLayoutBinding toolbarLayoutBings;
    @org.jetbrains.annotations.Nullable()
    private final java.lang.Integer titleIcon = null;
    private java.util.HashMap _$_findViewCache;
    
    @org.jetbrains.annotations.Nullable()
    @androidx.annotation.DrawableRes()
    public abstract java.lang.Integer getStartIcon();
    
    @org.jetbrains.annotations.Nullable()
    @androidx.annotation.DrawableRes()
    public abstract java.lang.Integer getEndIcon();
    
    @org.jetbrains.annotations.Nullable()
    @androidx.annotation.DrawableRes()
    public java.lang.Integer getTitleIcon() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.String getTitle();
    
    @org.jetbrains.annotations.Nullable()
    @java.lang.Override()
    public android.view.View createToolbarView() {
        return null;
    }
    
    public abstract void onEndIconClick();
    
    public abstract void onStartIconClick();
    
    public BasicToolbarFragment() {
        super();
    }
}