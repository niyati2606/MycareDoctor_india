package com.mycaredoctor_india.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class ProfileHospitalResponse {

    @SerializedName("id")
    @Expose
    public String id;
    @SerializedName("hospital_name")
    @Expose
    private String hospitalName;
    private boolean selected;

    public ProfileHospitalResponse(){

    }
    public ProfileHospitalResponse(String id, String hospitalName){
        this.id = id;
        this.hospitalName = hospitalName;

    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public void setHospitalName(String hospitalName) {
        this.hospitalName = hospitalName;
    }
}
