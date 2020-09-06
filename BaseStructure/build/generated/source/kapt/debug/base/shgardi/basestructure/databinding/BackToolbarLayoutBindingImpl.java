package base.shgardi.basestructure.databinding;
import base.shgardi.basestructure.R;
import base.shgardi.basestructure.BR;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.view.View;
@SuppressWarnings("unchecked")
public class BackToolbarLayoutBindingImpl extends BackToolbarLayoutBinding  {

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
    private final android.widget.LinearLayout mboundView0;
    // variables
    // values
    // listeners
    // Inverse Binding Event Handlers

    public BackToolbarLayoutBindingImpl(@Nullable androidx.databinding.DataBindingComponent bindingComponent, @NonNull View root) {
        this(bindingComponent, root, mapBindings(bindingComponent, root, 5, sIncludes, sViewsWithIds));
    }
    private BackToolbarLayoutBindingImpl(androidx.databinding.DataBindingComponent bindingComponent, View root, Object[] bindings) {
        super(bindingComponent, root, 0
            , (android.widget.ImageView) bindings[2]
            , (android.widget.ImageView) bindings[1]
            , (android.widget.ImageView) bindings[3]
            , (android.widget.TextView) bindings[4]
            );
        this.endIcon.setTag(null);
        this.mboundView0 = (android.widget.LinearLayout) bindings[0];
        this.mboundView0.setTag(null);
        this.startIcon.setTag(null);
        this.titleIcon.setTag(null);
        this.titleTV.setTag(null);
        setRootTag(root);
        // listeners
        invalidateAll();
    }

    @Override
    public void invalidateAll() {
        synchronized(this) {
                mDirtyFlags = 0x10L;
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
        if (BR.startIcon == variableId) {
            setStartIcon((android.graphics.drawable.Drawable) variable);
        }
        else if (BR.title == variableId) {
            setTitle((java.lang.String) variable);
        }
        else if (BR.endIcon == variableId) {
            setEndIcon((android.graphics.drawable.Drawable) variable);
        }
        else if (BR.titleIcon == variableId) {
            setTitleIcon((android.graphics.drawable.Drawable) variable);
        }
        else {
            variableSet = false;
        }
            return variableSet;
    }

    public void setStartIcon(@Nullable android.graphics.drawable.Drawable StartIcon) {
        this.mStartIcon = StartIcon;
        synchronized(this) {
            mDirtyFlags |= 0x1L;
        }
        notifyPropertyChanged(BR.startIcon);
        super.requestRebind();
    }
    public void setTitle(@Nullable java.lang.String Title) {
        this.mTitle = Title;
        synchronized(this) {
            mDirtyFlags |= 0x2L;
        }
        notifyPropertyChanged(BR.title);
        super.requestRebind();
    }
    public void setEndIcon(@Nullable android.graphics.drawable.Drawable EndIcon) {
        this.mEndIcon = EndIcon;
        synchronized(this) {
            mDirtyFlags |= 0x4L;
        }
        notifyPropertyChanged(BR.endIcon);
        super.requestRebind();
    }
    public void setTitleIcon(@Nullable android.graphics.drawable.Drawable TitleIcon) {
        this.mTitleIcon = TitleIcon;
        synchronized(this) {
            mDirtyFlags |= 0x8L;
        }
        notifyPropertyChanged(BR.titleIcon);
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
        android.graphics.drawable.Drawable StartIcon1 = mStartIcon;
        java.lang.String title = mTitle;
        android.graphics.drawable.Drawable EndIcon1 = mEndIcon;
        android.graphics.drawable.Drawable TitleIcon1 = mTitleIcon;

        if ((dirtyFlags & 0x11L) != 0) {
        }
        if ((dirtyFlags & 0x12L) != 0) {
        }
        if ((dirtyFlags & 0x14L) != 0) {
        }
        if ((dirtyFlags & 0x10L) != 0) {

            if((dirtyFlags & 0x10L) != 0) {
                if(base.shgardi.basestructure.localization.LocaleHelper.isArabic(getRoot().getContext())) {
                        dirtyFlags |= 0x40L;
                }
                else {
                        dirtyFlags |= 0x20L;
                }
            }
        }
        if ((dirtyFlags & 0x18L) != 0) {
        }
        // batch finished
        if ((dirtyFlags & 0x10L) != 0) {
            // api target 11
            if(getBuildSdkInt() >= 11) {

                this.endIcon.setRotation(((base.shgardi.basestructure.localization.LocaleHelper.isArabic(getRoot().getContext())) ? (0) : (180)));
            }
        }
        if ((dirtyFlags & 0x14L) != 0) {
            // api target 1

            androidx.databinding.adapters.ImageViewBindingAdapter.setImageDrawable(this.endIcon, EndIcon1);
        }
        if ((dirtyFlags & 0x11L) != 0) {
            // api target 1

            androidx.databinding.adapters.ImageViewBindingAdapter.setImageDrawable(this.startIcon, StartIcon1);
        }
        if ((dirtyFlags & 0x18L) != 0) {
            // api target 1

            androidx.databinding.adapters.ImageViewBindingAdapter.setImageDrawable(this.titleIcon, TitleIcon1);
        }
        if ((dirtyFlags & 0x12L) != 0) {
            // api target 1

            androidx.databinding.adapters.TextViewBindingAdapter.setText(this.titleTV, title);
        }
    }
    // Listener Stub Implementations
    // callback impls
    // dirty flag
    private  long mDirtyFlags = 0xffffffffffffffffL;
    /* flag mapping
        flag 0 (0x1L): startIcon
        flag 1 (0x2L): title
        flag 2 (0x3L): endIcon
        flag 3 (0x4L): titleIcon
        flag 4 (0x5L): null
        flag 5 (0x6L): LocaleHelper.isArabic(context) ? 0 : 180
        flag 6 (0x7L): LocaleHelper.isArabic(context) ? 0 : 180
    flag mapping end*/
    //end
}