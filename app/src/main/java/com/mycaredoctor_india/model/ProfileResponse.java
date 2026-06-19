package com.mycaredoctor_india.model;


import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ProfileResponse {
    @SerializedName("code")
    @Expose
    private Integer code;
    @SerializedName("data")
    @Expose
    private Data data;

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public Data getData() {
        return data;
    }

    public void setData(Data data) {
        this.data = data;
    }
    public class Hospital {

        @SerializedName("id")
        @Expose
        private String id;
        @SerializedName("hospital_name")
        @Expose
        private String hospitalName;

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
    public class Data {

        @SerializedName("id")
        @Expose
        private Integer id;
        @SerializedName("email")
        @Expose
        private String email;
        @SerializedName("phone")
        @Expose
        private String phone;
        @SerializedName("report_fee")
        @Expose
        private String reportFee;
        @SerializedName("name")
        @Expose
        private String name;
        @SerializedName("address")
        @Expose
        private String address;
        @SerializedName("experiance")
        @Expose
        private String experiance;
        @SerializedName("consultant_fee")
        @Expose
        private String consultantFee;
        @SerializedName("email_is_verify")
        @Expose
        private String emailIsVerify;
        @SerializedName("user_device_id")
        @Expose
        private String userDeviceId;
        @SerializedName("ic_hospital.png")
        @Expose
        private List<ProfileHospitalResponse> hospital = null;
        @SerializedName("access_token")
        @Expose
        private String accessToken;
        @SerializedName("fcmtoken")
        @Expose
        private String fcmtoken;
        @SerializedName("country_id")
        @Expose
        private String countryId;
        @SerializedName("state_id")
        @Expose
        private String stateId;
        @SerializedName("my_care_id")
        @Expose
        private String myCareId;
        @SerializedName("clinic_name")
        @Expose
        private String clinicName;
        @SerializedName("expertise")
        @Expose
        private String expertise;
        @SerializedName("city_id")
        @Expose
        private String cityId;
        @SerializedName("country")
        @Expose
        private String country;
        @SerializedName("state")
        @Expose
        private String state;
        @SerializedName("city")
        @Expose
        private String city;
        @SerializedName("image")
        @Expose
        private String image;
        @SerializedName("expertise_type")
        @Expose
        private String expertiseType;

        @SerializedName("country_code")
        @Expose
        private String country_code;
        @SerializedName("country_code_name")
        @Expose
        private String country_code_name;

        public String getCountry_code() {
            return country_code;
        }

        public void setCountry_code(String country_code) {
            this.country_code = country_code;
        }

        public String getCountry_code_name() {
            return country_code_name;
        }

        public void setCountry_code_name(String country_code_name) {
            this.country_code_name = country_code_name;
        }

        public String getReportFee() {
            return reportFee;
        }

        public void setReportFee(String reportFee) {
            this.reportFee = reportFee;
        }

        public String getExpertiseType() {
            return expertiseType;
        }

        public void setExpertiseType(String expertiseType) {
            this.expertiseType = expertiseType;
        }

        public String getConsultantFee() {
            return consultantFee;
        }

        public void setConsultantFee(String consultantFee) {
            this.consultantFee = consultantFee;
        }

        public String getExperiance() {
            return experiance;
        }

        public void setExperiance(String experiance) {
            this.experiance = experiance;
        }

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPhone() {
            return phone;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getAddress() {
            return address;
        }

        public void setAddress(String address) {
            this.address = address;
        }

        public String getEmailIsVerify() {
            return emailIsVerify;
        }

        public void setEmailIsVerify(String emailIsVerify) {
            this.emailIsVerify = emailIsVerify;
        }

        public String getUserDeviceId() {
            return userDeviceId;
        }

        public void setUserDeviceId(String userDeviceId) {
            this.userDeviceId = userDeviceId;
        }

        public List<ProfileHospitalResponse> getHospital() {
            return hospital;
        }

        public void setHospital(List<ProfileHospitalResponse> hospital) {
            this.hospital = hospital;
        }

        public String getAccessToken() {
            return accessToken;
        }

        public void setAccessToken(String accessToken) {
            this.accessToken = accessToken;
        }

        public String getFcmtoken() {
            return fcmtoken;
        }

        public void setFcmtoken(String fcmtoken) {
            this.fcmtoken = fcmtoken;
        }

        public String getCountryId() {
            return countryId;
        }

        public void setCountryId(String countryId) {
            this.countryId = countryId;
        }

        public String getStateId() {
            return stateId;
        }

        public void setStateId(String stateId) {
            this.stateId = stateId;
        }

        public String getMyCareId() {
            return myCareId;
        }

        public void setMyCareId(String myCareId) {
            this.myCareId = myCareId;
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

        public String getCityId() {
            return cityId;
        }

        public void setCityId(String cityId) {
            this.cityId = cityId;
        }

        public String getCountry() {
            return country;
        }

        public void setCountry(String country) {
            this.country = country;
        }

        public String getState() {
            return state;
        }

        public void setState(String state) {
            this.state = state;
        }

        public String getCity() {
            return city;
        }

        public void setCity(String city) {
            this.city = city;
        }

        public String getImage() {
            return image;
        }

        public void setImage(String image) {
            this.image = image;
        }

    }

}
