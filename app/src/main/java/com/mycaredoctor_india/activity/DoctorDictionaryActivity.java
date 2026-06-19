package com.mycaredoctor_india.activity;

import com.google.android.material.tabs.TabLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import androidx.appcompat.widget.AppCompatTextView;
import android.view.View;

import com.mycaredoctor_india.R;
import com.mycaredoctor_india.dialog.TockenDialog;
import com.mycaredoctor_india.fragment.LaboratoryFragment;
import com.mycaredoctor_india.fragment.PatientFragment;
import com.mycaredoctor_india.fragment.PharmacyFragment;
import com.mycaredoctor_india.util.AppUtils;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class DoctorDictionaryActivity extends BaseActivity {
    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    TockenDialog dialog;
    @BindView(R.id.viewpager)
    ViewPager viewpager;
    @BindView(R.id.tabLayout)
    TabLayout tabLayout;
    ViewPagerAdapter viewPagerAdapter;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_dictionary);
        ButterKnife.bind(this);
        initview();
    }

    private void initview() {
        dialog = new TockenDialog(this);
        txtHeaderTitle.setText(R.string.MycareDictionary);
        setupViewPager(viewpager);
        tabLayout.setupWithViewPager(viewpager);
    }
    private void setupViewPager(ViewPager viewPager) {
        if (viewPagerAdapter == null) {
            viewPagerAdapter = new ViewPagerAdapter(getSupportFragmentManager());
            viewPagerAdapter.addFragment(new PatientFragment(), "Patient");
            viewPagerAdapter.addFragment(new PharmacyFragment(), "Pharmacy");
            viewPagerAdapter.addFragment(new LaboratoryFragment(), "Laboratory");
        }
        viewPager.setOffscreenPageLimit(3);
        tabLayout.setupWithViewPager(viewPager);
        viewPager.setAdapter(viewPagerAdapter);
    }
    class ViewPagerAdapter extends FragmentPagerAdapter {
        private final List<Fragment> mFragmentList = new ArrayList<>();
        private final List<String> mFragmentTitleList = new ArrayList<>();

        ViewPagerAdapter(FragmentManager manager) {
            super(manager);
        }

        @Override
        public Fragment getItem(int position) {
            return mFragmentList.get(position);
        }

        @Override
        public int getCount() {
            return mFragmentList.size();
        }

        void addFragment(Fragment fragment, String title) {
            mFragmentList.add(fragment);
            mFragmentTitleList.add(title);
        }

        @Override
        public CharSequence getPageTitle(int position) {
            return mFragmentTitleList.get(position);
        }
    }


    //click
    @OnClick({R.id.ivBackArrow, R.id.ivRight})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.ivBackArrow:
                finish();
                AppUtils.finishFromLeftToRight(this);
                break;
            case R.id.ivRight:
                dialog.show();
                break;
        }
    }

}