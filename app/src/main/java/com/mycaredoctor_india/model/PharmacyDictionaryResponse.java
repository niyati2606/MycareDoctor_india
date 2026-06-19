package com.mycaredoctor_india.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class PharmacyDictionaryResponse {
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

        @SerializedName("pharmacy_id")
        @Expose
        private String pharmacyId;
        @SerializedName("pharmacy_name")
        @Expose
        private String pharmacyName;
        @SerializedName("flageprescription")
        @Expose
        private String flageprescription;
        @SerializedName("pharmacy_address")
        @Expose
        private String pharmacyAddress;
        @SerializedName("email")
        @Expose
        private String email;
        @SerializedName("phone")
        @Expose
        private String phone;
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

        public String getPharmacyId() {
            return pharmacyId;
        }

        public void setPharmacyId(String pharmacyId) {
            this.pharmacyId = pharmacyId;
        }

        public String getPharmacyName() {
            return pharmacyName;
        }

        public void setPharmacyName(String pharmacyName) {
            this.pharmacyName = pharmacyName;
        }

        public String getPharmacyAddress() {
            return pharmacyAddress;
        }

        public void setPharmacyAddress(String pharmacyAddress) {
            this.pharmacyAddress = pharmacyAddress;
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
