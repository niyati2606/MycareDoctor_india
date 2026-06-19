package com.mycaredoctor_india.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class LogInResponse {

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


        @SerializedName("id")
        @Expose
        private Integer id;
        @SerializedName("qrcodeimage")
        @Expose
        private String qrcodeimage;
        @SerializedName("email")
        @Expose
        private String email;
        @SerializedName("hospital_id")
        @Expose
        private String hospital_id;
        @SerializedName("flag")
        @Expose
        private String flag;
        @SerializedName("mobile_no")
        @Expose
        private String mobileNo;
        @SerializedName("name")
        @Expose
        private String name;

        @SerializedName("dr_clinic_address")
        @Expose
        private String dr_clinic_address;

        @SerializedName("mycareid")
        @Expose
        private String mycareid;
        @SerializedName("Expertise")
        @Expose
        private String expertise;
        @SerializedName("expertise_type")
        @Expose
        private String expertise_type;

        @SerializedName("clinicName")
        @Expose
        private String clinicName;

        @SerializedName("access_token")
        @Expose
        private String accessToken;
        @SerializedName("accosited_type")
        @Expose
        private String accositedType;
        @SerializedName("city_id")
        @Expose
        private String cityId;
        @SerializedName("state_id")
        @Expose
        private String stateId;
        @SerializedName("country_id")
        @Expose
        private String countryId;
        @SerializedName("image")
        @Expose
        private String image;

        @SerializedName("expertise_name")
        @Expose
        private String expertise_name;

        public String getHospital_id() {
            return hospital_id;
        }

        public void setHospital_id(String hospital_id) {
            this.hospital_id = hospital_id;
        }

        public String getFlag() {
            return flag;
        }

        public void setFlag(String flag) {
            this.flag = flag;
        }

        public String getExpertise_type() {
            return expertise_type;
        }

        public void setExpertise_type(String expertise_type) {
            this.expertise_type = expertise_type;
        }

        public String getClinicName() {
            return clinicName;
        }

        public void setClinicName(String clinicName) {
            this.clinicName = clinicName;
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

        public String getMycareid() {
            return mycareid;
        }

        public void setMycareid(String mycareid) {
            this.mycareid = mycareid;
        }

        public String getExpertise() {
            return expertise;
        }

        public void setExpertise(String expertise) {
            this.expertise = expertise;
        }

        public String getAccessToken() {
            return accessToken;
        }

        public void setAccessToken(String accessToken) {
            this.accessToken = accessToken;
        }

        public String getAccositedType() {
            return accositedType;
        }

        public void setAccositedType(String accositedType) {
            this.accositedType = accositedType;
        }

        public String getCityId() {
            return cityId;
        }

        public void setCityId(String cityId) {
            this.cityId = cityId;
        }

        public String getStateId() {
            return stateId;
        }

        public void setStateId(String stateId) {
            this.stateId = stateId;
        }

        public String getCountryId() {
            return countryId;
        }

        public void setCountryId(String countryId) {
            this.countryId = countryId;
        }

        public String getImage() {
            return image;
        }

        public void setImage(String image) {
            this.image = image;
        }

        public String getQrcodeimage() {
            return qrcodeimage;
        }

        public void setQrcodeimage(String qrcodeimage) {
            this.qrcodeimage = qrcodeimage;
        }
    }
}
