package base.shgardi.basestructure.interfaces;

import java.lang.System;

@kotlin.Metadata(mv = {1, 1, 16}, bv = {1, 0, 3}, k = 1, d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\bf\u0018\u00002\u00020\u0001J$\u0010\u0002\u001a\u00020\u00032\b\u0010\u0004\u001a\u0004\u0018\u00010\u00052\b\u0010\u0006\u001a\u0004\u0018\u00010\u00072\u0006\u0010\b\u001a\u00020\tH&\u00a8\u0006\n"}, d2 = {"Lbase/shgardi/basestructure/interfaces/IWrapError;", "", "addErrorView", "", "root", "Landroid/view/ViewGroup;", "msge", "", "onRetryClick", "Lbase/shgardi/basestructure/interfaces/OnRetryClick;", "BaseStructure_debug"})
public abstract interface IWrapError {
    
    public abstract void addErrorView(@org.jetbrains.annotations.Nullable()
    android.view.ViewGroup root, @org.jetbrains.annotations.Nullable()
    java.lang.String msge, @org.jetbrains.annotations.NotNull()
    base.shgardi.basestructure.interfaces.OnRetryClick onRetryClick);
}