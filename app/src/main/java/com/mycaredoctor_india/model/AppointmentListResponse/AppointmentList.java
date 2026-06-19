package com.mycaredoctor_india.model.AppointmentListResponse;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class AppointmentList {

    @SerializedName("id")
    @Expose
    private String id;
    @SerializedName("user_id")
    @Expose
    private String userId;
    @SerializedName("payment_id")
    @Expose
    private String payment_id;
    @SerializedName("cancel_comment")
    @Expose
    private String cancel_comment;

    @SerializedName("hospital_appoinment_status")
    @Expose
    private String hospital_appoinment_status;
    @SerializedName("hospital_appoinment_conf_status")
    @Expose
    private String hospital_appoinment_conf_status;

    @SerializedName("appointment_datetime")
    @Expose
    private String appointmentDatetime;
    @SerializedName("hospital_id")
    @Expose
    private String hospital_id;
    @SerializedName("conf_hospital_id")
    @Expose
    private String conf_hospital_id;

    @SerializedName("appointment_time")
    @Expose
    private String appointmentTime;
    @SerializedName("profile_photo")
    @Expose
    private String profile_photo;
    @SerializedName("conferdoctorstatus")
    @Expose
    private String conferdoctorstatus;

    @SerializedName("call_flag")
    @Expose
    private String call_flag;

    @SerializedName("conferance_doctor_name")
    @Expose
    private String conferance_doctor_name;

    @SerializedName("hour")
    @Expose
    private String hour;
    @SerializedName("comment")
    @Expose
    private String comment;
    @SerializedName("minute")
    @Expose
    private String minute;
    @SerializedName("patient_name")
    @Expose
    private String patientName;
    @SerializedName("phone")
    @Expose
    private String phone;
    @SerializedName("status")
    @Expose
    private String status;
    @SerializedName("conferance_call")
    @Expose
    private String conferanceCall;
    @SerializedName("conferance_user_id")
    @Expose
    private String conferanceUserId;
    @SerializedName("newtime")
    @Expose
    private String newtime;
    @SerializedName("amount")
    @Expose
    private String amount;
    @SerializedName("patient_address")
    @Expose
    private String patientAddress;

    public String getCancel_comment() {
        return cancel_comment;
    }

    public void setCancel_comment(String cancel_comment) {
        this.cancel_comment = cancel_comment;
    }

    public String getPayment_id() {
        return payment_id;
    }

    public void setPayment_id(String payment_id) {
        this.payment_id = payment_id;
    }

    public String getHospital_appoinment_status() {
        return hospital_appoinment_status;
    }

    public void setHospital_appoinment_status(String hospital_appoinment_status) {
        this.hospital_appoinment_status = hospital_appoinment_status;
    }

    public String getHospital_appoinment_conf_status() {
        return hospital_appoinment_conf_status;
    }

    public void setHospital_appoinment_conf_status(String hospital_appoinment_conf_status) {
        this.hospital_appoinment_conf_status = hospital_appoinment_conf_status;
    }

    public String getConf_hospital_id() {
        return conf_hospital_id;
    }

    public void setConf_hospital_id(String conf_hospital_id) {
        this.conf_hospital_id = conf_hospital_id;
    }

    public String getHospital_id() {
        return hospital_id;
    }

    public void setHospital_id(String hospital_id) {
        this.hospital_id = hospital_id;
    }

    public String getConferdoctorstatus() {
        return conferdoctorstatus;
    }

    public void setConferdoctorstatus(String conferdoctorstatus) {
        this.conferdoctorstatus = conferdoctorstatus;
    }

    public String getCall_flag() {
        return call_flag;
    }

    public void setCall_flag(String call_flag) {
        this.call_flag = call_flag;
    }

    public String getConferance_doctor_name() {
        return conferance_doctor_name;
    }

    public void setConferance_doctor_name(String conferance_doctor_name) {
        this.conferance_doctor_name = conferance_doctor_name;
    }

    public String getProfile_photo() {
        return profile_photo;
    }

    public void setProfile_photo(String profile_photo) {
        this.profile_photo = profile_photo;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getAppointmentDatetime() {
        return appointmentDatetime;
    }

    public void setAppointmentDatetime(String appointmentDatetime) {
        this.appointmentDatetime = appointmentDatetime;
    }

    public String getAppointmentTime() {
        return appointmentTime;
    }

    public void setAppointmentTime(String appointmentTime) {
        this.appointmentTime = appointmentTime;
    }

    public String getHour() {
        return hour;
    }

    public void setHour(String hour) {
        this.hour = hour;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getMinute() {
        return minute;
    }

    public void setMinute(String minute) {
        this.minute = minute;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getConferanceCall() {
        return conferanceCall;
    }

    public void setConferanceCall(String conferanceCall) {
        this.conferanceCall = conferanceCall;
    }

    public String getConferanceUserId() {
        return conferanceUserId;
    }

    public void setConferanceUserId(String conferanceUserId) {
        this.conferanceUserId = conferanceUserId;
    }

    public String getNewtime() {
        return newtime;
    }

    public void setNewtime(String newtime) {
        this.newtime = newtime;
    }

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    public String getPatientAddress() {
        return patientAddress;
    }

    public void setPatientAddress(String patientAddress) {
        this.patientAddress = patientAddress;
    }


}
