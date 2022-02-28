package base.shgardi.basestructure.app_base.toolbar;

import java.lang.System;

@kotlin.Metadata(mv = {1, 1, 16}, bv = {1, 0, 3}, k = 1, d1 = {"\u00006\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0006\n\u0002\u0010\u000e\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\b&\u0018\u0000*\b\b\u0000\u0010\u0001*\u00020\u00022\b\u0012\u0004\u0012\u0002H\u00010\u0003B\u0005\u00a2\u0006\u0002\u0010\u0004J\n\u0010\u0014\u001a\u0004\u0018\u00010\u0015H\u0016J\b\u0010\u0016\u001a\u00020\u0017H\u0016J\b\u0010\u0018\u001a\u00020\u0017H\u0016R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u001a\u0010\u0007\u001a\u0004\u0018\u00010\b8WX\u0096\u0004\u00a2\u0006\n\n\u0002\u0010\u000b\u001a\u0004\b\t\u0010\nR\u001a\u0010\f\u001a\u0004\u0018\u00010\b8WX\u0096\u0004\u00a2\u0006\n\n\u0002\u0010\u000b\u001a\u0004\b\r\u0010\nR\u0014\u0010\u000e\u001a\u0004\u0018\u00010\u000fX\u00a6\u0004\u00a2\u0006\u0006\u001a\u0004\b\u0010\u0010\u0011R\u001a\u0010\u0012\u001a\u0004\u0018\u00010\b8WX\u0096\u0004\u00a2\u0006\n\n\u0002\u0010\u000b\u001a\u0004\b\u0013\u0010\n\u00a8\u0006\u0019"}, d2 = {"Lbase/shgardi/basestructure/App_base/toolbar/BackToolbarFragment;", "T", "Landroidx/databinding/ViewDataBinding;", "Lbase/shgardi/basestructure/App_base/toolbar/BaseToolbarFragment;", "()V", "backToolbarLayoutBings", "Lbase/shgardi/basestructure/databinding/BackToolbarLayoutBinding;", "endIcon", "", "getEndIcon", "()Ljava/lang/Integer;", "Ljava/lang/Integer;", "startIcon", "getStartIcon", "title", "", "getTitle", "()Ljava/lang/String;", "titleIcon", "getTitleIcon", "createToolbarView", "Landroid/view/View;", "onEndIconClick", "", "onStartIconClick", "BaseStructure_debug"})
public abstract class BackToolbarFragment<T extends androidx.databinding.ViewDataBinding> extends base.shgardi.basestructure.app_base.toolbar.BaseToolbarFragment<T> {
    private base.shgardi.basestructure.databinding.BackToolbarLayoutBinding backToolbarLayoutBings;
    @org.jetbrains.annotations.Nullable()
    private final java.lang.Integer startIcon = null;
    @org.jetbrains.annotations.Nullable()
    private final java.lang.Integer endIcon = null;
    @org.jetbrains.annotations.Nullable()
    private final java.lang.Integer titleIcon = null;
    private java.util.HashMap _$_findViewCache;
    
    @org.jetbrains.annotations.Nullable()
    @androidx.annotation.DrawableRes()
    public java.lang.Integer getStartIcon() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    @androidx.annotation.DrawableRes()
    public java.lang.Integer getEndIcon() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    @androidx.annotation.DrawableRes()
    public java.lang.Integer getTitleIcon() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.String getTitle();
    
    public void onStartIconClick() {
    }
    
    public void onEndIconClick() {
    }
    
    @org.jetbrains.annotations.Nullable()
    @java.lang.Override()
    public android.view.View createToolbarView() {
        return null;
    }
    
    public BackToolbarFragment() {
        super();
    }
}