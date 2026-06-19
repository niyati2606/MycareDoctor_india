package com.mycaredoctor_india.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class ProfileIndividual_Response {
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
    public class Data {

        @SerializedName("id")
        @Expose
        private Integer id;
        @SerializedName("email")
        @Expose
        private String email;
        @SerializedName("experiance")
        @Expose
        private String experiance;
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
        @SerializedName("report_fee")
        @Expose
        private String reportFee;
        @SerializedName("video_fee")
        @Expose
        private String videoFee;
        @SerializedName("consultant_fee")
        @Expose
        private String consultantFee;
        @SerializedName("phone")
        @Expose
        private String phone;
        @SerializedName("name")
        @Expose
        private String name;
        @SerializedName("address")
        @Expose
        private String address;
        @SerializedName("email_is_verify")
        @Expose
        private String emailIsVerify;
        @SerializedName("user_device_id")
        @Expose
        private String userDeviceId;
        @SerializedName("ic_hospital.png")
        @Expose
        private String hospital;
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
        @SerializedName("expertise")
        @Expose
        private String expertise;
        @SerializedName("expertise_type")
        @Expose
        private String expertiseType;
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

        public String getExperiance() {
            return experiance;
        }

        public void setExperiance(String experiance) {
            this.experiance = experiance;
        }

        public String getReportFee() {
            return reportFee;
        }

        public void setReportFee(String reportFee) {
            this.reportFee = reportFee;
        }

        public String getVideoFee() {
            return videoFee;
        }

        public void setVideoFee(String videoFee) {
            this.videoFee = videoFee;
        }

        public String getConsultantFee() {
            return consultantFee;
        }

        public void setConsultantFee(String consultantFee) {
            this.consultantFee = consultantFee;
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

        public String getHospital() {
            return hospital;
        }

        public void setHospital(String hospital) {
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

        public String getExpertise() {
            return expertise;
        }

        public void setExpertise(String expertise) {
            this.expertise = expertise;
        }

        public String getExpertiseType() {
            return expertiseType;
        }

        public void setExpertiseType(String expertiseType) {
            this.expertiseType = expertiseType;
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
