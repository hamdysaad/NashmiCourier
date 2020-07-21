package base.shgardi.basestructure.base;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.Lifecycle;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import java.util.ArrayList;
import java.util.List;

public class BaseViewPager2Adapter extends FragmentStateAdapter {

    private List<Fragment> items = new ArrayList<>();

    public BaseViewPager2Adapter(@NonNull FragmentManager fm , Lifecycle lifecycle) {
        super(fm , lifecycle);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return items.get(position);
    }



    public void addItem(Fragment fragment){

        items.add(fragment);
    }


    @Override
    public int getItemCount() {
        return items.size();
    }
}
