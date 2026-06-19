package com.mycaredoctor_india.activity

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.text.TextUtils
import android.util.Log
import android.widget.Toast
import androidx.constraintlayout.widget.ConstraintLayout
import com.google.firebase.BuildConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.mycaredoctor_india.R
import com.mycaredoctor_india.activity.SplashActivity
import com.mycaredoctor_india.dialog.AppUpdateDialog
import com.mycaredoctor_india.model.WeeklyModel
import com.mycaredoctor_india.retrofit.RetrofitRestClient
import com.mycaredoctor_india.retrofit.RetrofitRestClient_Encryption
import com.mycaredoctor_india.util.AppUtils
import com.mycaredoctor_india.util.MySharedPreferences
import kotlinx.android.synthetic.main.activity_forgot.*
import org.json.JSONException
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.net.SocketTimeoutException
import java.util.*

class SplashActivity : BaseActivity() {
    var handler: Handler? = null
    var appUpdateDialog: AppUpdateDialog? = null
    var isCancelable = true
    var firebaseRemoteConfig: FirebaseRemoteConfig? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)
        checkUpdate()
    }

    private fun checkUpdate() {
        firebaseRemoteConfig = FirebaseRemoteConfig.getInstance()
        val versionCode = BuildConfig.VERSION_NAME
        val remoteConfigDefaults: MutableMap<String?, Any?> = HashMap<String?, Any?>()
        remoteConfigDefaults[KEY_UPDATE_REQUIRED] = false
        remoteConfigDefaults[KEY_CURRENT_VERSION] = versionCode
        remoteConfigDefaults[KEY_TITLE] = getString(R.string.app_update_default_title)
        remoteConfigDefaults[KEY_DESCRIPTION] = getString(R.string.app_update_default_description)
        firebaseRemoteConfig!!.setDefaults(remoteConfigDefaults)
        firebaseRemoteConfig!!.fetch(60) // fetch every minutes
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        firebaseRemoteConfig!!.activateFetched()
                        if (firebaseRemoteConfig!!.getBoolean(KEY_UPDATE_REQUIRED)) {
                            val currentVersion = firebaseRemoteConfig!!.getString(KEY_CURRENT_VERSION)
                            val title = firebaseRemoteConfig!!.getString(KEY_TITLE)
                            val description = firebaseRemoteConfig!!.getString(KEY_DESCRIPTION)
                            val appVersion = getAppVersion(activity)
                            if (!TextUtils.equals(currentVersion, appVersion)) {
                                isCancelable = false
                                appUpdateDialog = AppUpdateDialog(activity, title, description, isCancelable)
                                appUpdateDialog!!.setCancelable(false)
                                appUpdateDialog!!.show()
                                val window = appUpdateDialog!!.window!!
                                window.setLayout(ConstraintLayout.LayoutParams.MATCH_PARENT, ConstraintLayout.LayoutParams.WRAP_CONTENT)
                            } else {
                                nextScreen()
                            }
                        } else {
                            nextScreen()
                        }
                    } else {
                        nextScreen()
                    }
                }
    }

   private fun nextScreen() {
        val mySharedPreferences = MySharedPreferences.getMySharedPreferences()
        mySharedPreferences.deviceId = AppUtils.getDeviceId(this@SplashActivity)
        handler = Handler()
        handler!!.postDelayed({
            if (MySharedPreferences.getMySharedPreferences().isLogin) {
                if (MySharedPreferences.getMySharedPreferences().accositedType.equals("Hospital", ignoreCase = true)) {
                    if (MySharedPreferences.getMySharedPreferences().hospitalId != null) {
                        startActivity(Intent(this@SplashActivity, DashBoardActivity::class.java))
                    } else {
                        startActivity(Intent(this@SplashActivity, SelectHospitalActivity::class.java))
                    }
                    finish()
                    AppUtils.startFromRightToLeft(this@SplashActivity)
                } else {
                    timerCheckApi()
                }
            } else {
                startActivity(Intent(this@SplashActivity, LoginActivity::class.java))
                finish()
                AppUtils.startFromRightToLeft(this@SplashActivity)
            }
        }, 3000)
    }

    private fun timerCheckApi() {
        if (AppUtils.isConnectedToInternet(activity)) {
            showProgressDialog(activity)
            val params = JSONObject()
            try {
                params.put("user_id", MySharedPreferences.getMySharedPreferences().doctorID.toString())
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().deviceId)
                params.put("access_token", MySharedPreferences.getMySharedPreferences().accessToken)

            } catch (e: JSONException) {
                e.printStackTrace()
            }
            Log.e("Timecheck----->",params.toString())
            val param = JsonParser.parseString(params.toString()) as JsonObject

            val call: Call<WeeklyModel>?
            call = RetrofitRestClient_Encryption.getInstance().timerCheck(param)
            if (call == null) return
            call.enqueue(object : Callback<WeeklyModel?> {
                override fun onResponse(call: Call<WeeklyModel?>, response: Response<WeeklyModel?>) {
                    hideProgressDialog()
                    val weeklyModel: WeeklyModel?
                    if (response.isSuccessful) {
                        weeklyModel = response.body()
                        when
                        {
                            weeklyModel!!.code == 200->{
                                if (weeklyModel.flag == "N") {
                                    val i = Intent(this@SplashActivity, WeekScheduleFirstActivity::class.java)
                                    startActivity(i)
                                    finish()
                                    AppUtils.startFromRightToLeft(this@SplashActivity)
                                } else {
                                    startActivity(Intent(this@SplashActivity, DashBoardActivity::class.java))
                                    finish()
                                    AppUtils.startFromRightToLeft(this@SplashActivity)
                                }
                            } weeklyModel.code == 999-> {
                                Toast.makeText(activity, resources.getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show()
                                logout()
                            }
                        }

                    } else {
                        showSnackBar(activity, response.message())
                    }
                }

                override fun onFailure(call: Call<WeeklyModel?>, t: Throwable) {
                    hideProgressDialog()
                    if (t is SocketTimeoutException) {
                        showSnackBar(activity, getString(R.string.connection_timeout))
                    } else {
                        t.printStackTrace()
                        showSnackBar(activity, getString(R.string.something_went_wrong))
                    }
                }
            })
        } else {
            showSnackBar(activity, getString(R.string.no_internet))
        }
    }

    private fun getAppVersion(context: Context): String {
        var result = ""
        try {
            result = context.packageManager
                    .getPackageInfo(context.packageName, 0).versionName
            result = result.replace("[a-zA-Z]|-".toRegex(), "")
        } catch (e: PackageManager.NameNotFoundException) {
        }
        return result
    }

    companion object {
        const val KEY_UPDATE_REQUIRED = "force_update_required"
        const val KEY_CURRENT_VERSION = "force_update_current_version_android_doctor"
        const val KEY_TITLE = "update_title"
        const val KEY_DESCRIPTION = "update_description"
    }
}