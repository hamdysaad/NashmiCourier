package base.shgardi.basestructure.app_base.toolbar;

import java.lang.System;

@kotlin.Metadata(mv = {1, 1, 16}, bv = {1, 0, 3}, k = 1, d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0002\b\u0004\n\u0002\u0010\u000e\n\u0002\b\b\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\b&\u0018\u0000*\b\b\u0000\u0010\u0001*\u00020\u00022\b\u0012\u0004\u0012\u0002H\u00010\u0003B\u0005\u00a2\u0006\u0002\u0010\u0004J\n\u0010\u001a\u001a\u0004\u0018\u00010\u001bH\u0016J\b\u0010\u001c\u001a\u00020\u001dH\u0016J\b\u0010\u001e\u001a\u00020\u001dH\u0016R\u001a\u0010\u0005\u001a\u0004\u0018\u00010\u00068WX\u0096\u0004\u00a2\u0006\n\n\u0002\u0010\t\u001a\u0004\b\u0007\u0010\bR\u0014\u0010\n\u001a\u00020\u000bX\u0096D\u00a2\u0006\b\n\u0000\u001a\u0004\b\n\u0010\fR\u001a\u0010\r\u001a\u0004\u0018\u00010\u00068WX\u0096\u0004\u00a2\u0006\n\n\u0002\u0010\t\u001a\u0004\b\u000e\u0010\bR(\u0010\u0011\u001a\u0004\u0018\u00010\u00102\b\u0010\u000f\u001a\u0004\u0018\u00010\u0010@VX\u0096\u000e\u00a2\u0006\u000e\n\u0000\u001a\u0004\b\u0012\u0010\u0013\"\u0004\b\u0014\u0010\u0015R\u001a\u0010\u0016\u001a\u0004\u0018\u00010\u00068WX\u0096\u0004\u00a2\u0006\n\n\u0002\u0010\t\u001a\u0004\b\u0017\u0010\bR\u0010\u0010\u0018\u001a\u0004\u0018\u00010\u0019X\u0082\u000e\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u001f"}, d2 = {"Lbase/shgardi/basestructure/App_base/toolbar/BasicToolbarActivity;", "T", "Landroidx/databinding/ViewDataBinding;", "Lbase/shgardi/basestructure/App_base/toolbar/BaseToolbarActivity;", "()V", "endIcon", "", "getEndIcon", "()Ljava/lang/Integer;", "Ljava/lang/Integer;", "isToolbarHidden", "", "()Z", "startIcon", "getStartIcon", "value", "", "title", "getTitle", "()Ljava/lang/String;", "setTitle", "(Ljava/lang/String;)V", "titleIcon", "getTitleIcon", "toolbarLayoutBings", "Lbase/shgardi/basestructure/databinding/ToolbarLayoutBinding;", "createToolbarView", "Landroid/view/View;", "onEndIconClick", "", "onStartIconClick", "BaseStructure_debug"})
public abstract class BasicToolbarActivity<T extends androidx.databinding.ViewDataBinding> extends base.shgardi.basestructure.app_base.toolbar.BaseToolbarActivity<T> {
    private base.shgardi.basestructure.databinding.ToolbarLayoutBinding toolbarLayoutBings;
    @org.jetbrains.annotations.Nullable()
    private final java.lang.Integer startIcon = null;
    @org.jetbrains.annotations.Nullable()
    private final java.lang.Integer endIcon = null;
    @org.jetbrains.annotations.Nullable()
    private final java.lang.Integer titleIcon = null;
    @org.jetbrains.annotations.Nullable()
    private java.lang.String title;
    private final boolean isToolbarHidden = false;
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
    public java.lang.String getTitle() {
        return null;
    }
    
    public void setTitle(@org.jetbrains.annotations.Nullable()
    java.lang.String value) {
    }
    
    public boolean isToolbarHidden() {
        return false;
    }
    
    @org.jetbrains.annotations.Nullable()
    @java.lang.Override()
    public android.view.View createToolbarView() {
        return null;
    }
    
    public void onEndIconClick() {
    }
    
    public void onStartIconClick() {
    }
    
    public BasicToolbarActivity() {
        super();
    }
}