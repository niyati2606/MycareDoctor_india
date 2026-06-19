package com.mycaredoctor_india.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class MedicalData implements Serializable {

    @SerializedName("history_type")
    @Expose
    private String historyType;
    @SerializedName("diseas_type")
    @Expose
    private String diseasType;
    @SerializedName("diseas_date")
    @Expose
    private String diseasDate;
    @SerializedName("affected_body_part")
    @Expose
    private String affectedBodyPart;
    @SerializedName("note")
    @Expose
    private String note;
    @Expose
    private String patient_habit_count;
    @SerializedName("pain_count")

    public String getPatient_habit_count() {
        return patient_habit_count;
    }

    public void setPatient_habit_count(String patient_habit_count) {
        this.patient_habit_count = patient_habit_count;
    }


    public String getHistoryType() {
        return historyType;
    }

    public void setHistoryType(String historyType) {
        this.historyType = historyType;
    }

    public String getDiseasType() {
        return diseasType;
    }

    public void setDiseasType(String diseasType) {
        this.diseasType = diseasType;
    }

    public String getDiseasDate() {
        return diseasDate;
    }

    public void setDiseasDate(String diseasDate) {
        this.diseasDate = diseasDate;
    }

    public String getAffectedBodyPart() {
        return affectedBodyPart;
    }

    public void setAffectedBodyPart(String affectedBodyPart) {
        this.affectedBodyPart = affectedBodyPart;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }


}
