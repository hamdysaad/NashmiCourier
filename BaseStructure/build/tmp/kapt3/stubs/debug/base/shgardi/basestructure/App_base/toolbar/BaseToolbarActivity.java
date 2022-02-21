package base.shgardi.basestructure.app_base.toolbar;

import java.lang.System;

@kotlin.Metadata(mv = {1, 1, 16}, bv = {1, 0, 3}, k = 1, d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b&\u0018\u0000*\b\b\u0000\u0010\u0001*\u00020\u00022\b\u0012\u0004\u0012\u0002H\u00010\u0003B\u0005\u00a2\u0006\u0002\u0010\u0004J\n\u0010\u0005\u001a\u0004\u0018\u00010\u0006H\u0016J\n\u0010\u0007\u001a\u0004\u0018\u00010\u0006H&J\u0010\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000bH\u0016\u00a8\u0006\f"}, d2 = {"Lbase/shgardi/basestructure/App_base/toolbar/BaseToolbarActivity;", "T", "Landroidx/databinding/ViewDataBinding;", "Lbase/shgardi/basestructure/App_base/AppBaseActivity;", "()V", "createContent", "Landroid/view/View;", "createToolbarView", "setActivityContentView", "", "activity", "Landroidx/appcompat/app/AppCompatActivity;", "BaseStructure_debug"})
public abstract class BaseToolbarActivity<T extends androidx.databinding.ViewDataBinding> extends base.shgardi.basestructure.app_base.AppBaseActivity<T> {
    private java.util.HashMap _$_findViewCache;
    
    @java.lang.Override()
    public void setActivityContentView(@org.jetbrains.annotations.NotNull()
    androidx.appcompat.app.AppCompatActivity activity) {
    }
    
    @org.jetbrains.annotations.Nullable()
    public android.view.View createContent() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public abstract android.view.View createToolbarView();
    
    public BaseToolbarActivity() {
        super();
    }
}