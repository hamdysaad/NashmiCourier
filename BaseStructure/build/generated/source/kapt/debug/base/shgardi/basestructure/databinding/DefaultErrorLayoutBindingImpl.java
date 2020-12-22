package base.shgardi.basestructure.databinding;
import base.shgardi.basestructure.R;
import base.shgardi.basestructure.BR;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.view.View;
@SuppressWarnings("unchecked")
public class DefaultErrorLayoutBindingImpl extends DefaultErrorLayoutBinding implements base.shgardi.basestructure.generated.callback.OnClickListener.Listener {

    @Nullable
    private static final androidx.databinding.ViewDataBinding.IncludedLayouts sIncludes;
    @Nullable
    private static final android.util.SparseIntArray sViewsWithIds;
    static {
        sIncludes = null;
        sViewsWithIds = null;
    }
    // views
    @NonNull
    private final android.widget.FrameLayout mboundView0;
    @NonNull
    private final android.widget.TextView mboundView1;
    @NonNull
    private final android.widget.TextView mboundView2;
    // variables
    @Nullable
    private final android.view.View.OnClickListener mCallback1;
    // values
    // listeners
    // Inverse Binding Event Handlers

    public DefaultErrorLayoutBindingImpl(@Nullable androidx.databinding.DataBindingComponent bindingComponent, @NonNull View root) {
        this(bindingComponent, root, mapBindings(bindingComponent, root, 3, sIncludes, sViewsWithIds));
    }
    private DefaultErrorLayoutBindingImpl(androidx.databinding.DataBindingComponent bindingComponent, View root, Object[] bindings) {
        super(bindingComponent, root, 0
            );
        this.mboundView0 = (android.widget.FrameLayout) bindings[0];
        this.mboundView0.setTag(null);
        this.mboundView1 = (android.widget.TextView) bindings[1];
        this.mboundView1.setTag(null);
        this.mboundView2 = (android.widget.TextView) bindings[2];
        this.mboundView2.setTag(null);
        setRootTag(root);
        // listeners
        mCallback1 = new base.shgardi.basestructure.generated.callback.OnClickListener(this, 1);
        invalidateAll();
    }

    @Override
    public void invalidateAll() {
        synchronized(this) {
                mDirtyFlags = 0x8L;
        }
        requestRebind();
    }

    @Override
    public boolean hasPendingBindings() {
        synchronized(this) {
            if (mDirtyFlags != 0) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean setVariable(int variableId, @Nullable Object variable)  {
        boolean variableSet = true;
        if (BR.tryAgainText == variableId) {
            setTryAgainText((java.lang.String) variable);
        }
        else if (BR.iTryClick == variableId) {
            setITryClick((base.shgardi.basestructure.interfaces.OnRetryClick) variable);
        }
        else if (BR.text == variableId) {
            setText((java.lang.String) variable);
        }
        else {
            variableSet = false;
        }
            return variableSet;
    }

    public void setTryAgainText(@Nullable java.lang.String TryAgainText) {
        this.mTryAgainText = TryAgainText;
        synchronized(this) {
            mDirtyFlags |= 0x1L;
        }
        notifyPropertyChanged(BR.tryAgainText);
        super.requestRebind();
    }
    public void setITryClick(@Nullable base.shgardi.basestructure.interfaces.OnRetryClick ITryClick) {
        this.mITryClick = ITryClick;
        synchronized(this) {
            mDirtyFlags |= 0x2L;
        }
        notifyPropertyChanged(BR.iTryClick);
        super.requestRebind();
    }
    public void setText(@Nullable java.lang.String Text) {
        this.mText = Text;
        synchronized(this) {
            mDirtyFlags |= 0x4L;
        }
        notifyPropertyChanged(BR.text);
        super.requestRebind();
    }

    @Override
    protected boolean onFieldChange(int localFieldId, Object object, int fieldId) {
        switch (localFieldId) {
        }
        return false;
    }

    @Override
    protected void executeBindings() {
        long dirtyFlags = 0;
        synchronized(this) {
            dirtyFlags = mDirtyFlags;
            mDirtyFlags = 0;
        }
        int iTryClickJavaLangObjectNullViewGONEViewVISIBLE = 0;
        boolean iTryClickJavaLangObjectNull = false;
        java.lang.String tryAgainText = mTryAgainText;
        base.shgardi.basestructure.interfaces.OnRetryClick iTryClick = mITryClick;
        java.lang.String text = mText;

        if ((dirtyFlags & 0x9L) != 0) {
        }
        if ((dirtyFlags & 0xaL) != 0) {



                // read iTryClick == null
                iTryClickJavaLangObjectNull = (iTryClick) == (null);
            if((dirtyFlags & 0xaL) != 0) {
                if(iTryClickJavaLangObjectNull) {
                        dirtyFlags |= 0x20L;
                }
                else {
                        dirtyFlags |= 0x10L;
                }
            }


                // read iTryClick == null ? View.GONE : View.VISIBLE
                iTryClickJavaLangObjectNullViewGONEViewVISIBLE = ((iTryClickJavaLangObjectNull) ? (android.view.View.GONE) : (android.view.View.VISIBLE));
        }
        if ((dirtyFlags & 0xcL) != 0) {
        }
        // batch finished
        if ((dirtyFlags & 0xcL) != 0) {
            // api target 1

            androidx.databinding.adapters.TextViewBindingAdapter.setText(this.mboundView1, text);
        }
        if ((dirtyFlags & 0x9L) != 0) {
            // api target 1

            androidx.databinding.adapters.TextViewBindingAdapter.setText(this.mboundView2, tryAgainText);
        }
        if ((dirtyFlags & 0xaL) != 0) {
            // api target 1

            this.mboundView2.setVisibility(iTryClickJavaLangObjectNullViewGONEViewVISIBLE);
        }
        if ((dirtyFlags & 0x8L) != 0) {
            // api target 1

            this.mboundView2.setOnClickListener(mCallback1);
        }
    }
    // Listener Stub Implementations
    // callback impls
    public final void _internalCallbackOnClick(int sourceId , android.view.View callbackArg_0) {
        // localize variables for thread safety
        // iTryClick != null
        boolean iTryClickJavaLangObjectNull = false;
        // iTryClick
        base.shgardi.basestructure.interfaces.OnRetryClick iTryClick = mITryClick;



        iTryClickJavaLangObjectNull = (iTryClick) != (null);
        if (iTryClickJavaLangObjectNull) {


            iTryClick.onRetry();
        }
    }
    // dirty flag
    private  long mDirtyFlags = 0xffffffffffffffffL;
    /* flag mapping
        flag 0 (0x1L): tryAgainText
        flag 1 (0x2L): iTryClick
        flag 2 (0x3L): text
        flag 3 (0x4L): null
        flag 4 (0x5L): iTryClick == null ? View.GONE : View.VISIBLE
        flag 5 (0x6L): iTryClick == null ? View.GONE : View.VISIBLE
    flag mapping end*/
    //end
}