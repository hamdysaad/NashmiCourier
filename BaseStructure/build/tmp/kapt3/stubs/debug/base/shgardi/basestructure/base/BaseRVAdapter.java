package base.shgardi.basestructure.base;

import java.lang.System;

@kotlin.Metadata(mv = {1, 1, 16}, bv = {1, 0, 3}, k = 1, d1 = {"\u0000b\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u0011\n\u0002\u0010\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0010 \n\u0002\b\f\b&\u0018\u0000 B*\u0004\b\u0000\u0010\u0001*\b\b\u0001\u0010\u0002*\u00020\u00032\b\u0012\u0004\u0012\u00020\u00050\u0004:\u0005BCDEFB5\u0012\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007\u0012$\b\u0002\u0010\b\u001a\u001e\u0012\u0018\u0012\u0016\u0012\u0004\u0012\u00028\u0000\u0018\u00010\nj\n\u0012\u0004\u0012\u00028\u0000\u0018\u0001`\u000b\u0018\u00010\t\u00a2\u0006\u0002\u0010\fJ)\u0010%\u001a\u00020&2\b\u0010\'\u001a\u0004\u0018\u00018\u00012\b\u0010(\u001a\u0004\u0018\u00018\u00002\u0006\u0010)\u001a\u00020\u0014H$\u00a2\u0006\u0002\u0010*J@\u0010+\u001a\u00020&2\u0012\u0010,\u001a\u000e0-R\n\u0012\u0002\b\u0003\u0012\u0002\b\u00030\u00002\"\u0010\b\u001a\u001e\u0012\u0018\u0012\u0016\u0012\u0004\u0012\u00028\u0000\u0018\u00010\nj\n\u0012\u0004\u0012\u00028\u0000\u0018\u0001`\u000b\u0018\u00010\tH\u0014J@\u0010.\u001a\u00020&2\u0012\u0010,\u001a\u000e0/R\n\u0012\u0002\b\u0003\u0012\u0002\b\u00030\u00002\"\u0010\b\u001a\u001e\u0012\u0018\u0012\u0016\u0012\u0004\u0012\u00028\u0000\u0018\u00010\nj\n\u0012\u0004\u0012\u00028\u0000\u0018\u0001`\u000b\u0018\u00010\tH\u0014J\u0010\u00100\u001a\u00020\u00052\u0006\u00101\u001a\u000202H\u0016J\u0010\u00103\u001a\u00020\u00052\u0006\u00101\u001a\u000202H\u0016J\u0010\u00104\u001a\u00020\u00052\u0006\u00101\u001a\u000202H\u0016J\u0010\u00105\u001a\u00020\u00052\u0006\u00101\u001a\u000202H\u0016J\u0017\u00106\u001a\u0004\u0018\u00018\u00002\u0006\u0010)\u001a\u00020\u0014H\u0016\u00a2\u0006\u0002\u00107J\b\u00108\u001a\u00020\u0014H\u0016J\u0010\u00109\u001a\u00020\u00142\u0006\u0010)\u001a\u00020\u0014H\u0016J\u0012\u0010:\u001a\f\u0012\u0006\u0012\u0004\u0018\u00018\u0000\u0018\u00010;H\u0016J\u0018\u0010<\u001a\u00020&2\u0006\u0010,\u001a\u00020\u00052\u0006\u0010)\u001a\u00020\u0014H\u0016J\u0018\u0010=\u001a\u00020\u00052\u0006\u00101\u001a\u0002022\u0006\u0010>\u001a\u00020\u0014H\u0016J\b\u0010?\u001a\u00020&H$J\u001c\u0010@\u001a\u00020&2\u0014\u0010A\u001a\u0010\u0012\n\u0012\b\u0012\u0002\b\u0003\u0018\u00010;\u0018\u00010\tR\u0013\u0010\u0006\u001a\u0004\u0018\u00010\u0007\u00a2\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000eR\u0016\u0010\u000f\u001a\u0004\u0018\u00010\u0010X\u0096D\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0012R\u0016\u0010\u0013\u001a\u00020\u00148WX\u0096\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u0016R\u0016\u0010\u0017\u001a\u00020\u00148WX\u0096\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0016R\u0016\u0010\u0019\u001a\u0004\u0018\u00010\u0010X\u0096D\u00a2\u0006\b\n\u0000\u001a\u0004\b\u001a\u0010\u0012R\u0014\u0010\u001b\u001a\u00020\u00148gX\u00a6\u0004\u00a2\u0006\u0006\u001a\u0004\b\u001c\u0010\u0016R\u0016\u0010\u001d\u001a\u00020\u00148WX\u0096\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b\u001e\u0010\u0016R6\u0010\b\u001a\u001e\u0012\u0018\u0012\u0016\u0012\u0004\u0012\u00028\u0000\u0018\u00010\nj\n\u0012\u0004\u0012\u00028\u0000\u0018\u0001`\u000b\u0018\u00010\tX\u0086\u000e\u00a2\u0006\u000e\n\u0000\u001a\u0004\b\u001f\u0010 \"\u0004\b!\u0010\"R\u0016\u0010#\u001a\u0004\u0018\u00010\u0010X\u0096D\u00a2\u0006\b\n\u0000\u001a\u0004\b$\u0010\u0012\u00a8\u0006G"}, d2 = {"Lbase/shgardi/basestructure/base/BaseRVAdapter;", "T", "BINDING", "Landroidx/databinding/ViewDataBinding;", "Landroidx/recyclerview/widget/RecyclerView$Adapter;", "Landroidx/recyclerview/widget/RecyclerView$ViewHolder;", "context", "Landroid/content/Context;", "resource", "Lbase/shgardi/basestructure/data_layer/Resource;", "Ljava/util/ArrayList;", "Lkotlin/collections/ArrayList;", "(Landroid/content/Context;Lbase/shgardi/basestructure/data_layer/Resource;)V", "getContext", "()Landroid/content/Context;", "emptyDataText", "", "getEmptyDataText", "()Ljava/lang/String;", "emptylayout", "", "getEmptylayout", "()I", "errorLayout", "getErrorLayout", "errorMessage", "getErrorMessage", "itemLayoutRes", "getItemLayoutRes", "loadingLayout", "getLoadingLayout", "getResource", "()Lbase/shgardi/basestructure/data_layer/Resource;", "setResource", "(Lbase/shgardi/basestructure/data_layer/Resource;)V", "retryAgainText", "getRetryAgainText", "bindDataViewHolder", "", "binding", "item", "position", "(Landroidx/databinding/ViewDataBinding;Ljava/lang/Object;I)V", "bindEmptyViewHolder", "holder", "Lbase/shgardi/basestructure/base/BaseRVAdapter$EmptyItem;", "bindErrorViewHolder", "Lbase/shgardi/basestructure/base/BaseRVAdapter$ErrorItem;", "createDataViewHolder", "parent", "Landroid/view/ViewGroup;", "createEmptyViewHolder", "createErrorViewHolder", "createLoadingViewHolder", "getItem", "(I)Ljava/lang/Object;", "getItemCount", "getItemViewType", "getItems", "", "onBindViewHolder", "onCreateViewHolder", "viewType", "onRetry", "submitData", "data", "Companion", "DataItemVH", "EmptyItem", "ErrorItem", "LoadingItem", "BaseStructure_debug"})
public abstract class BaseRVAdapter<T extends java.lang.Object, BINDING extends androidx.databinding.ViewDataBinding> extends androidx.recyclerview.widget.RecyclerView.Adapter<androidx.recyclerview.widget.RecyclerView.ViewHolder> {
    @org.jetbrains.annotations.Nullable()
    private final java.lang.String emptyDataText = "No Data Found";
    @org.jetbrains.annotations.Nullable()
    private final java.lang.String retryAgainText = "Retry";
    @org.jetbrains.annotations.Nullable()
    private final java.lang.String errorMessage = "an error has occurred";
    private final int loadingLayout = 0;
    private final int emptylayout = 0;
    private final int errorLayout = 0;
    @org.jetbrains.annotations.Nullable()
    private final android.content.Context context = null;
    @org.jetbrains.annotations.Nullable()
    private base.shgardi.basestructure.data_layer.Resource<? extends java.util.ArrayList<T>> resource;
    public static final int TYPE_DATA = 0;
    public static final int TYPE_ERROR = 1;
    public static final int TYPE_LOADING = 2;
    public static final int TYPE_EMPTY = 3;
    public static final base.shgardi.basestructure.base.BaseRVAdapter.Companion Companion = null;
    
    @org.jetbrains.annotations.Nullable()
    public java.lang.String getEmptyDataText() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public java.lang.String getRetryAgainText() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public java.lang.String getErrorMessage() {
        return null;
    }
    
    @androidx.annotation.LayoutRes()
    public int getLoadingLayout() {
        return 0;
    }
    
    @androidx.annotation.LayoutRes()
    public int getEmptylayout() {
        return 0;
    }
    
    @androidx.annotation.LayoutRes()
    public int getErrorLayout() {
        return 0;
    }
    
    @androidx.annotation.LayoutRes()
    public abstract int getItemLayoutRes();
    
    @org.jetbrains.annotations.NotNull()
    public androidx.recyclerview.widget.RecyclerView.ViewHolder createDataViewHolder(@org.jetbrains.annotations.NotNull()
    android.view.ViewGroup parent) {
        return null;
    }
    
    protected abstract void bindDataViewHolder(@org.jetbrains.annotations.Nullable()
    BINDING binding, @org.jetbrains.annotations.Nullable()
    T item, int position);
    
    protected void bindEmptyViewHolder(@org.jetbrains.annotations.NotNull()
    base.shgardi.basestructure.base.BaseRVAdapter<?, ?>.EmptyItem holder, @org.jetbrains.annotations.Nullable()
    base.shgardi.basestructure.data_layer.Resource<? extends java.util.ArrayList<T>> resource) {
    }
    
    protected void bindErrorViewHolder(@org.jetbrains.annotations.NotNull()
    base.shgardi.basestructure.base.BaseRVAdapter<?, ?>.ErrorItem holder, @org.jetbrains.annotations.Nullable()
    base.shgardi.basestructure.data_layer.Resource<? extends java.util.ArrayList<T>> resource) {
    }
    
    protected abstract void onRetry();
    
    @org.jetbrains.annotations.NotNull()
    public androidx.recyclerview.widget.RecyclerView.ViewHolder createLoadingViewHolder(@org.jetbrains.annotations.NotNull()
    android.view.ViewGroup parent) {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public androidx.recyclerview.widget.RecyclerView.ViewHolder createErrorViewHolder(@org.jetbrains.annotations.NotNull()
    android.view.ViewGroup parent) {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public androidx.recyclerview.widget.RecyclerView.ViewHolder createEmptyViewHolder(@org.jetbrains.annotations.NotNull()
    android.view.ViewGroup parent) {
        return null;
    }
    
    public final void submitData(@org.jetbrains.annotations.Nullable()
    base.shgardi.basestructure.data_layer.Resource<? extends java.util.List<?>> data) {
    }
    
    @org.jetbrains.annotations.NotNull()
    @java.lang.Override()
    public androidx.recyclerview.widget.RecyclerView.ViewHolder onCreateViewHolder(@org.jetbrains.annotations.NotNull()
    android.view.ViewGroup parent, int viewType) {
        return null;
    }
    
    @java.lang.Override()
    public void onBindViewHolder(@org.jetbrains.annotations.NotNull()
    androidx.recyclerview.widget.RecyclerView.ViewHolder holder, int position) {
    }
    
    @org.jetbrains.annotations.Nullable()
    public T getItem(int position) {
        return null;
    }
    
    @java.lang.Override()
    public int getItemCount() {
        return 0;
    }
    
    @org.jetbrains.annotations.Nullable()
    public java.util.List<T> getItems() {
        return null;
    }
    
    @java.lang.Override()
    public int getItemViewType(int position) {
        return 0;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final android.content.Context getContext() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final base.shgardi.basestructure.data_layer.Resource<java.util.ArrayList<T>> getResource() {
        return null;
    }
    
    public final void setResource(@org.jetbrains.annotations.Nullable()
    base.shgardi.basestructure.data_layer.Resource<? extends java.util.ArrayList<T>> p0) {
    }
    
    public BaseRVAdapter(@org.jetbrains.annotations.Nullable()
    android.content.Context context, @org.jetbrains.annotations.Nullable()
    base.shgardi.basestructure.data_layer.Resource<? extends java.util.ArrayList<T>> resource) {
        super();
    }
    
    @kotlin.Metadata(mv = {1, 1, 16}, bv = {1, 0, 3}, k = 1, d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0004\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004\u00a8\u0006\u0005"}, d2 = {"Lbase/shgardi/basestructure/base/BaseRVAdapter$LoadingItem;", "Landroidx/recyclerview/widget/RecyclerView$ViewHolder;", "itemView", "Landroid/view/View;", "(Lbase/shgardi/basestructure/base/BaseRVAdapter;Landroid/view/View;)V", "BaseStructure_debug"})
    public final class LoadingItem extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
        
        public LoadingItem(@org.jetbrains.annotations.NotNull()
        android.view.View itemView) {
            super(null);
        }
    }
    
    @kotlin.Metadata(mv = {1, 1, 16}, bv = {1, 0, 3}, k = 1, d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0004\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u0014\u0010\u0005\u001a\u00020\u00062\f\u0010\u0007\u001a\b\u0012\u0002\b\u0003\u0018\u00010\b\u00a8\u0006\t"}, d2 = {"Lbase/shgardi/basestructure/base/BaseRVAdapter$ErrorItem;", "Landroidx/recyclerview/widget/RecyclerView$ViewHolder;", "itemView", "Landroid/view/View;", "(Lbase/shgardi/basestructure/base/BaseRVAdapter;Landroid/view/View;)V", "bind", "", "resource", "Lbase/shgardi/basestructure/data_layer/Resource;", "BaseStructure_debug"})
    public final class ErrorItem extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
        
        public final void bind(@org.jetbrains.annotations.Nullable()
        base.shgardi.basestructure.data_layer.Resource<?> resource) {
        }
        
        public ErrorItem(@org.jetbrains.annotations.NotNull()
        android.view.View itemView) {
            super(null);
        }
    }
    
    @kotlin.Metadata(mv = {1, 1, 16}, bv = {1, 0, 3}, k = 1, d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0004\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u0014\u0010\u0005\u001a\u00020\u00062\f\u0010\u0007\u001a\b\u0012\u0002\b\u0003\u0018\u00010\b\u00a8\u0006\t"}, d2 = {"Lbase/shgardi/basestructure/base/BaseRVAdapter$EmptyItem;", "Landroidx/recyclerview/widget/RecyclerView$ViewHolder;", "itemView", "Landroid/view/View;", "(Lbase/shgardi/basestructure/base/BaseRVAdapter;Landroid/view/View;)V", "bind", "", "resource", "Lbase/shgardi/basestructure/data_layer/Resource;", "BaseStructure_debug"})
    public final class EmptyItem extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
        
        public final void bind(@org.jetbrains.annotations.Nullable()
        base.shgardi.basestructure.data_layer.Resource<?> resource) {
        }
        
        public EmptyItem(@org.jetbrains.annotations.NotNull()
        android.view.View itemView) {
            super(null);
        }
    }
    
    @kotlin.Metadata(mv = {1, 1, 16}, bv = {1, 0, 3}, k = 1, d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0004\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004\u00a8\u0006\u0005"}, d2 = {"Lbase/shgardi/basestructure/base/BaseRVAdapter$DataItemVH;", "Landroidx/recyclerview/widget/RecyclerView$ViewHolder;", "itemView", "Landroid/view/View;", "(Lbase/shgardi/basestructure/base/BaseRVAdapter;Landroid/view/View;)V", "BaseStructure_debug"})
    public final class DataItemVH extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
        
        public DataItemVH(@org.jetbrains.annotations.NotNull()
        android.view.View itemView) {
            super(null);
        }
    }
    
    @kotlin.Metadata(mv = {1, 1, 16}, bv = {1, 0, 3}, k = 1, d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0004\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\b"}, d2 = {"Lbase/shgardi/basestructure/base/BaseRVAdapter$Companion;", "", "()V", "TYPE_DATA", "", "TYPE_EMPTY", "TYPE_ERROR", "TYPE_LOADING", "BaseStructure_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
    }
}