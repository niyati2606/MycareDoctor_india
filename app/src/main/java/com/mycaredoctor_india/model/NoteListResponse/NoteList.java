package com.mycaredoctor_india.model.NoteListResponse;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class NoteList {

    @SerializedName("id")
    @Expose
    private Integer id;
    @SerializedName("patient_user_id")
    @Expose
    private Integer patientUserId;
    @SerializedName("physician_user_id")
    @Expose
    private Integer physicianUserId;
    @SerializedName("patient_name")
    @Expose
    private String patientName;
    @SerializedName("physician_name")
    @Expose
    private String physicianName;
    @SerializedName("editable")
    @Expose
    private String editable;
    @SerializedName("title")
    @Expose
    private String title;
    @SerializedName("comment")
    @Expose
    private String comment;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getPatientUserId() {
        return patientUserId;
    }

    public void setPatientUserId(Integer patientUserId) {
        this.patientUserId = patientUserId;
    }

    public Integer getPhysicianUserId() {
        return physicianUserId;
    }

    public void setPhysicianUserId(Integer physicianUserId) {
        this.physicianUserId = physicianUserId;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getPhysicianName() {
        return physicianName;
    }

    public void setPhysicianName(String physicianName) {
        this.physicianName = physicianName;
    }

    public String getEditable() {
        return editable;
    }

    public void setEditable(String editable) {
        this.editable = editable;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
