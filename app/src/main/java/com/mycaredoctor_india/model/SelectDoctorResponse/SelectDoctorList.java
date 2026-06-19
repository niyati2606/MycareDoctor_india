package com.mycaredoctor_india.model.SelectDoctorResponse;


import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class SelectDoctorList {

    @SerializedName("user_id")
    @Expose
    private Integer userId;
    @SerializedName("name")
    @Expose
    private String name;
    @SerializedName("hospital_id")
    @Expose
    private String hospital_id;
    @SerializedName("hospital_name_new")
    @Expose
    private String hospital_name_new;

    @SerializedName("phone")
    @Expose
    private String phone;
    @SerializedName("email")
    @Expose
    private String email;
    @SerializedName("address")
    @Expose
    private String address;
    @SerializedName("clinic_name")
    @Expose
    private String clinicName;
    @SerializedName("expertise")
    @Expose
    private String expertise;
    @SerializedName("image")
    @Expose
    private String image;
    @SerializedName("mycareid")
    @Expose
    private String mycareid;

    public String getHospital_id() {
        return hospital_id;
    }

    public void setHospital_id(String hospital_id) {
        this.hospital_id = hospital_id;
    }

    public String getHospital_name_new() {
        return hospital_name_new;
    }

    public void setHospital_name_new(String hospital_name_new) {
        this.hospital_name_new = hospital_name_new;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getClinicName() {
        return clinicName;
    }

    public void setClinicName(String clinicName) {
        this.clinicName = clinicName;
    }

    public String getExpertise() {
        return expertise;
    }

    public void setExpertise(String expertise) {
        this.expertise = expertise;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getMycareid() {
        return mycareid;
    }

    public void setMycareid(String mycareid) {
        this.mycareid = mycareid;
    }
}
