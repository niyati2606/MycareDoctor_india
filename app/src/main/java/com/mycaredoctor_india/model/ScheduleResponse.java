package com.mycaredoctor_india.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ScheduleResponse {
    @SerializedName("code")
    @Expose
    private Integer code;

    @SerializedName("message")
    @Expose
    private String message;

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

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public class Datum {

        @SerializedName("id")
        @Expose
        private Integer id;
        @SerializedName("user_id")
        @Expose
        private Integer userId;
        @SerializedName("working_week_start_day")
        @Expose
        private String workingWeekStartDay;
        @SerializedName("morning_start_time")
        @Expose
        private String morningStartTime;
        @SerializedName("morning_end_time")
        @Expose
        private String morningEndTime;
        @SerializedName("evening_start_time")
        @Expose
        private String eveningStartTime;
        @SerializedName("evening_end_time")
        @Expose
        private String eveningEndTime;
        @SerializedName("created_date")
        @Expose
        private String createdDate;
        @SerializedName("created_by")
        @Expose
        private Integer createdBy;
        @SerializedName("is_active")
        @Expose
        private String isActive;
        @SerializedName("updated_date")
        @Expose
        private String updatedDate;
        @SerializedName("updated_by")
        @Expose
        private Integer updatedBy;
        @SerializedName("morning_open_close_flag")
        @Expose
        private String morningOpenCloseFlag;
        @SerializedName("evening_open_close_flag")
        @Expose
        private String eveningOpenCloseFlag;

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }

        public Integer getUserId() {
            return userId;
        }

        public void setUserId(Integer userId) {
            this.userId = userId;
        }

        public String getWorkingWeekStartDay() {
            return workingWeekStartDay;
        }

        public void setWorkingWeekStartDay(String workingWeekStartDay) {
            this.workingWeekStartDay = workingWeekStartDay;
        }

        public String getMorningStartTime() {
            return morningStartTime;
        }

        public void setMorningStartTime(String morningStartTime) {
            this.morningStartTime = morningStartTime;
        }

        public String getMorningEndTime() {
            return morningEndTime;
        }

        public void setMorningEndTime(String morningEndTime) {
            this.morningEndTime = morningEndTime;
        }

        public String getEveningStartTime() {
            return eveningStartTime;
        }

        public void setEveningStartTime(String eveningStartTime) {
            this.eveningStartTime = eveningStartTime;
        }

        public String getEveningEndTime() {
            return eveningEndTime;
        }

        public void setEveningEndTime(String eveningEndTime) {
            this.eveningEndTime = eveningEndTime;
        }

        public String getCreatedDate() {
            return createdDate;
        }

        public void setCreatedDate(String createdDate) {
            this.createdDate = createdDate;
        }

        public Integer getCreatedBy() {
            return createdBy;
        }

        public void setCreatedBy(Integer createdBy) {
            this.createdBy = createdBy;
        }

        public String getIsActive() {
            return isActive;
        }

        public void setIsActive(String isActive) {
            this.isActive = isActive;
        }

        public String getUpdatedDate() {
            return updatedDate;
        }

        public void setUpdatedDate(String updatedDate) {
            this.updatedDate = updatedDate;
        }

        public Integer getUpdatedBy() {
            return updatedBy;
        }

        public void setUpdatedBy(Integer updatedBy) {
            this.updatedBy = updatedBy;
        }

        public String getMorningOpenCloseFlag() {
            return morningOpenCloseFlag;
        }

        public void setMorningOpenCloseFlag(String morningOpenCloseFlag) {
            this.morningOpenCloseFlag = morningOpenCloseFlag;
        }

        public String getEveningOpenCloseFlag() {
            return eveningOpenCloseFlag;
        }

        public void setEveningOpenCloseFlag(String eveningOpenCloseFlag) {
            this.eveningOpenCloseFlag = eveningOpenCloseFlag;
        }

    }
}
