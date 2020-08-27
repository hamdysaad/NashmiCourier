package base.shgardi.basestructure.base;

import java.lang.System;

@kotlin.Metadata(mv = {1, 1, 16}, bv = {1, 0, 3}, k = 1, d1 = {"\u0000z\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0010\u000b\n\u0002\b\u0004\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\r\b&\u0018\u0000*\b\b\u0000\u0010\u0001*\u00020\u00022\u00020\u0003B\u0005\u00a2\u0006\u0002\u0010\u0004J\u001e\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u00032\u0006\u0010\u0017\u001a\u00020\u00112\u0006\u0010\u0018\u001a\u00020\fJ&\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0019\u001a\u00020\u001a2\u0006\u0010\u0016\u001a\u00020\u00032\u0006\u0010\u0017\u001a\u00020\u00112\u0006\u0010\u0018\u001a\u00020\fJ\u0006\u0010\u001b\u001a\u00020\u0015J\u0006\u0010\u001c\u001a\u00020\u0015J\u0012\u0010\u001d\u001a\u0004\u0018\u00010\u001e2\u0006\u0010\u001f\u001a\u00020\u0011H\u0004J\u0012\u0010 \u001a\u00020\u00152\b\u0010!\u001a\u0004\u0018\u00010\"H$J\b\u0010#\u001a\u00020\fH\u0016J&\u0010$\u001a\u0004\u0018\u00010\u001e2\u0006\u0010%\u001a\u00020&2\b\u0010\'\u001a\u0004\u0018\u00010(2\b\u0010!\u001a\u0004\u0018\u00010\"H\u0016J\b\u0010)\u001a\u00020\u0015H\u0016J\b\u0010*\u001a\u00020\u0015H\u0016J\u0012\u0010+\u001a\u00020\u00152\n\u0010,\u001a\u0006\u0012\u0002\b\u00030-J\u001e\u0010.\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u00032\u0006\u0010\u0017\u001a\u00020\u00112\u0006\u0010\u0018\u001a\u00020\fJ&\u0010.\u001a\u00020\u00152\u0006\u0010\u0019\u001a\u00020\u001a2\u0006\u0010\u0016\u001a\u00020\u00032\u0006\u0010\u0017\u001a\u00020\u00112\u0006\u0010\u0018\u001a\u00020\fJ&\u0010/\u001a\u00020\u0015\"\b\b\u0001\u00100*\u0002012\u0006\u00102\u001a\u0002032\f\u00104\u001a\b\u0012\u0004\u0012\u0002H005J.\u0010/\u001a\u00020\u0015\"\b\b\u0001\u00100*\u0002012\u0006\u00102\u001a\u0002032\f\u00104\u001a\b\u0012\u0004\u0012\u0002H0052\u0006\u00106\u001a\u00020\fJ6\u0010/\u001a\u00020\u0015\"\b\b\u0001\u00100*\u0002012\u0006\u00102\u001a\u0002032\f\u00104\u001a\b\u0012\u0004\u0012\u0002H0052\u0006\u00107\u001a\u00020\f2\u0006\u00106\u001a\u00020\fJ\u001c\u00108\u001a\u00020\u00152\u0006\u00109\u001a\u00020:2\f\u0010;\u001a\b\u0012\u0004\u0012\u00020\u00150<J*\u00108\u001a\u00020\u00152\u0006\u00109\u001a\u00020:2\f\u0010;\u001a\b\u0012\u0004\u0012\u00020\u00150<2\f\u0010=\u001a\b\u0012\u0004\u0012\u00020\u00150<J\u0006\u0010>\u001a\u00020\u0015J\u0010\u0010?\u001a\u00020\u00152\b\u00109\u001a\u0004\u0018\u00010:J\u0010\u0010@\u001a\u00020\u00152\b\u00109\u001a\u0004\u0018\u00010:J\u0010\u0010A\u001a\u00020\u00152\b\u00109\u001a\u0004\u0018\u00010:J\u001e\u0010A\u001a\u00020\u00152\b\u00109\u001a\u0004\u0018\u00010:2\f\u0010B\u001a\b\u0012\u0004\u0012\u00020\u00150<J\u0010\u0010C\u001a\u00020\u00152\b\u00109\u001a\u0004\u0018\u00010:J,\u0010D\u001a\u00020\u00152\b\u0010E\u001a\u0004\u0018\u00010(2\b\u00109\u001a\u0004\u0018\u00010:2\u0010\b\u0002\u0010F\u001a\n\u0012\u0004\u0012\u00020\u0015\u0018\u00010<J,\u0010G\u001a\u00020\u00152\b\u0010E\u001a\u0004\u0018\u00010(2\b\u00109\u001a\u0004\u0018\u00010:2\u0010\b\u0002\u0010F\u001a\n\u0012\u0004\u0012\u00020\u0015\u0018\u00010<J\u0010\u0010H\u001a\u00020\u00152\b\u0010E\u001a\u0004\u0018\u00010(R\u001c\u0010\u0005\u001a\u00028\u0000X\u0084.\u00a2\u0006\u0010\n\u0002\u0010\n\u001a\u0004\b\u0006\u0010\u0007\"\u0004\b\b\u0010\tR\u001a\u0010\u000b\u001a\u00020\fX\u0086\u000e\u00a2\u0006\u000e\n\u0000\u001a\u0004\b\u000b\u0010\r\"\u0004\b\u000e\u0010\u000fR\u0014\u0010\u0010\u001a\u00020\u00118eX\u00a4\u0004\u00a2\u0006\u0006\u001a\u0004\b\u0012\u0010\u0013\u00a8\u0006I"}, d2 = {"Lbase/shgardi/basestructure/base/BaseFragment;", "D", "Landroidx/databinding/ViewDataBinding;", "Landroidx/fragment/app/Fragment;", "()V", "binding", "getBinding", "()Landroidx/databinding/ViewDataBinding;", "setBinding", "(Landroidx/databinding/ViewDataBinding;)V", "Landroidx/databinding/ViewDataBinding;", "isShown", "", "()Z", "setShown", "(Z)V", "layoutRes", "", "getLayoutRes", "()I", "addFragment", "", "fragment", "id", "addToBackStack", "fragmentManager", "Landroidx/fragment/app/FragmentManager;", "hideDialogLoading", "hideKeyboard", "inflateLayout", "Landroid/view/View;", "layout", "initUI", "savedInstanceState", "Landroid/os/Bundle;", "onBackPressed", "onCreateView", "inflater", "Landroid/view/LayoutInflater;", "container", "Landroid/view/ViewGroup;", "onPause", "onResume", "openDialogFragment", "dialogListFragment", "Lbase/shgardi/basestructure/base/BaseDialog;", "replaceFragment", "setUpRcv", "VH", "Landroidx/recyclerview/widget/RecyclerView$ViewHolder;", "rcv", "Landroidx/recyclerview/widget/RecyclerView;", "adapter", "Landroidx/recyclerview/widget/RecyclerView$Adapter;", "isNestedScrollingEnabled", "isHasFixedSize", "showConfirmMessagDialog", "message", "", "yesAction", "Lkotlin/Function0;", "onCncelClick", "showDialogLoading", "showErrorMsgDialog", "showInfoMsgDialog", "showSuccessMsgDialog", "onYesClick", "showWarningMsgDialog", "wrapingEmtyData", "root", "onRetryClick", "wrapingError", "wrapingLoading", "BaseStructure_debug"})
public abstract class BaseFragment<D extends androidx.databinding.ViewDataBinding> extends androidx.fragment.app.Fragment {
    private boolean isShown = false;
    @org.jetbrains.annotations.NotNull()
    protected D binding;
    private java.util.HashMap _$_findViewCache;
    
    public final boolean isShown() {
        return false;
    }
    
    public final void setShown(boolean p0) {
    }
    
    @org.jetbrains.annotations.NotNull()
    protected final D getBinding() {
        return null;
    }
    
    protected final void setBinding(@org.jetbrains.annotations.NotNull()
    D p0) {
    }
    
    @androidx.annotation.LayoutRes()
    protected abstract int getLayoutRes();
    
    @org.jetbrains.annotations.Nullable()
    @java.lang.Override()
    public android.view.View onCreateView(@org.jetbrains.annotations.NotNull()
    android.view.LayoutInflater inflater, @org.jetbrains.annotations.Nullable()
    android.view.ViewGroup container, @org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    protected final android.view.View inflateLayout(int layout) {
        return null;
    }
    
    protected abstract void initUI(@org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState);
    
    public final <VH extends androidx.recyclerview.widget.RecyclerView.ViewHolder>void setUpRcv(@org.jetbrains.annotations.NotNull()
    androidx.recyclerview.widget.RecyclerView rcv, @org.jetbrains.annotations.NotNull()
    androidx.recyclerview.widget.RecyclerView.Adapter<VH> adapter) {
    }
    
    public final <VH extends androidx.recyclerview.widget.RecyclerView.ViewHolder>void setUpRcv(@org.jetbrains.annotations.NotNull()
    androidx.recyclerview.widget.RecyclerView rcv, @org.jetbrains.annotations.NotNull()
    androidx.recyclerview.widget.RecyclerView.Adapter<VH> adapter, boolean isHasFixedSize, boolean isNestedScrollingEnabled) {
    }
    
    public final <VH extends androidx.recyclerview.widget.RecyclerView.ViewHolder>void setUpRcv(@org.jetbrains.annotations.NotNull()
    androidx.recyclerview.widget.RecyclerView rcv, @org.jetbrains.annotations.NotNull()
    androidx.recyclerview.widget.RecyclerView.Adapter<VH> adapter, boolean isNestedScrollingEnabled) {
    }
    
    public final void addFragment(@org.jetbrains.annotations.NotNull()
    androidx.fragment.app.Fragment fragment, int id, boolean addToBackStack) {
    }
    
    public final void addFragment(@org.jetbrains.annotations.NotNull()
    androidx.fragment.app.FragmentManager fragmentManager, @org.jetbrains.annotations.NotNull()
    androidx.fragment.app.Fragment fragment, int id, boolean addToBackStack) {
    }
    
    public final void replaceFragment(@org.jetbrains.annotations.NotNull()
    androidx.fragment.app.Fragment fragment, int id, boolean addToBackStack) {
    }
    
    public final void replaceFragment(@org.jetbrains.annotations.NotNull()
    androidx.fragment.app.FragmentManager fragmentManager, @org.jetbrains.annotations.NotNull()
    androidx.fragment.app.Fragment fragment, int id, boolean addToBackStack) {
    }
    
    public final void hideKeyboard() {
    }
    
    public final void showDialogLoading() {
    }
    
    public final void hideDialogLoading() {
    }
    
    public final void showErrorMsgDialog(@org.jetbrains.annotations.Nullable()
    java.lang.String message) {
    }
    
    public final void showSuccessMsgDialog(@org.jetbrains.annotations.Nullable()
    java.lang.String message) {
    }
    
    public final void showSuccessMsgDialog(@org.jetbrains.annotations.Nullable()
    java.lang.String message, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function0<kotlin.Unit> onYesClick) {
    }
    
    public final void showInfoMsgDialog(@org.jetbrains.annotations.Nullable()
    java.lang.String message) {
    }
    
    public final void showWarningMsgDialog(@org.jetbrains.annotations.Nullable()
    java.lang.String message) {
    }
    
    public final void showConfirmMessagDialog(@org.jetbrains.annotations.NotNull()
    java.lang.String message, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function0<kotlin.Unit> yesAction) {
    }
    
    public final void showConfirmMessagDialog(@org.jetbrains.annotations.NotNull()
    java.lang.String message, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function0<kotlin.Unit> yesAction, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function0<kotlin.Unit> onCncelClick) {
    }
    
    public final void openDialogFragment(@org.jetbrains.annotations.NotNull()
    base.shgardi.basestructure.base.BaseDialog<?> dialogListFragment) {
    }
    
    @java.lang.Override()
    public void onPause() {
    }
    
    @java.lang.Override()
    public void onResume() {
    }
    
    public final void wrapingLoading(@org.jetbrains.annotations.Nullable()
    android.view.ViewGroup root) {
    }
    
    public final void wrapingError(@org.jetbrains.annotations.Nullable()
    android.view.ViewGroup root, @org.jetbrains.annotations.Nullable()
    java.lang.String message, @org.jetbrains.annotations.Nullable()
    kotlin.jvm.functions.Function0<kotlin.Unit> onRetryClick) {
    }
    
    public final void wrapingEmtyData(@org.jetbrains.annotations.Nullable()
    android.view.ViewGroup root, @org.jetbrains.annotations.Nullable()
    java.lang.String message, @org.jetbrains.annotations.Nullable()
    kotlin.jvm.functions.Function0<kotlin.Unit> onRetryClick) {
    }
    
    public boolean onBackPressed() {
        return false;
    }
    
    public BaseFragment() {
        super();
    }
}