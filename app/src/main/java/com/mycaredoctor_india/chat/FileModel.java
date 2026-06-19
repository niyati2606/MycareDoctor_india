package com.mycaredoctor_india.chat;

public class FileModel {

    private String type;
    private String url_file;
    private String name_file;


    public FileModel() {
    }

    public FileModel(String type, String url_file, String name_file) {
        this.type = type;
        this.url_file = url_file;
        this.name_file = name_file;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getUrl_file() {
        return url_file;
    }

    public void setUrl_file(String url_file) {
        this.url_file = url_file;
    }

    public String getName_file() {
        return name_file;
    }

    public void setName_file(String name_file) {
        this.name_file = name_file;
    }

}