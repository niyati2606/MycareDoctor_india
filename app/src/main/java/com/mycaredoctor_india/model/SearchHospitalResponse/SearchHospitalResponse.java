package com.mycaredoctor_india.model.SearchHospitalResponse;


import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.mycaredoctor_india.model.HospitalResponse.HospitalList;

import java.util.List;

public class SearchHospitalResponse {
    @SerializedName("code")
    @Expose
    private Integer code;
    @SerializedName("message")
    @Expose
    private String message;
    @SerializedName("data")
    @Expose
    private List<HospitalList> data = null;

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<HospitalList> getData() {
        return data;
    }

    public void setData(List<HospitalList> data) {
        this.data = data;
    }

}
