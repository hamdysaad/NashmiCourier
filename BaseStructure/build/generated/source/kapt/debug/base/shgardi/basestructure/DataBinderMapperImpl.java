package base.shgardi.basestructure;

import android.util.SparseArray;
import android.util.SparseIntArray;
import android.view.View;
import androidx.databinding.DataBinderMapper;
import androidx.databinding.DataBindingComponent;
import androidx.databinding.ViewDataBinding;
import base.shgardi.basestructure.databinding.BackToolbarLayoutBindingImpl;
import base.shgardi.basestructure.databinding.BaseActivityToolbarBindingImpl;
import base.shgardi.basestructure.databinding.DefaultEmptyDataLayoutBindingImpl;
import base.shgardi.basestructure.databinding.DefaultErrorLayoutBindingImpl;
import base.shgardi.basestructure.databinding.LayoutLoadingDialogDefaultBindingImpl;
import base.shgardi.basestructure.databinding.ToolbarLayoutBindingImpl;
import java.lang.IllegalArgumentException;
import java.lang.Integer;
import java.lang.Object;
import java.lang.Override;
import java.lang.RuntimeException;
import java.lang.String;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class DataBinderMapperImpl extends DataBinderMapper {
  private static final int LAYOUT_BACKTOOLBARLAYOUT = 1;

  private static final int LAYOUT_BASEACTIVITYTOOLBAR = 2;

  private static final int LAYOUT_DEFAULTEMPTYDATALAYOUT = 3;

  private static final int LAYOUT_DEFAULTERRORLAYOUT = 4;

  private static final int LAYOUT_LAYOUTLOADINGDIALOGDEFAULT = 5;

  private static final int LAYOUT_TOOLBARLAYOUT = 6;

  private static final SparseIntArray INTERNAL_LAYOUT_ID_LOOKUP = new SparseIntArray(6);

  static {
    INTERNAL_LAYOUT_ID_LOOKUP.put(base.shgardi.basestructure.R.layout.back_toolbar_layout, LAYOUT_BACKTOOLBARLAYOUT);
    INTERNAL_LAYOUT_ID_LOOKUP.put(base.shgardi.basestructure.R.layout.base_activity_toolbar, LAYOUT_BASEACTIVITYTOOLBAR);
    INTERNAL_LAYOUT_ID_LOOKUP.put(base.shgardi.basestructure.R.layout.default_empty_data_layout, LAYOUT_DEFAULTEMPTYDATALAYOUT);
    INTERNAL_LAYOUT_ID_LOOKUP.put(base.shgardi.basestructure.R.layout.default_error_layout, LAYOUT_DEFAULTERRORLAYOUT);
    INTERNAL_LAYOUT_ID_LOOKUP.put(base.shgardi.basestructure.R.layout.layout_loading_dialog_default, LAYOUT_LAYOUTLOADINGDIALOGDEFAULT);
    INTERNAL_LAYOUT_ID_LOOKUP.put(base.shgardi.basestructure.R.layout.toolbar_layout, LAYOUT_TOOLBARLAYOUT);
  }

  @Override
  public ViewDataBinding getDataBinder(DataBindingComponent component, View view, int layoutId) {
    int localizedLayoutId = INTERNAL_LAYOUT_ID_LOOKUP.get(layoutId);
    if(localizedLayoutId > 0) {
      final Object tag = view.getTag();
      if(tag == null) {
        throw new RuntimeException("view must have a tag");
      }
      switch(localizedLayoutId) {
        case  LAYOUT_BACKTOOLBARLAYOUT: {
          if ("layout/back_toolbar_layout_0".equals(tag)) {
            return new BackToolbarLayoutBindingImpl(component, view);
          }
          throw new IllegalArgumentException("The tag for back_toolbar_layout is invalid. Received: " + tag);
        }
        case  LAYOUT_BASEACTIVITYTOOLBAR: {
          if ("layout/base_activity_toolbar_0".equals(tag)) {
            return new BaseActivityToolbarBindingImpl(component, view);
          }
          throw new IllegalArgumentException("The tag for base_activity_toolbar is invalid. Received: " + tag);
        }
        case  LAYOUT_DEFAULTEMPTYDATALAYOUT: {
          if ("layout/default_empty_data_layout_0".equals(tag)) {
            return new DefaultEmptyDataLayoutBindingImpl(component, view);
          }
          throw new IllegalArgumentException("The tag for default_empty_data_layout is invalid. Received: " + tag);
        }
        case  LAYOUT_DEFAULTERRORLAYOUT: {
          if ("layout/default_error_layout_0".equals(tag)) {
            return new DefaultErrorLayoutBindingImpl(component, view);
          }
          throw new IllegalArgumentException("The tag for default_error_layout is invalid. Received: " + tag);
        }
        case  LAYOUT_LAYOUTLOADINGDIALOGDEFAULT: {
          if ("layout/layout_loading_dialog_default_0".equals(tag)) {
            return new LayoutLoadingDialogDefaultBindingImpl(component, view);
          }
          throw new IllegalArgumentException("The tag for layout_loading_dialog_default is invalid. Received: " + tag);
        }
        case  LAYOUT_TOOLBARLAYOUT: {
          if ("layout/toolbar_layout_0".equals(tag)) {
            return new ToolbarLayoutBindingImpl(component, view);
          }
          throw new IllegalArgumentException("The tag for toolbar_layout is invalid. Received: " + tag);
        }
      }
    }
    return null;
  }

  @Override
  public ViewDataBinding getDataBinder(DataBindingComponent component, View[] views, int layoutId) {
    if(views == null || views.length == 0) {
      return null;
    }
    int localizedLayoutId = INTERNAL_LAYOUT_ID_LOOKUP.get(layoutId);
    if(localizedLayoutId > 0) {
      final Object tag = views[0].getTag();
      if(tag == null) {
        throw new RuntimeException("view must have a tag");
      }
      switch(localizedLayoutId) {
      }
    }
    return null;
  }

  @Override
  public int getLayoutId(String tag) {
    if (tag == null) {
      return 0;
    }
    Integer tmpVal = InnerLayoutIdLookup.sKeys.get(tag);
    return tmpVal == null ? 0 : tmpVal;
  }

  @Override
  public String convertBrIdToString(int localId) {
    String tmpVal = InnerBrLookup.sKeys.get(localId);
    return tmpVal;
  }

  @Override
  public List<DataBinderMapper> collectDependencies() {
    ArrayList<DataBinderMapper> result = new ArrayList<DataBinderMapper>(1);
    result.add(new androidx.databinding.library.baseAdapters.DataBinderMapperImpl());
    return result;
  }

  private static class InnerBrLookup {
    static final SparseArray<String> sKeys = new SparseArray<String>(8);

    static {
      sKeys.put(0, "_all");
      sKeys.put(1, "endIcon");
      sKeys.put(2, "iTryClick");
      sKeys.put(3, "startIcon");
      sKeys.put(4, "text");
      sKeys.put(5, "title");
      sKeys.put(6, "titleIcon");
      sKeys.put(7, "tryAgainText");
    }
  }

  private static class InnerLayoutIdLookup {
    static final HashMap<String, Integer> sKeys = new HashMap<String, Integer>(6);

    static {
      sKeys.put("layout/back_toolbar_layout_0", base.shgardi.basestructure.R.layout.back_toolbar_layout);
      sKeys.put("layout/base_activity_toolbar_0", base.shgardi.basestructure.R.layout.base_activity_toolbar);
      sKeys.put("layout/default_empty_data_layout_0", base.shgardi.basestructure.R.layout.default_empty_data_layout);
      sKeys.put("layout/default_error_layout_0", base.shgardi.basestructure.R.layout.default_error_layout);
      sKeys.put("layout/layout_loading_dialog_default_0", base.shgardi.basestructure.R.layout.layout_loading_dialog_default);
      sKeys.put("layout/toolbar_layout_0", base.shgardi.basestructure.R.layout.toolbar_layout);
    }
  }
}
