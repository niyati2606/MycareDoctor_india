package com.mycaredoctor_india.model;


import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class RegisterResponse {
    @SerializedName("code")
    @Expose
    private Integer code;
    @SerializedName("data")
    @Expose
    private Data data;
    @SerializedName("message")
    @Expose
    private String message;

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

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }


    public class Data {

        @SerializedName("doctor_id")
        @Expose
        private Integer doctorId;
        @SerializedName("email_id")
        @Expose
        private String emailId;
        @SerializedName("mobile_no")
        @Expose
        private String mobileNo;
        @SerializedName("Name")
        @Expose
        private String name;
        @SerializedName("country_id")
        @Expose
        private String countryId;
        @SerializedName("state_id")
        @Expose
        private String stateId;
        @SerializedName("city_id")
        @Expose
        private String cityId;
        @SerializedName("expertise")
        @Expose
        private String expertise;
        @SerializedName("clinicName")
        @Expose
        private String clinicName;
        @SerializedName("accosited_type")
        @Expose
        private String accositedType;
        @SerializedName("my_care_id")
        @Expose
        private Integer myCareId;
        @SerializedName("image")
        @Expose
        private String image;
        @SerializedName("access_token")
        @Expose
        private String accessToken;

        @SerializedName("expertise_name")
        @Expose
        private String expertise_name;
        @SerializedName("expertise_type")
        @Expose
        private String expertise_type;
        @SerializedName("dr_clinic_address")
        @Expose
        private String dr_clinic_address;

        public String getExpertise_type() {
            return expertise_type;
        }

        public void setExpertise_type(String expertise_type) {
            this.expertise_type = expertise_type;
        }

        public String getDr_clinic_address() {
            return dr_clinic_address;
        }

        public void setDr_clinic_address(String dr_clinic_address) {
            this.dr_clinic_address = dr_clinic_address;
        }

        public String getExpertise_name() {
            return expertise_name;
        }

        public void setExpertise_name(String expertise_name) {
            this.expertise_name = expertise_name;
        }

        public Integer getDoctorId() {
            return doctorId;
        }

        public void setDoctorId(Integer doctorId) {
            this.doctorId = doctorId;
        }

        public String getEmailId() {
            return emailId;
        }

        public void setEmailId(String emailId) {
            this.emailId = emailId;
        }

        public String getMobileNo() {
            return mobileNo;
        }

        public void setMobileNo(String mobileNo) {
            this.mobileNo = mobileNo;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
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

        public String getCityId() {
            return cityId;
        }

        public void setCityId(String cityId) {
            this.cityId = cityId;
        }

        public String getExpertise() {
            return expertise;
        }

        public void setExpertise(String expertise) {
            this.expertise = expertise;
        }

        public String getClinicName() {
            return clinicName;
        }

        public void setClinicName(String clinicName) {
            this.clinicName = clinicName;
        }

        public String getAccositedType() {
            return accositedType;
        }

        public void setAccositedType(String accositedType) {
            this.accositedType = accositedType;
        }

        public Integer getMyCareId() {
            return myCareId;
        }

        public void setMyCareId(Integer myCareId) {
            this.myCareId = myCareId;
        }

        public String getImage() {
            return image;
        }

        public void setImage(String image) {
            this.image = image;
        }

        public String getAccessToken() {
            return accessToken;
        }

        public void setAccessToken(String accessToken) {
            this.accessToken = accessToken;
        }

    }

}
