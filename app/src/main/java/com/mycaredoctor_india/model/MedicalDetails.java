package com.mycaredoctor_india.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class MedicalDetails {
    @SerializedName("name")
    @Expose
    private String name;
    @SerializedName("frequency")
    @Expose
    private String frequency;
    @SerializedName("totaldays")
    @Expose
    private String totaldays;
    @SerializedName("morning")
    @Expose
    private String morning;
    @SerializedName("afternoon")
    @Expose
    private String afternoon;
    @SerializedName("evening")
    @Expose
    private String evening;

    public String getMorning() {
        return morning;
    }

    public void setMorning(String morning) {
        this.morning = morning;
    }

    public String getAfternoon() {
        return afternoon;
    }

    public void setAfternoon(String afternoon) {
        this.afternoon = afternoon;
    }

    public String getEvening() {
        return evening;
    }

    public void setEvening(String evening) {
        this.evening = evening;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getFrequency() {
        return frequency;
    }

    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }

    public String getTotaldays() {
        return totaldays;
    }

    public void setTotaldays(String totaldays) {
        this.totaldays = totaldays;
    }
}
