package base.shgardi.basestructure.defaults;

import java.lang.System;

@kotlin.Metadata(mv = {1, 1, 16}, bv = {1, 0, 3}, k = 1, d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0002\b\u0004\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0002\b\u0003\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\b\u0010\u0017\u001a\u00020\u0018H\u0016J\b\u0010\u0019\u001a\u00020\u0018H\u0016J\b\u0010\u001a\u001a\u00020\u0018H\u0016R\u0011\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006R\u001a\u0010\u0007\u001a\u00020\bX\u0086\u000e\u00a2\u0006\u000e\n\u0000\u001a\u0004\b\u0007\u0010\t\"\u0004\b\n\u0010\u000bR\u001a\u0010\f\u001a\u00020\rX\u0086\u000e\u00a2\u0006\u000e\n\u0000\u001a\u0004\b\u000e\u0010\u000f\"\u0004\b\u0010\u0010\u0011R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082.\u00a2\u0006\u0002\n\u0000R\u001a\u0010\u0014\u001a\u00020\rX\u0086\u000e\u00a2\u0006\u000e\n\u0000\u001a\u0004\b\u0015\u0010\u000f\"\u0004\b\u0016\u0010\u0011\u00a8\u0006\u001b"}, d2 = {"Lbase/shgardi/basestructure/defaults/DefaultDialogLoading;", "Lbase/shgardi/basestructure/interfaces/IDialogLoading;", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "getContext", "()Landroid/content/Context;", "isCancelable", "", "()Z", "setCancelable", "(Z)V", "layoutIdLoading", "", "getLayoutIdLoading", "()I", "setLayoutIdLoading", "(I)V", "loading", "Landroidx/appcompat/app/AlertDialog;", "themeId", "getThemeId", "setThemeId", "hideLoading", "", "init", "showLoading", "BaseStructure_debug"})
public final class DefaultDialogLoading implements base.shgardi.basestructure.interfaces.IDialogLoading {
    private androidx.appcompat.app.AlertDialog loading;
    private boolean isCancelable = false;
    private int themeId = -1;
    private int layoutIdLoading;
    @org.jetbrains.annotations.NotNull()
    private final android.content.Context context = null;
    
    public final boolean isCancelable() {
        return false;
    }
    
    public final void setCancelable(boolean p0) {
    }
    
    public final int getThemeId() {
        return 0;
    }
    
    public final void setThemeId(int p0) {
    }
    
    public final int getLayoutIdLoading() {
        return 0;
    }
    
    public final void setLayoutIdLoading(int p0) {
    }
    
    @java.lang.Override()
    public void init() {
    }
    
    @java.lang.Override()
    public void showLoading() {
    }
    
    @java.lang.Override()
    public void hideLoading() {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final android.content.Context getContext() {
        return null;
    }
    
    public DefaultDialogLoading(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
        super();
    }
}