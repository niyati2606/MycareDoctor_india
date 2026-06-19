package com.mycaredoctor_india.model.AddPrescriptionResponse;


import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class AddPrescriptionList {
    @SerializedName("patient_user_id")
    @Expose
    private String patientUserId;
    @SerializedName("physician_user_id")
    @Expose
    private String physicianUserId;
    @SerializedName("drug_name")
    @Expose
    private String drugName;
    @SerializedName("dosage")
    @Expose
    private String dosage;
    @SerializedName("instruction")
    @Expose
    private String instruction;
    @SerializedName("physician_notes")
    @Expose
    private String physicianNotes;
    @SerializedName("patientname")
    @Expose
    private String patientname;
    @SerializedName("start_date")
    @Expose
    private String startDate;
    @SerializedName("end_date")
    @Expose
    private String endDate;
    @SerializedName("pharmacy")
    @Expose
    private String pharmacy;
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

    public String getDosage() {
        return dosage;
    }

    public void setDosage(String dosage) {
        this.dosage = dosage;
    }

    public String getInstruction() {
        return instruction;
    }

    public void setInstruction(String instruction) {
        this.instruction = instruction;
    }

    public String getPhysicianNotes() {
        return physicianNotes;
    }

    public void setPhysicianNotes(String physicianNotes) {
        this.physicianNotes = physicianNotes;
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

    public String getPharmacy() {
        return pharmacy;
    }

    public void setPharmacy(String pharmacy) {
        this.pharmacy = pharmacy;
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
