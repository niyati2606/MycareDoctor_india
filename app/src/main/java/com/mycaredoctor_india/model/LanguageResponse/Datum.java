package com.mycaredoctor_india.model.LanguageResponse;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;


public class Datum {

    @SerializedName("language_name")
    @Expose
    private String languageName;
    @SerializedName("id")
    @Expose
    private Integer id;
    @SerializedName("lang_code")
    @Expose
    private String langCode;

    public String getLanguageName() {
        return languageName;
    }

    public void setLanguageName(String languageName) {
        this.languageName = languageName;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getLangCode() {
        return langCode;
    }

    public void setLangCode(String langCode) {
        this.langCode = langCode;
    }
}
