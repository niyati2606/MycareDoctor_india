package com.mycaredoctor_india;

public class Application extends android.app.Application {
    private static Application application;

    public static Application getMycareApplication() {
        return application;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        application = this;
    }
}

