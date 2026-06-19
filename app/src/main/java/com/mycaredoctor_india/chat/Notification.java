package com.mycaredoctor_india.chat;


public class Notification {
    private String body;
    private String title;
    private String type;
    private String messagetype;
    private String click_action;
    private String sound;
    private String android_channel_id;


    public Notification(String body, String title, String type, String messagetype, String click_action, String sound, String android_channel_id) {
        this.body = body;
        this.title = title;
        this.type = type;
        this.messagetype = messagetype;
        this.click_action = click_action;
        this.sound = sound;
        this.android_channel_id = android_channel_id;
    }

    public String getSound() {
        return sound;
    }

    public void setSound(String sound) {
        this.sound = sound;
    }

    public String getAndroid_channel_id() {
        return android_channel_id;
    }

    public void setAndroid_channel_id(String android_channel_id) {
        this.android_channel_id = android_channel_id;
    }

    public String getClick_action() {
        return click_action;
    }

    public void setClick_action(String click_action) {
        this.click_action = click_action;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getMessagetype() {
        return messagetype;
    }

    public void setMessagetype(String messagetype) {
        this.messagetype = messagetype;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}