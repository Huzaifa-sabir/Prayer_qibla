package com.huzaifa.prayerqibla.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.huzaifa.prayerqibla.fragment.DuaListFragment;

public class DuaTabPagerAdapter extends FragmentStateAdapter {

    private static final String[] CATEGORIES = {"All", "Morning & Evening", "Prayer & Worship", "Favorites"};

    public DuaTabPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        String category = (position >= 0 && position < CATEGORIES.length) ? CATEGORIES[position] : "All";
        return DuaListFragment.newInstance(category);
    }

    @Override
    public int getItemCount() {
        return CATEGORIES.length;
    }

    public static String getCategoryName(int position) {
        if (position >= 0 && position < CATEGORIES.length) {
            return CATEGORIES[position];
        }
        return "All";
    }
}