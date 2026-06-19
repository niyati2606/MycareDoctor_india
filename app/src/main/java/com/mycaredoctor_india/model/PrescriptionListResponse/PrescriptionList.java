package com.mycaredoctor_india.model.PrescriptionListResponse;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class PrescriptionList {
    @SerializedName("id")
    @Expose
    private Integer id;
    @SerializedName("physician_user_id")
    @Expose
    private Integer physicianUserId;
    @SerializedName("physicianname")
    @Expose
    private String physicianname;
    @SerializedName("filepath")
    @Expose
    private String filepath;
    @SerializedName("patient_user_id")
    @Expose
    private Integer patientUserId;
    @SerializedName("patientname")
    @Expose
    private String patientname;
    @SerializedName("status")
    @Expose
    private String status;
    @SerializedName("is_redeemed")
    @Expose
    private String isRedeemed;
    @SerializedName("start_date")
    @Expose
    private String startDate;
    @SerializedName("expire_date")
    @Expose
    private String expireDate;
    @SerializedName("is_expire")
    @Expose
    private String isExpire;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getPhysicianUserId() {
        return physicianUserId;
    }

    public void setPhysicianUserId(Integer physicianUserId) {
        this.physicianUserId = physicianUserId;
    }

    public String getPhysicianname() {
        return physicianname;
    }

    public void setPhysicianname(String physicianname) {
        this.physicianname = physicianname;
    }

    public String getFilepath() {
        return filepath;
    }

    public void setFilepath(String filepath) {
        this.filepath = filepath;
    }

    public Integer getPatientUserId() {
        return patientUserId;
    }

    public void setPatientUserId(Integer patientUserId) {
        this.patientUserId = patientUserId;
    }

    public String getPatientname() {
        return patientname;
    }

    public void setPatientname(String patientname) {
        this.patientname = patientname;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getIsRedeemed() {
        return isRedeemed;
    }

    public void setIsRedeemed(String isRedeemed) {
        this.isRedeemed = isRedeemed;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getExpireDate() {
        return expireDate;
    }

    public void setExpireDate(String expireDate) {
        this.expireDate = expireDate;
    }

    public String getIsExpire() {
        return isExpire;
    }

    public void setIsExpire(String isExpire) {
        this.isExpire = isExpire;
    }
}
