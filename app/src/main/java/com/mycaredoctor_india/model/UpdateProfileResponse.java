package com.mycaredoctor_india.model;


import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class UpdateProfileResponse {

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
        @SerializedName("email")
        @Expose
        private String email;
        @SerializedName("name")
        @Expose
        private String name;
        @SerializedName("phone")
        @Expose
        private String phone;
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
        @SerializedName("country_id")
        @Expose
        private String countryId;
        @SerializedName("state_id")
        @Expose
        private String stateId;
        @SerializedName("image")
        @Expose
        private String image;
        @SerializedName("my_care_id")
        @Expose
        private String myCareId;
        @SerializedName("dr_clinic_address")
        @Expose
        private String address;
        @SerializedName("dr_clinic_name")
        @Expose
        private String dr_clinic_name;

        @SerializedName("expertise_type")
        @Expose
        private String expertise_type;

        @SerializedName("morning_start_time")
        @Expose
        private String morningStartTime;
        @SerializedName("morning_end_time")
        @Expose
        private String morningEndTime;
        @SerializedName("evening_start_time")
        @Expose
        private String eveningStartTime;
        @SerializedName("evening_end_time")
        @Expose
        private String eveningEndTime;

        @SerializedName("country_code")
        @Expose
        private String country_code;
        @SerializedName("country_code_name")
        @Expose
        private String country_code_name;
        @SerializedName("bank_name")
        @Expose
        private String bank_name;
        @SerializedName("branch_name")
        @Expose
        private String branch_name;
        @SerializedName("ac_number")
        @Expose
        private String ac_number;
        @SerializedName("ifs_code")
        @Expose
        private String ifs_code;
        @SerializedName("note")
        @Expose
        private String note;

        public String getExpertise_type() {
            return expertise_type;
        }

        public void setExpertise_type(String expertise_type) {
            this.expertise_type = expertise_type;
        }

        public String getDr_clinic_name() {
            return dr_clinic_name;
        }

        public void setDr_clinic_name(String dr_clinic_name) {
            this.dr_clinic_name = dr_clinic_name;
        }

        public String getBank_name() {
            return bank_name;
        }

        public void setBank_name(String bank_name) {
            this.bank_name = bank_name;
        }

        public String getBranch_name() {
            return branch_name;
        }

        public void setBranch_name(String branch_name) {
            this.branch_name = branch_name;
        }

        public String getAc_number() {
            return ac_number;
        }

        public void setAc_number(String ac_number) {
            this.ac_number = ac_number;
        }

        public String getIfs_code() {
            return ifs_code;
        }

        public void setIfs_code(String ifs_code) {
            this.ifs_code = ifs_code;
        }

        public String getNote() {
            return note;
        }

        public void setNote(String note) {
            this.note = note;
        }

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

        public String getImage() {
            return image;
        }

        public void setImage(String image) {
            this.image = image;
        }

        public String getMyCareId() {
            return myCareId;
        }

        public void setMyCareId(String myCareId) {
            this.myCareId = myCareId;
        }

        public String getAddress() {
            return address;
        }

        public void setAddress(String address) {
            this.address = address;
        }

        public String getMorningStartTime() {
            return morningStartTime;
        }

        public void setMorningStartTime(String morningStartTime) {
            this.morningStartTime = morningStartTime;
        }

        public String getMorningEndTime() {
            return morningEndTime;
        }

        public void setMorningEndTime(String morningEndTime) {
            this.morningEndTime = morningEndTime;
        }

        public String getEveningStartTime() {
            return eveningStartTime;
        }

        public void setEveningStartTime(String eveningStartTime) {
            this.eveningStartTime = eveningStartTime;
        }

        public String getEveningEndTime() {
            return eveningEndTime;
        }

        public void setEveningEndTime(String eveningEndTime) {
            this.eveningEndTime = eveningEndTime;
        }

    }

}
