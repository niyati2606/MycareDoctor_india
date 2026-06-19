package com.mycaredoctor_india.model.MyHospitalResponse;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class MyHospitalResponse {
    @SerializedName("code")
    @Expose
    private Integer code;
    @SerializedName("data")
    @Expose
    private List<MyHospitalList> data = null;

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public List<MyHospitalList> getData() {
        return data;
    }

    public void setData(List<MyHospitalList> data) {
        this.data = data;
    }
}
