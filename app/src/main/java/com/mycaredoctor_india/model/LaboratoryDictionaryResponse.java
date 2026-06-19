package com.mycaredoctor_india.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class LaboratoryDictionaryResponse {

    @SerializedName("code")
    @Expose
    private Integer code;
    @SerializedName("data")
    @Expose
    private List<Datum> data = null;

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public List<Datum> getData() {
        return data;
    }

    public void setData(List<Datum> data) {
        this.data = data;
    }

    public class Datum {

        @SerializedName("laboratories_id")
        @Expose
        private String laboratoriesId;
        @SerializedName("laboratories_name")
        @Expose
        private String laboratoriesName;
        @SerializedName("flageprescription")
        @Expose
        private String flageprescription;
        @SerializedName("lab_contact_per_name")
        @Expose
        private Object labContactPerName;
        @SerializedName("laboratories_status")
        @Expose
        private Object laboratoriesStatus;
        @SerializedName("laboratories_address")
        @Expose
        private String laboratoriesAddress;
        @SerializedName("lab_contact_per_no")
        @Expose
        private String labContactPerNo;
        @SerializedName("percentage_sharing")
        @Expose
        private Object percentageSharing;
        @SerializedName("lab_email")
        @Expose
        private String labEmail;
        @SerializedName("country_id")
        @Expose
        private String countryId;
        @SerializedName("state_id")
        @Expose
        private String stateId;
        @SerializedName("city_id")
        @Expose
        private String cityId;
        @SerializedName("lat")
        @Expose
        private String lat;
        @SerializedName("long")
        @Expose
        private String _long;
        @SerializedName("image")
        private String image;

        public String getFlageprescription() {
            return flageprescription;
        }

        public void setFlageprescription(String flageprescription) {
            this.flageprescription = flageprescription;
        }

        public String get_long() {
            return _long;
        }

        public void set_long(String _long) {
            this._long = _long;
        }

        public String getImage() {
            return image;
        }

        public void setImage(String image) {
            this.image = image;
        }

        public String getLaboratoriesId() {
            return laboratoriesId;
        }

        public void setLaboratoriesId(String laboratoriesId) {
            this.laboratoriesId = laboratoriesId;
        }

        public String getLaboratoriesName() {
            return laboratoriesName;
        }

        public void setLaboratoriesName(String laboratoriesName) {
            this.laboratoriesName = laboratoriesName;
        }

        public Object getLabContactPerName() {
            return labContactPerName;
        }

        public void setLabContactPerName(Object labContactPerName) {
            this.labContactPerName = labContactPerName;
        }

        public Object getLaboratoriesStatus() {
            return laboratoriesStatus;
        }

        public void setLaboratoriesStatus(Object laboratoriesStatus) {
            this.laboratoriesStatus = laboratoriesStatus;
        }

        public String getLaboratoriesAddress() {
            return laboratoriesAddress;
        }

        public void setLaboratoriesAddress(String laboratoriesAddress) {
            this.laboratoriesAddress = laboratoriesAddress;
        }

        public String getLabContactPerNo() {
            return labContactPerNo;
        }

        public void setLabContactPerNo(String labContactPerNo) {
            this.labContactPerNo = labContactPerNo;
        }

        public Object getPercentageSharing() {
            return percentageSharing;
        }

        public void setPercentageSharing(Object percentageSharing) {
            this.percentageSharing = percentageSharing;
        }

        public String getLabEmail() {
            return labEmail;
        }

        public void setLabEmail(String labEmail) {
            this.labEmail = labEmail;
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

        public String getLat() {
            return lat;
        }

        public void setLat(String lat) {
            this.lat = lat;
        }

        public String getLong() {
            return _long;
        }

        public void setLong(String _long) {
            this._long = _long;
        }
    }
    }
