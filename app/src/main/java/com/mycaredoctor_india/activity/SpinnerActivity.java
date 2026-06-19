package com.mycaredoctor_india.activity;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.widget.Spinner;

import com.mycaredoctor_india.model.HospitalModel;
import com.mycaredoctor_india.model.HospitalResponse.HospitalList;
import com.mycaredoctor_india.model.ProfileHospitalResponse;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.onclick_listener.OnCheckBoxSelection;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

public class SpinnerActivity extends AppCompatActivity implements OnCheckBoxSelection {

    @BindView(R.id.spinner)
    Spinner spinner;
    ArrayList<HospitalModel> hospitalModels = new ArrayList<>();
    ArrayList<HospitalList> hospitalLists = new ArrayList<>();
    List<ProfileHospitalResponse> selectedHospitalList = new ArrayList<>();
    @BindView(R.id.lstCheckbox)
    RecyclerView lstCheckbox;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_spinner);
        ButterKnife.bind(this);
        HospitalList model = new HospitalList("1", "Test");
        hospitalLists.add(model);

        model = new HospitalList("2", "Abc");
        hospitalLists.add(model);

        model = new HospitalList("3", "Xyz");
        hospitalLists.add(model);

        model = new HospitalList("4", "Android");
        hospitalLists.add(model);

        ProfileHospitalResponse hospitalModel = new ProfileHospitalResponse("1", "Test");
        selectedHospitalList.add(hospitalModel);
        hospitalModel = new ProfileHospitalResponse("4", "Android");
        selectedHospitalList.add(hospitalModel);

        for (int i = 0; i < selectedHospitalList.size(); i++) {

            for (int pos = 0; pos < hospitalLists.size(); pos++) {

                if (selectedHospitalList.get(i).getId() == hospitalLists.get(pos).getId()) {
                    HospitalList modell = new HospitalList(hospitalLists.get(pos).getId(), hospitalLists.get(pos).getHospitalName());
                    model.setSelected(true);
                    hospitalLists.set(Integer.parseInt(hospitalLists.get(pos).getId()),modell);
                }
            }
        }

        lstCheckbox.setLayoutManager(new LinearLayoutManager(SpinnerActivity.this));
    }

//click
    @Override
    public void onClick_CheckBox(int pos, boolean isChecked) {
        hospitalModels.get(pos).setSelected(isChecked);
    }

}
