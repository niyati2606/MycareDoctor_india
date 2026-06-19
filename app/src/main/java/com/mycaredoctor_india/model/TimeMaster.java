package com.mycaredoctor_india.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class TimeMaster {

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
     @SerializedName("morning_open_close_flag")
    @Expose
    private String morning_open_close_flag;
    @SerializedName("evening_open_close_flag")
    @Expose
    private String evening_open_close_flag;

    public TimeMaster() {
    }

    public String getMorning_open_close_flag() {
        return morning_open_close_flag;
    }

    public void setMorning_open_close_flag(String morning_open_close_flag) {
        this.morning_open_close_flag = morning_open_close_flag;
    }

    public String getEvening_open_close_flag() {
        return evening_open_close_flag;
    }

    public void setEvening_open_close_flag(String evening_open_close_flag) {
        this.evening_open_close_flag = evening_open_close_flag;
    }

    public TimeMaster(TimeMaster master) {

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


    public TimeMaster(String workingWeekStartDay, String morningStartTime, String morningEndTime, String eveningStartTime, String eveningEndTime) {
        this.workingWeekStartDay = workingWeekStartDay;
        this.morningStartTime = morningStartTime;
        this.morningEndTime = morningEndTime;
        this.eveningStartTime = eveningStartTime;
        this.eveningEndTime = eveningEndTime;
    }
}
