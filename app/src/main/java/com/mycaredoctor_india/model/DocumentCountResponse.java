package com.mycaredoctor_india.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class DocumentCountResponse {

    @SerializedName("code")
    @Expose
    private Integer code;
    @SerializedName("message")
    @Expose
    private String message;
    @SerializedName("data")
    @Expose
    private Data data;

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

    public Data getData() {
        return data;
    }

    public void setData(Data data) {
        this.data = data;
    }

    public class Data {
        @SerializedName("prescription_count")
        @Expose
        private Integer prescriptionCount;
        @SerializedName("physician_comment_count")
        @Expose
        private Integer physicianCommentCount;

        public Integer getPrescriptionCount() {
            return prescriptionCount;
        }

        public void setPrescriptionCount(Integer prescriptionCount) {
            this.prescriptionCount = prescriptionCount;
        }

        public Integer getPhysicianCommentCount() {
            return physicianCommentCount;
        }

        public void setPhysicianCommentCount(Integer physicianCommentCount) {
            this.physicianCommentCount = physicianCommentCount;
        }
    }
}

