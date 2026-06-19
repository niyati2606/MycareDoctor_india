package com.mycaredoctor_india.model.NotificationListResponse;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class NotificationList {
    @SerializedName("code")
    @Expose
    private Integer code;
    @SerializedName("data")
    @Expose
    private List<Datum> data = null;
    @SerializedName("totalpage")
    @Expose
    private Integer totalpage;
    @SerializedName("count")
    @Expose
    private Integer count;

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

    public Integer getTotalpage() {
        return totalpage;
    }

    public void setTotalpage(Integer totalpage) {
        this.totalpage = totalpage;
    }

    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }

    public class Datum {

        @SerializedName("id")
        @Expose
        private Integer id;
        @SerializedName("miliseconds")
        @Expose
        private Integer miliseconds;

        @SerializedName("title")
        @Expose
        private String title;
        @SerializedName("description")
        @Expose
        private String description;

        @SerializedName("is_read")
        @Expose
        private String is_read;

        @SerializedName("notificaiton_type")
        @Expose
        private String notificaitonType;
        @SerializedName("notificaiton_to")
        @Expose
        private Integer notificaitonTo;
        @SerializedName("datetime")
        @Expose
        private String datetime;

        public Integer getMiliseconds() {
            return miliseconds;
        }

        public void setMiliseconds(Integer miliseconds) {
            this.miliseconds = miliseconds;
        }

        public String getIs_read() {
            return is_read;
        }

        public void setIs_read(String is_read) {
            this.is_read = is_read;
        }

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getNotificaitonType() {
            return notificaitonType;
        }

        public void setNotificaitonType(String notificaitonType) {
            this.notificaitonType = notificaitonType;
        }

        public Integer getNotificaitonTo() {
            return notificaitonTo;
        }

        public void setNotificaitonTo(Integer notificaitonTo) {
            this.notificaitonTo = notificaitonTo;
        }

        public String getDatetime() {
            return datetime;
        }

        public void setDatetime(String datetime) {
            this.datetime = datetime;
        }


    }

}
