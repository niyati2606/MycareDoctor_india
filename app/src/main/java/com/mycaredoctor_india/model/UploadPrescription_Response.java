package com.mycaredoctor_india.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class UploadPrescription_Response {
    @SerializedName("code")
    @Expose
    private Integer code;
    @SerializedName("data")
    @Expose
    private List<Datum> data = null;
    @SerializedName("message")
    @Expose
    private String message;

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

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
    public class Datum {

        @SerializedName("patient_user_id")
        @Expose
        private String patientUserId;
        @SerializedName("physician_user_id")
        @Expose
        private String physicianUserId;
        @SerializedName("drug_name")
        @Expose
        private String drugName;
        @SerializedName("patientname")
        @Expose
        private String patientname;
        @SerializedName("start_date")
        @Expose
        private String startDate;
        @SerializedName("end_date")
        @Expose
        private String endDate;
        @SerializedName("redemcode")
        @Expose
        private Integer redemcode;
        @SerializedName("physician_name")
        @Expose
        private String physicianName;

        public String getPatientUserId() {
            return patientUserId;
        }

        public void setPatientUserId(String patientUserId) {
            this.patientUserId = patientUserId;
        }

        public String getPhysicianUserId() {
            return physicianUserId;
        }

        public void setPhysicianUserId(String physicianUserId) {
            this.physicianUserId = physicianUserId;
        }

        public String getDrugName() {
            return drugName;
        }

        public void setDrugName(String drugName) {
            this.drugName = drugName;
        }

        public String getPatientname() {
            return patientname;
        }

        public void setPatientname(String patientname) {
            this.patientname = patientname;
        }

        public String getStartDate() {
            return startDate;
        }

        public void setStartDate(String startDate) {
            this.startDate = startDate;
        }

        public String getEndDate() {
            return endDate;
        }

        public void setEndDate(String endDate) {
            this.endDate = endDate;
        }

        public Integer getRedemcode() {
            return redemcode;
        }

        public void setRedemcode(Integer redemcode) {
            this.redemcode = redemcode;
        }

        public String getPhysicianName() {
            return physicianName;
        }

        public void setPhysicianName(String physicianName) {
            this.physicianName = physicianName;
        }

    }
}

