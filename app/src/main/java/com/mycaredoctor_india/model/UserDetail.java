package com.mycaredoctor_india.model;

public class UserDetail {
    private String userid;
    private  String fcm;
    private String username;
    private String email;
    private String number;
    private String image;
    private String status;
    private String os;

    public UserDetail(String userid, String username, String email, String number, String image, String fcm,
            String status,String os) {
        this.userid = userid;
        this.username = username;
        this.email = email;
        this.number = number;
        this.image = image;
        this.fcm=fcm;
        this.status = status;
        this.os = os;
    }

    public String getFcm() {
        return fcm;
    }

    public void setFcm(String fcm) {
        this.fcm = fcm;
    }

    public String getOs() {
        return os;
    }

    public void setOs(String os) {
        this.os = os;
    }

    public UserDetail() {
    }

    public String getUserid() {
        return userid;
    }

    public void setUserid(String userid) {
        this.userid = userid;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
