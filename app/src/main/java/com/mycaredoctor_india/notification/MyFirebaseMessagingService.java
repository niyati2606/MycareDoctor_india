package com.mycaredoctor_india.notification;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.util.Log;

import androidx.annotation.RequiresApi;
import androidx.core.app.NotificationCompat;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.activity.SplashActivity;
import com.mycaredoctor_india.helper.NotificationHelper;
import com.mycaredoctor_india.util.MySharedPreferences;

import org.json.JSONObject;

import java.util.Map;
import java.util.Objects;
import java.util.Random;

public class MyFirebaseMessagingService extends FirebaseMessagingService {
    JSONObject jsonObject;
    public final static String TAG = "MyFirebaseMessagingService";
    Intent intent;
    String message, click_action, user, icon, title, body, messagetype;

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);
        if (remoteMessage.getData() != null) {
            int notificationId = new Random().nextInt(60000);

            if (remoteMessage.getData().size() > 0) {
                Map<String, String> data = remoteMessage.getData();
                JSONObject maindata_object = new JSONObject(data);
                if (maindata_object.has("type")) {
                    try {
                        if (maindata_object.getString("type").equalsIgnoreCase("chat_notification")) {
                            String sented = remoteMessage.getData().get("sented");
                            click_action = remoteMessage.getData().get("click_action");

                            user = remoteMessage.getData().get("user");
                            if (remoteMessage.getData().get("icon") != null) {
                                icon = remoteMessage.getData().get("icon");
                            } else {
                                icon = "";
                            }
                            title = remoteMessage.getData().get("title");
                            body = remoteMessage.getData().get("body");
                            messagetype = remoteMessage.getData().get("messagetype");
                            intent = new Intent(click_action);
                            intent.putExtra("PATIENT_ID", user);
                            intent.putExtra("BACKSTACK", "ChatListActivity");
                            intent.putExtra("f_type", "chat_notification");
                            intent.putExtra("notification_id", notificationId);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

                            SharedPreferences preferences = getSharedPreferences("PREFS", MODE_PRIVATE);
                            String currentUser = preferences.getString("currentuser", "none");


                            if (Objects.requireNonNull(sented).equals(String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID()))) {
                                if (!Objects.requireNonNull(currentUser).equals(user)) {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                        sendOreoNotification();
                                    } else {
                                        sendNotification();
                                    }
                                }
                            }

                        } else {
                            if (maindata_object.getString("type").equalsIgnoreCase("videocall")) {
                                message = remoteMessage.getNotification().getBody();
                                click_action = remoteMessage.getNotification().getClickAction();
                                intent = new Intent(click_action);
                                intent.putExtra("jasondata", maindata_object.toString());
                                intent.putExtra("type", "videocall");
                                intent.putExtra("notification_id", notificationId);
                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                    sendOreoNotificationSound_videocall(message, notificationId);
                                } else {
                                    sendNotificationSong_videocall(message, notificationId);
                                }
                            } else if (maindata_object.getString("type").equalsIgnoreCase("Connected")) {
                                message = remoteMessage.getNotification().getBody();
                                click_action = remoteMessage.getNotification().getClickAction();
                                intent = new Intent(click_action);
                                intent.putExtra("jasondata", maindata_object.toString());
                                intent.putExtra("type", "Connected");
                                intent.putExtra("notification_id", notificationId);
                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                    sendOreoNotificationSound(message, notificationId);
                                } else {
                                    sendNotificationSong(message, notificationId);
                                }
                            } else if (maindata_object.getString("type").equalsIgnoreCase("Cancelled")) {
                                message = remoteMessage.getNotification().getBody();
                                click_action = remoteMessage.getNotification().getClickAction();
                                intent = new Intent(click_action);
                                intent.putExtra("jasondata", maindata_object.toString());
                                intent.putExtra("type", "Cancelled");
                                intent.putExtra("notification_id", notificationId);
                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                                    showArrivedNotificationAPI26(message, notificationId);
                                else
                                    showArrivedNotification(message, notificationId);
                            } else if (maindata_object.getString("type").equalsIgnoreCase("disconnect")) {
                                message = remoteMessage.getNotification().getBody();
                                click_action = remoteMessage.getNotification().getClickAction();
                                intent = new Intent(click_action);
                                intent.putExtra("jasondata", maindata_object.toString());
                                intent.putExtra("type", "disconnect");
                                intent.putExtra("notification_id", notificationId);
                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                                    showArrivedNotificationAPI26(message, notificationId);
                                else
                                    showArrivedNotification(message, notificationId);
                            } else if (maindata_object.getString("type").equalsIgnoreCase("rejectcall")) {
                                message = remoteMessage.getNotification().getBody();
                                click_action = remoteMessage.getNotification().getClickAction();
                                intent = new Intent(click_action);
                                intent.putExtra("jasondata", maindata_object.toString());
                                intent.putExtra("type", "rejectcall");
                                intent.putExtra("notification_id", notificationId);
                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                                    showArrivedNotificationAPI26(message, notificationId);
                                else
                                    showArrivedNotification(message, notificationId);
                            } else if (maindata_object.getString("type").equalsIgnoreCase("Appointment")) {
                                message = remoteMessage.getNotification().getBody();
                                click_action = remoteMessage.getNotification().getClickAction();
                                intent = new Intent(click_action);
                                intent.putExtra("jasondata", maindata_object.toString());
                                intent.putExtra("type", "Appointment");
                                intent.putExtra("notification_id", notificationId);
                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                    sendOreoNotificationSound(message, notificationId);
                                } else {
                                    sendNotificationSong(message, notificationId);
                                }
                            } else {
                                message = Objects.requireNonNull(remoteMessage.getNotification()).getBody();
                                click_action = remoteMessage.getNotification().getClickAction();
                                intent = new Intent(getApplicationContext(), SplashActivity.class);
                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                                    showArrivedNotificationAPI26(message, notificationId);
                                else
                                    showArrivedNotification(message, notificationId);
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

            }
        }
    }

    // custom sound
    private void sendNotificationSong_videocall(String body, int notificationId) {
        PendingIntent contentIntent = PendingIntent.getActivity(getBaseContext(), 0, intent, PendingIntent.FLAG_ONE_SHOT);
        NotificationCompat.Builder builder = new NotificationCompat.Builder(getBaseContext());

        Uri defaultSound = Uri.parse("android.resource://" + getApplicationContext().getPackageName() + "/" + R.raw.ringtone2);

        builder.setAutoCancel(true)
                .setDefaults(Notification.DEFAULT_LIGHTS | Notification.DEFAULT_SOUND)
                .setWhen(System.currentTimeMillis())
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(getString(R.string.app_name))
                .setContentText(body)
                .setSound(defaultSound)
                .setContentIntent(contentIntent);

        NotificationManager manager = (NotificationManager) getBaseContext().getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify(notificationId, builder.build());
        }
    }

    // custom sound
    private void sendOreoNotificationSound_videocall(String message, int notificationId) {
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_ONE_SHOT);
        Uri soundUri = Uri.parse("android.resource://" + getApplicationContext().getPackageName() + "/" + R.raw.ringtone2);
        NotificationCompat.Builder notificationBuilder = new NotificationCompat.Builder(this, "com.mycaredoctor_india_custom_sound_videocall")
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(getString(R.string.app_name))
                .setContentText(message)
                .setAutoCancel(true)
                .setSound(soundUri)
                .setContentIntent(pendingIntent);

        NotificationManager mNotificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (soundUri != null) {
                // Changing Default mode of notification
                notificationBuilder.setDefaults(Notification.DEFAULT_VIBRATE);
                // Creating an Audio Attribute
                AudioAttributes audioAttributes = new AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .build();

                // Creating Channel
                NotificationChannel notificationChannel = new NotificationChannel("com.mycaredoctor_india_custom_sound_videocall", "Testing_Audio_videocall", NotificationManager.IMPORTANCE_HIGH);
                notificationChannel.enableLights(true);
                notificationChannel.enableVibration(true);
                notificationChannel.setSound(soundUri, audioAttributes);
                mNotificationManager.createNotificationChannel(notificationChannel);
            }
        }

        mNotificationManager.notify(notificationId, notificationBuilder.build());
    }

    // custom sound
    private void sendOreoNotificationSound(String message, int notificationId) {
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_ONE_SHOT);
        Uri soundUri = Uri.parse("android.resource://" + getApplicationContext().getPackageName() + "/" + R.raw.ringtone);
        NotificationCompat.Builder notificationBuilder = new NotificationCompat.Builder(this, "com.mycaredoctor_india_custom_sound")
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(getString(R.string.app_name))
                .setContentText(message)
                .setAutoCancel(true)
                .setSound(soundUri)
                .setContentIntent(pendingIntent);

        NotificationManager mNotificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (soundUri != null) {
                // Changing Default mode of notification
                notificationBuilder.setDefaults(Notification.DEFAULT_VIBRATE);
                // Creating an Audio Attribute
                AudioAttributes audioAttributes = new AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .build();

                // Creating Channel
                NotificationChannel notificationChannel = new NotificationChannel("com.mycaredoctor_india_custom_sound", "Testing_Audio", NotificationManager.IMPORTANCE_HIGH);
                notificationChannel.enableLights(true);
                notificationChannel.enableVibration(true);
                notificationChannel.setSound(soundUri, audioAttributes);
                mNotificationManager.createNotificationChannel(notificationChannel);
            }
        }

        mNotificationManager.notify(notificationId, notificationBuilder.build());
    }

    private void sendOreoNotification() {
        int j = Integer.parseInt(user.replaceAll("[\\D]", ""));
        PendingIntent pendingIntent = PendingIntent.getActivity(this, j, intent, PendingIntent.FLAG_ONE_SHOT);
        Uri soundUri = Uri.parse("android.resource://" + getApplicationContext().getPackageName() + "/" + R.raw.ringtone);
        NotificationCompat.Builder notificationBuilder = new NotificationCompat.Builder(this, "com.mycaredoctor_india_custom_sound_chat")
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setAutoCancel(true)
                .setSound(soundUri)
                .setContentIntent(pendingIntent);

        NotificationManager mNotificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (soundUri != null) {
                // Changing Default mode of notification
                notificationBuilder.setDefaults(Notification.DEFAULT_VIBRATE);
                // Creating an Audio Attribute
                AudioAttributes audioAttributes = new AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .build();

                // Creating Channel
                NotificationChannel notificationChannel = new NotificationChannel("com.mycaredoctor_india_custom_sound_chat", "Testing_Audio_Chat", NotificationManager.IMPORTANCE_HIGH);
                notificationChannel.enableLights(true);
                notificationChannel.enableVibration(true);
                notificationChannel.setSound(soundUri, audioAttributes);
                mNotificationManager.createNotificationChannel(notificationChannel);
            }
        }
        int i = 0;
        if (j > 0) {
            i = j;
        }
        mNotificationManager.notify(i, notificationBuilder.build());
    }

    // custom sound
    private void sendNotificationSong(String body, int notificationId) {
        PendingIntent contentIntent = PendingIntent.getActivity(getBaseContext(), 0, intent, PendingIntent.FLAG_ONE_SHOT);
        NotificationCompat.Builder builder = new NotificationCompat.Builder(getBaseContext());

        Uri defaultSound = Uri.parse("android.resource://" + getApplicationContext().getPackageName() + "/" + R.raw.ringtone);

        builder.setAutoCancel(true)
                .setDefaults(Notification.DEFAULT_LIGHTS | Notification.DEFAULT_SOUND)
                .setWhen(System.currentTimeMillis())
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(getString(R.string.app_name))
                .setContentText(body)
                .setSound(defaultSound)
                .setContentIntent(contentIntent);

        NotificationManager manager = (NotificationManager) getBaseContext().getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify(notificationId, builder.build());
        }
    }

    private void sendNotification() {
        int j = Integer.parseInt(user.replaceAll("[\\D]", ""));
        PendingIntent pendingIntent = PendingIntent.getActivity(this, j, intent, PendingIntent.FLAG_ONE_SHOT);
        Uri defaultSound = Uri.parse("android.resource://" + getApplicationContext().getPackageName() + "/" + R.raw.ringtone);
        if (icon.equals("")) {
            NotificationCompat.Builder builder = new NotificationCompat.Builder(this)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle(title)
                    .setContentText(body)
                    .setAutoCancel(true)
                    .setSound(defaultSound)
                    .setContentIntent(pendingIntent);
            NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            int i = 0;
            if (j > 0) {
                i = j;
            }

            Objects.requireNonNull(notificationManager).notify(i, builder.build());
        } else {
            NotificationCompat.Builder builder = new NotificationCompat.Builder(this)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle(title)
                    .setContentText(body)
                    .setAutoCancel(true)
                    .setSound(defaultSound)
                    .setContentIntent(pendingIntent);
            NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            int i = 0;
            if (j > 0) {
                i = j;
            }

            Objects.requireNonNull(notificationManager).notify(i, builder.build());
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void showArrivedNotificationAPI26(String body, int notificationId) {
        try {
            PendingIntent contentIntent = PendingIntent.getActivity(getBaseContext(), 0, intent, PendingIntent.FLAG_ONE_SHOT);
            Uri defaultSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            NotificationHelper notificationHelper = new NotificationHelper(getBaseContext());
            Notification.Builder builder = notificationHelper.getNotification(getString(R.string.app_name), body, contentIntent, defaultSound);
            notificationHelper.getManger().notify(notificationId, builder.build());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showArrivedNotification(String body, int notificationId) {
        PendingIntent contentIntent = PendingIntent.getActivity(getBaseContext(), 0, intent, PendingIntent.FLAG_ONE_SHOT);
        NotificationCompat.Builder builder = new NotificationCompat.Builder(getBaseContext());

        Uri defaultSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        builder.setAutoCancel(true)
                .setDefaults(Notification.DEFAULT_LIGHTS | Notification.DEFAULT_SOUND)
                .setWhen(System.currentTimeMillis())
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(getString(R.string.app_name))
                .setContentText(body)
                .setSound(defaultSound)
                .setContentIntent(contentIntent);

        NotificationManager manager = (NotificationManager) getBaseContext().getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify(notificationId, builder.build());
        }
    }

    @Override
    public void onNewToken(String firebaseId) {
        MySharedPreferences mySharedPreferences = MySharedPreferences.getMySharedPreferences();
        mySharedPreferences.setFcmToken(firebaseId);

    }
}
