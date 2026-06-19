package com.mycaredoctor_india.chat;

public class Sender {
    public Data data;
    public String to;
    public Notification notification;

    public Sender(Data data,Notification notification,String to) {
        this.data = data;
       this.notification = notification;
        this.to = to;
    }

}
