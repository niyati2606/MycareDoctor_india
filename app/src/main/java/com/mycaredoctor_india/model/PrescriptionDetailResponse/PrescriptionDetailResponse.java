package com.mycaredoctor_india.model.PrescriptionDetailResponse;


import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class PrescriptionDetailResponse {

    @SerializedName("code")
    @Expose
    private Integer code;
    @SerializedName("data")
    @Expose
    private Data data;

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public Data getData() {
        return data;
    }

    public void setData(Data data) {
        this.data = data;
    }

    public class Data {

        @SerializedName("prescription")
        @Expose
        private Prescription prescription;
        @SerializedName("patientinfo")
        @Expose
        private Patientinfo patientinfo;
        @SerializedName("pharmacyinfo")
        @Expose
        private Pharmacyinfo pharmacyinfo;

        public Prescription getPrescription() {
            return prescription;
        }

        public void setPrescription(Prescription prescription) {
            this.prescription = prescription;
        }

        public Patientinfo getPatientinfo() {
            return patientinfo;
        }

        public void setPatientinfo(Patientinfo patientinfo) {
            this.patientinfo = patientinfo;
        }

        public Pharmacyinfo getPharmacyinfo() {
            return pharmacyinfo;
        }

        public void setPharmacyinfo(Pharmacyinfo pharmacyinfo) {
            this.pharmacyinfo = pharmacyinfo;
        }

        public class Patientinfo {

            @SerializedName("user_id")
            @Expose
            private Integer userId;
            @SerializedName("firstname")
            @Expose
            private String firstname;
            @SerializedName("email")
            @Expose
            private String email;
            @SerializedName("phone")
            @Expose
            private String phone;

            public Integer getUserId() {
                return userId;
            }

            public void setUserId(Integer userId) {
                this.userId = userId;
            }

            public String getFirstname() {
                return firstname;
            }

            public void setFirstname(String firstname) {
                this.firstname = firstname;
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

        }

        public class Pharmacyinfo {

            @SerializedName("id")
            @Expose
            private Integer id;
            @SerializedName("name")
            @Expose
            private String name;
            @SerializedName("phone")
            @Expose
            private String phone;
            @SerializedName("fax")
            @Expose
            private String fax;
            @SerializedName("address")
            @Expose
            private String address;
            @SerializedName("email")
            @Expose
            private String email;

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

            public String getPhone() {
                return phone;
            }

            public void setPhone(String phone) {
                this.phone = phone;
            }

            public String getFax() {
                return fax;
            }

            public void setFax(String fax) {
                this.fax = fax;
            }

            public String getAddress() {
                return address;
            }

            public void setAddress(String address) {
                this.address = address;
            }

            public String getEmail() {
                return email;
            }

            public void setEmail(String email) {
                this.email = email;
            }

        }

        public class Prescription {

            @SerializedName("id")
            @Expose
            private Integer id;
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
            @SerializedName("preferred_pharmacy")
            @Expose
            private Integer preferredPharmacy;
            @SerializedName("start_date")
            @Expose
            private String startDate;
            @SerializedName("create_date")
            @Expose
            private String createDate;
            @SerializedName("expired_date")
            @Expose
            private String expiredDate;
            @SerializedName("status")
            @Expose
            private String status;

            public Integer getId() {
                return id;
            }

            public void setId(Integer id) {
                this.id = id;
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

            public Integer getPreferredPharmacy() {
                return preferredPharmacy;
            }

            public void setPreferredPharmacy(Integer preferredPharmacy) {
                this.preferredPharmacy = preferredPharmacy;
            }

            public String getStartDate() {
                return startDate;
            }

            public void setStartDate(String startDate) {
                this.startDate = startDate;
            }

            public String getCreateDate() {
                return createDate;
            }

            public void setCreateDate(String createDate) {
                this.createDate = createDate;
            }

            public String getExpiredDate() {
                return expiredDate;
            }

            public void setExpiredDate(String expiredDate) {
                this.expiredDate = expiredDate;
            }

            public String getStatus() {
                return status;
            }

            public void setStatus(String status) {
                this.status = status;
            }


        }

    }
}
