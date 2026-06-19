package com.mycaredoctor_india.util;

import android.content.Context;
import android.content.SharedPreferences;


import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.mycaredoctor_india.Application;
import com.mycaredoctor_india.retrofit.RestConstant;

import java.lang.reflect.Type;
import java.util.List;


public class MySharedPreferences {

    public static MySharedPreferences mySharedPreferences;
    private String SP_NAME = "MY_CARE_DOCTOR_INDIA";
    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;
    public Gson gson;

    private MySharedPreferences(Context context, Gson gson) {
        sharedPreferences = context.getSharedPreferences(SP_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
        this.gson = gson;
    }

    public static MySharedPreferences getMySharedPreferences() {
        if (mySharedPreferences == null) {
            mySharedPreferences = new MySharedPreferences(Application.getMycareApplication() , new Gson());
        }
        return mySharedPreferences;
    }

    public void setcount(int count) {
        editor.putInt("count", count).apply();
    }

    public int getcount() {
        return sharedPreferences.getInt("count", 0);
    }

    public void clearPreferences() {
        editor.clear().apply();
    }

    public boolean isLogin() {
        return sharedPreferences.getBoolean("isLogin", false);
    }

    public void setLogin(boolean isLogin) {
        editor.putBoolean("isLogin", isLogin).apply();
    }

    public boolean isRemember() {
        return sharedPreferences.getBoolean("isRemember", false);
    }

    public void setRemember(boolean isRemember) {
        editor.putBoolean("isRemember", isRemember).apply();
    }

    public void setDoctorID(Integer role) {
        editor.putInt(String.valueOf(RestConstant.DOCTOR_ID), role).apply();
    }

    public int getDoctorID() {
        return sharedPreferences.getInt(String.valueOf(RestConstant.DOCTOR_ID), 0);
    }




    public void setPosition(Integer role) {
        editor.putInt(RestConstant.Position, role).apply();
    }

    public int getPosition() {
        return sharedPreferences.getInt(RestConstant.Position, 0);
    }

    public void settype(String myCareId) {
        editor.putString(RestConstant.TYPE, myCareId).apply();
    }

    public String gettype() {
        return sharedPreferences.getString(RestConstant.TYPE, "");
    }

    public void setMyCareID(String myCareId) {
        editor.putString(RestConstant.MYCARE_ID, myCareId).apply();
    }

    public String getMyCareID() {
        return sharedPreferences.getString(RestConstant.MYCARE_ID, "");
    }

    public String getDeviceId() {
        return sharedPreferences.getString(RestConstant.DEVICE_Id, "");
    }

    public void setDeviceId(String deviceid) {
        editor.putString(RestConstant.DEVICE_Id, deviceid).apply();
    }

    public String getDoctorName() {
        return sharedPreferences.getString(RestConstant.DOCTOR_NAME,"");
    }
    public String getHospitalId() {
        return sharedPreferences.getString(RestConstant.HOSPITAL_ID, "");
    }

    public void setHospitalId(String deviceid) {
        editor.putString(RestConstant.HOSPITAL_ID, deviceid).apply();
    }
    public void setDoctorName(String name) {
        editor.putString(RestConstant.DOCTOR_NAME, name).apply();
    }

    public String getEmail() {
        return sharedPreferences.getString(RestConstant.EMAIL, "");
    }

    public void setEmail(String email) {
        editor.putString(RestConstant.EMAIL, email).apply();
    }
    public String getcurrentDatetime() {
        return sharedPreferences.getString(RestConstant.currentdate, "");
    }

    public void setcurrentDatetime(String email) {
        editor.putString(RestConstant.currentdate, email).apply();
    }



    public String getSpecialist() {
        return sharedPreferences.getString(RestConstant.DOCTOR_SPECIALIST, "");
    }

    public void setSpecialist(String email) {
        editor.putString(RestConstant.DOCTOR_SPECIALIST, email).apply();
    }





    public String getMobile_No() {
        return sharedPreferences.getString(RestConstant.MOBILE_NO, "");
    }

    public void setMobile_No(String number) {
        editor.putString(RestConstant.MOBILE_NO, number).apply();
    }

    public String getExpertise() {
        return sharedPreferences.getString(RestConstant.EXPERTISE, "");
    }

    public void setExpertise(String expertise) {
        editor.putString(RestConstant.EXPERTISE, expertise).apply();
    }

    public String getPassword() {
        return sharedPreferences.getString(RestConstant.PASSWORD, "");
    }

    public void setPassword(String password) {
        editor.putString(RestConstant.PASSWORD, password).apply();
    }

    public String getAccessToken() {
        return sharedPreferences.getString(RestConstant.ACCESS_TOKEN, "");
    }

    public void setAccessToken(String deviceToken) {
        editor.putString(RestConstant.ACCESS_TOKEN, deviceToken).apply();
    }
    public String getFcmToken() {
        return sharedPreferences.getString(RestConstant.FCM_TOKEN, "");
    }

    public void setFcmToken(String fcmToken) {
        editor.putString(RestConstant.FCM_TOKEN, fcmToken).apply();
    }

    public String getCountry() {
        return sharedPreferences.getString(RestConstant.COUNTRY, "");
    }

    public void setCountry(String country) {
        editor.putString(RestConstant.COUNTRY, country).apply();
    }

    public String getState() {
        return sharedPreferences.getString(RestConstant.STATE, "");
    }

    public void setState(String state) {
        editor.putString(RestConstant.STATE, state).apply();
    }

    public String getCity() {
        return sharedPreferences.getString(RestConstant.CITY, "");
    }

    public void setCity(String city) {
        editor.putString(RestConstant.CITY, city).apply();
    }

    public String getClinicName() {
        return sharedPreferences.getString(RestConstant.CLINICNAME, "");
    }

    public void setClinicName(String clinicName) {
        editor.putString(RestConstant.CLINICNAME, clinicName).apply();
    }
    public String getAccositedType() {
        return sharedPreferences.getString(RestConstant.ACCOSITED_TYPE, "");
    }

    public void setAccositedType(String loginType) {
        editor.putString(RestConstant.ACCOSITED_TYPE, loginType).apply();
    }

    public String getAddress() {
        return sharedPreferences.getString(RestConstant.ADDRESS, "");
    }

    public void setAddress(String address) {
        editor.putString(RestConstant.ADDRESS, address).apply();
    }
    public String getExpertiseType() {
        return sharedPreferences.getString(RestConstant.ExpertiseType, "");
    }

    public void setExpertiseType(String type) {
        editor.putString(RestConstant.ExpertiseType, type).apply();
    }

    public String getUserProfilePic() {
        return sharedPreferences.getString(RestConstant.USERPROFILEPIC, "");
    }

    public void setUserProfilePic(String profilePic) {
        editor.putString(RestConstant.USERPROFILEPIC, profilePic).apply();
    }

    public String getQrCodeImage() {
        return sharedPreferences.getString(RestConstant.QRCODEIMAGE, "");
    }

    public void setQrCodeImage(String qrcodeimage) {
        editor.putString(RestConstant.QRCODEIMAGE, qrcodeimage).apply();
    }

    public String getUserLoginId() {
        return sharedPreferences.getString(RestConstant.LOGIN_ID, "");
    }

    public void setUserLoginId(String loginId) {
        editor.putString(RestConstant.LOGIN_ID, loginId).apply();
    }

    public String getLanguage() {
        return sharedPreferences.getString(RestConstant.LANGUAGE_STORE, "");
    }

    public void setLanguage(String language) {
        editor.putString(RestConstant.LANGUAGE_STORE, language).apply();
    }


    public <T> void putObject(String key, T value) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(key, gson.toJson(value));
        editor.apply();
    }

    public <T> T getObject(String key, Class<T> clazz) {
        return gson.fromJson(getString(key, null), clazz);
    }


    public <T> void putList(String key, List<T> list) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(key, gson.toJson(list));
        editor.apply();
    }

    public <T> List<T> getList(String key, Class<T> clazz) {
        Type typeOfT = TypeToken.getParameterized(List.class, clazz).getType();
        return gson.fromJson(getString(key, null), typeOfT);
    }


    public <T> void putArray(String key, T[] arrays) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(key, gson.toJson(arrays));
        editor.apply();
    }

    public <T> T[] getArray(String key, Class<T[]> clazz) {
        return gson.fromJson(getString(key, null), clazz);
    }


    public void removeKey(String key) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        if (editor != null) {
            editor.remove(key);
            editor.apply();
        }
    }

    public String getString(String key, String defaultValue) {
        return sharedPreferences.getString(key, defaultValue);
    }

    public void setCityId(String strCityID) {
        editor.putString(RestConstant.CITY_ID, strCityID).apply();
    }
    public String getCityId() {
        return sharedPreferences.getString(RestConstant.CITY_ID, "");
    }

    public void setStateId(String strStateID) {
        editor.putString(RestConstant.STATE_ID, strStateID).apply();
    }
    public String getStateId() {
        return sharedPreferences.getString(RestConstant.STATE_ID, "");
    }
}
