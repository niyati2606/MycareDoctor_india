package com.mycaredoctor_india.model;


public class ChatListModel {

    public String name;
    public String chat;
    public String timeStemp;
    public int image;

    public ChatListModel(String name, String chat, String timeStemp, int image) {
        this.name = name;
        this.chat = chat;
        this.timeStemp = timeStemp;
        this.image = image;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getChat() {
        return chat;
    }

    public void setChat(String chat) {
        this.chat = chat;
    }

    public String getTimeStemp() {
        return timeStemp;
    }

    public void setTimeStemp(String timeStemp) {
        this.timeStemp = timeStemp;
    }

    public int getImage() {
        return image;
    }

    public void setImage(int image) {
        this.image = image;
    }
}
