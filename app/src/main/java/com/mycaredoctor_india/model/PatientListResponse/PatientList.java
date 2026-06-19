package com.mycaredoctor_india.model.PatientListResponse;


import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class PatientList {

    @SerializedName("patient_id")
    @Expose
    private Integer patientId;
    @SerializedName("name")
    @Expose
    private String name;
    @SerializedName("status")
    @Expose
    private String status;
    @SerializedName("remark")
    @Expose
    private String remark;
    @SerializedName("appointment_history")
    @Expose
    private List<Object> appointmentHistory = null;
    @SerializedName("tobacco_product")
    @Expose
    private List<TobaccoProduct> tobaccoProduct = null;
    @SerializedName("email")
    @Expose
    private String email;
    @SerializedName("mobile")
    @Expose
    private String mobile;
    @SerializedName("tobacco_duration")
    @Expose
    private String tobaccoDuration;
    @SerializedName("tobacco")
    @Expose
    private String tobacco;
    @SerializedName("alcohol")
    @Expose
    private String alcohol;
    @SerializedName("alcohol_duration")
    @Expose
    private String alcoholDuration;
    @SerializedName("drug")
    @Expose
    private String drug;
    @SerializedName("drug_product")
    @Expose
    private List<DrugProduct> drugProduct = null;
    @SerializedName("patient_habit_count")
    @Expose
    private String patientHabitCount;
    @SerializedName("drug_duration")
    @Expose
    private String drugDuration;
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
    @SerializedName("allergy_name")
    @Expose
    private String allergyName;
    @SerializedName("allergyflag")
    @Expose
    private String allergyflag;
    @SerializedName("medical_data")
    @Expose
    private List<MedicalDatum> medicalData = null;
    @SerializedName("personal_history")
    @Expose
    private String personalHistory;
    @SerializedName("pain_history")
    @Expose
    private List<PainHistory> painHistory = null;
    @SerializedName("medicalsurgery")
    @Expose
    private String medicalsurgery;
    @SerializedName("medicalfamily")
    @Expose
    private String medicalfamily;
    @SerializedName("insurance_holder")
    @Expose
    private String insuranceHolder;
    @SerializedName("insurance_number")
    @Expose
    private String insuranceNumber;
    @SerializedName("insurance_type")
    @Expose
    private String insuranceType;
    @SerializedName("blood_type")
    @Expose
    private String bloodType;
    @SerializedName("ethnicity")
    @Expose
    private String ethnicity;
    @SerializedName("image")
    @Expose
    private String image;

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Integer getPatientId() {
        return patientId;
    }

    public void setPatientId(Integer patientId) {
        this.patientId = patientId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<Object> getAppointmentHistory() {
        return appointmentHistory;
    }

    public void setAppointmentHistory(List<Object> appointmentHistory) {
        this.appointmentHistory = appointmentHistory;
    }

    public List<TobaccoProduct> getTobaccoProduct() {
        return tobaccoProduct;
    }

    public void setTobaccoProduct(List<TobaccoProduct> tobaccoProduct) {
        this.tobaccoProduct = tobaccoProduct;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getTobaccoDuration() {
        return tobaccoDuration;
    }

    public void setTobaccoDuration(String tobaccoDuration) {
        this.tobaccoDuration = tobaccoDuration;
    }

    public String getTobacco() {
        return tobacco;
    }

    public void setTobacco(String tobacco) {
        this.tobacco = tobacco;
    }

    public String getAlcohol() {
        return alcohol;
    }

    public void setAlcohol(String alcohol) {
        this.alcohol = alcohol;
    }

    public String getAlcoholDuration() {
        return alcoholDuration;
    }

    public void setAlcoholDuration(String alcoholDuration) {
        this.alcoholDuration = alcoholDuration;
    }

    public String getDrug() {
        return drug;
    }

    public void setDrug(String drug) {
        this.drug = drug;
    }

    public List<DrugProduct> getDrugProduct() {
        return drugProduct;
    }

    public void setDrugProduct(List<DrugProduct> drugProduct) {
        this.drugProduct = drugProduct;
    }

    public String getPatientHabitCount() {
        return patientHabitCount;
    }

    public void setPatientHabitCount(String patientHabitCount) {
        this.patientHabitCount = patientHabitCount;
    }

    public String getDrugDuration() {
        return drugDuration;
    }

    public void setDrugDuration(String drugDuration) {
        this.drugDuration = drugDuration;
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

    public String getAllergyName() {
        return allergyName;
    }

    public void setAllergyName(String allergyName) {
        this.allergyName = allergyName;
    }

    public String getAllergyflag() {
        return allergyflag;
    }

    public void setAllergyflag(String allergyflag) {
        this.allergyflag = allergyflag;
    }

    public List<MedicalDatum> getMedicalData() {
        return medicalData;
    }

    public void setMedicalData(List<MedicalDatum> medicalData) {
        this.medicalData = medicalData;
    }

    public String getPersonalHistory() {
        return personalHistory;
    }

    public void setPersonalHistory(String personalHistory) {
        this.personalHistory = personalHistory;
    }

    public String getMedicalsurgery() {
        return medicalsurgery;
    }

    public void setMedicalsurgery(String medicalsurgery) {
        this.medicalsurgery = medicalsurgery;
    }

    public String getMedicalfamily() {
        return medicalfamily;
    }

    public void setMedicalfamily(String medicalfamily) {
        this.medicalfamily = medicalfamily;
    }

    public String getInsuranceHolder() {
        return insuranceHolder;
    }

    public void setInsuranceHolder(String insuranceHolder) {
        this.insuranceHolder = insuranceHolder;
    }

    public String getInsuranceNumber() {
        return insuranceNumber;
    }

    public void setInsuranceNumber(String insuranceNumber) {
        this.insuranceNumber = insuranceNumber;
    }

    public String getInsuranceType() {
        return insuranceType;
    }

    public void setInsuranceType(String insuranceType) {
        this.insuranceType = insuranceType;
    }

    public String getBloodType() {
        return bloodType;
    }

    public void setBloodType(String bloodType) {
        this.bloodType = bloodType;
    }

    public String getEthnicity() {
        return ethnicity;
    }

    public void setEthnicity(String ethnicity) {
        this.ethnicity = ethnicity;
    }

    public List<PainHistory> getPainHistory() {
        return painHistory;
    }

    public void setPainHistory(List<PainHistory> painHistory) {
        this.painHistory = painHistory;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }
    public class PainHistory {

        @SerializedName("id")
        @Expose
        private Integer id;
        @SerializedName("name")
        @Expose
        private String pain_name;
        @SerializedName("pain_name")
        @Expose
        private String name;
        @SerializedName("patient_id")
        @Expose
        private Integer patientId;
        @SerializedName("pain_id")
        @Expose
        private String painId;
        @SerializedName("pain_score")
        @Expose
        private Integer painScore;
        @SerializedName("created_by")
        @Expose
        private Integer createdBy;
        @SerializedName("created_date")
        @Expose
        private String createdDate;
        @SerializedName("updated_by")
        @Expose
        private Integer updatedBy;
        @SerializedName("updated_date")
        @Expose
        private String updatedDate;
        @SerializedName("is_active")
        @Expose
        private String isActive;
        @SerializedName("patient_habit_count")
        @Expose
        private String patient_habit_count;

        @SerializedName("paint_name")
        @Expose
        private String paintName;

        public String getPaintName() {
            return paintName;
        }

        public void setPaintName(String paintName) {
            this.paintName = paintName;
        }

        public String getPain_name() {
            return pain_name;
        }

        public void setPain_name(String pain_name) {
            this.pain_name = pain_name;
        }

        public String getPatient_habit_count() {
            return patient_habit_count;
        }

        public void setPatient_habit_count(String patient_habit_count) {
            this.patient_habit_count = patient_habit_count;
        }

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }

        public Integer getPatientId() {
            return patientId;
        }

        public void setPatientId(Integer patientId) {
            this.patientId = patientId;
        }

        public String getPainId() {
            return painId;
        }

        public void setPainId(String painId) {
            this.painId = painId;
        }

        public Integer getPainScore() {
            return painScore;
        }

        public void setPainScore(Integer painScore) {
            this.painScore = painScore;
        }

        public Integer getCreatedBy() {
            return createdBy;
        }

        public void setCreatedBy(Integer createdBy) {
            this.createdBy = createdBy;
        }

        public String getCreatedDate() {
            return createdDate;
        }

        public void setCreatedDate(String createdDate) {
            this.createdDate = createdDate;
        }

        public Integer getUpdatedBy() {
            return updatedBy;
        }

        public void setUpdatedBy(Integer updatedBy) {
            this.updatedBy = updatedBy;
        }

        public String getUpdatedDate() {
            return updatedDate;
        }

        public void setUpdatedDate(String updatedDate) {
            this.updatedDate = updatedDate;
        }

        public String getIsActive() {
            return isActive;
        }

        public void setIsActive(String isActive) {
            this.isActive = isActive;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    public class DrugProduct {

        @SerializedName("id")
        @Expose
        private Integer id;
        @SerializedName("name")
        @Expose
        private String name;
        @SerializedName("patient_id")
        @Expose
        private Integer patientId;

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Integer getPatientId() {
            return patientId;
        }

        public void setPatientId(Integer patientId) {
            this.patientId = patientId;
        }

    }
    public class MedicalDatum {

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

    public class TobaccoProduct {

        @SerializedName("id")
        @Expose
        private Integer id;
        @SerializedName("name")
        @Expose
        private String name;
        @SerializedName("habit_id")
        @Expose
        private Object habitId;
        @SerializedName("patient_id")
        @Expose
        private Integer patientId;

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Object getHabitId() {
            return habitId;
        }

        public void setHabitId(Object habitId) {
            this.habitId = habitId;
        }

        public Integer getPatientId() {
            return patientId;
        }

        public void setPatientId(Integer patientId) {
            this.patientId = patientId;
        }
    }

    public class AppointmentHistory {

        @SerializedName("id")
        @Expose
        private String id;
        @SerializedName("date_time")
        @Expose
        private String dateTime;
        @SerializedName("appoinment_status")
        @Expose
        private String appoinmentStatus;
        @SerializedName("dr_user_id")
        @Expose
        private String drUserId;
        @SerializedName("newtime")
        @Expose
        private String newtime;
        @SerializedName("room_name")
        @Expose
        private String room_name;
        @SerializedName("conferance_call")
        @Expose
        private String conferance_call;
        @SerializedName("conferance_user_id")
        @Expose
        private String conferance_user_id;
        @SerializedName("amount")
        @Expose
        private String amount;

        public String getConferance_call() {
            return conferance_call;
        }

        public void setConferance_call(String conferance_call) {
            this.conferance_call = conferance_call;
        }

        public String getConferance_user_id() {
            return conferance_user_id;
        }

        public void setConferance_user_id(String conferance_user_id) {
            this.conferance_user_id = conferance_user_id;
        }

        public String getAmount() {
            return amount;
        }

        public void setAmount(String amount) {
            this.amount = amount;
        }

        public String getRoom_name() {
            return room_name;
        }

        public void setRoom_name(String room_name) {
            this.room_name = room_name;
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getDateTime() {
            return dateTime;
        }

        public void setDateTime(String dateTime) {
            this.dateTime = dateTime;
        }

        public String getAppoinmentStatus() {
            return appoinmentStatus;
        }

        public void setAppoinmentStatus(String appoinmentStatus) {
            this.appoinmentStatus = appoinmentStatus;
        }

        public String getDrUserId() {
            return drUserId;
        }

        public void setDrUserId(String drUserId) {
            this.drUserId = drUserId;
        }

        public String getNewtime() {
            return newtime;
        }

        public void setNewtime(String newtime) {
            this.newtime = newtime;
        }

    }

}
