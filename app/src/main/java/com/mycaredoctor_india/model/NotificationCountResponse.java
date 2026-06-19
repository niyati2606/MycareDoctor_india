package com.mycaredoctor_india.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class NotificationCountResponse {
    @SerializedName("code")
    @Expose
    private Integer code;
    @SerializedName("notificationcount")
    @Expose
    private Integer notificationcount;

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public Integer getNotificationcount() {
        return notificationcount;
    }

    public void setNotificationcount(Integer notificationcount) {
        this.notificationcount = notificationcount;
    }
}
