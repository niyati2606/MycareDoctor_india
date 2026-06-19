package com.mycaredoctor_india.chat;

public class RecentChatModel {
    private String timeStamp;
    private String time;
    private String receiver_id;
    private String receiver_name;
    private String sender_id;
    private String sender_name;
    private String message;
    private String count;
    private String text_id;
    private boolean isseen;
    private String os;


    public RecentChatModel() {
    }

    public RecentChatModel(String timeStamp, String time, String receiver_id, String receiver_name, String sender_id, String sender_name, String message, String count, String text_id, boolean isseen, String os) {
        this.timeStamp = timeStamp;
        this.time = time;
        this.receiver_id = receiver_id;
        this.receiver_name = receiver_name;
        this.sender_id = sender_id;
        this.sender_name = sender_name;
        this.message = message;
        this.count = count;
        this.text_id = text_id;
        this.isseen = isseen;
        this.os = os;

    }

    public String getOs() {
        return os;
    }

    public void setOs(String os) {
        this.os = os;
    }

    public String getText_id() {
        return text_id;
    }

    public void setText_id(String text_id) {
        this.text_id = text_id;
    }

    public boolean isIsseen() {
        return isseen;
    }

    public void setIsseen(boolean isseen) {
        this.isseen = isseen;
    }

    public String getCount() {
        return count;
    }

    public void setCount(String count) {
        this.count = count;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getReceiver_id() {
        return receiver_id;
    }

    public void setReceiver_id(String receiver_id) {
        this.receiver_id = receiver_id;
    }

    public String getReceiver_name() {
        return receiver_name;
    }

    public void setReceiver_name(String receiver_name) {
        this.receiver_name = receiver_name;
    }

    public String getSender_id() {
        return sender_id;
    }

    public void setSender_id(String sender_id) {
        this.sender_id = sender_id;
    }

    public String getSender_name() {
        return sender_name;
    }

    public void setSender_name(String sender_name) {
        this.sender_name = sender_name;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getTimeStamp() {
        return timeStamp;
    }

    public void setTimeStamp(String timeStamp) {
        this.timeStamp = timeStamp;
    }


    @Override
    public String toString() {
        return "RecentChatModel{" +
                "timeStamp='" + timeStamp + '\'' +
                ",time='" + time + '\'' +
                ",receiverId='" + receiver_id + '\'' +
                ",receiverName='" + receiver_name + '\'' +
                ",senderID='" + sender_id + '\'' +
                ",senderName='" + sender_name + '\'' +
                ",count='" + count + '\'' +
                ",text_id='" + text_id + '\'' +
                ",isseen='" + isseen + '\'' +
                ",os='" + os + '\'' +
                "message='" + message + '\'' + '}';
    }
}
