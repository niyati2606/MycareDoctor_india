package com.mycaredoctor_india.activity

import android.accounts.AuthenticatorException
import android.accounts.NetworkErrorException
import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.view.View
import android.widget.Toast
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.mycaredoctor_india.R
import com.mycaredoctor_india.model.GeneralResponse
import com.mycaredoctor_india.model.LogOutResponse
import com.mycaredoctor_india.retrofit.RetrofitRestClient_Encryption
import com.mycaredoctor_india.util.AppUtils
import com.mycaredoctor_india.util.MySharedPreferences
import kotlinx.android.synthetic.main.activity_reset.*
import org.json.JSONException
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.net.SocketTimeoutException

class ResetActivity : BaseActivity(), View.OnClickListener {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reset)
        ivBackArrow.setOnClickListener(this)
        btn_submit.setOnClickListener(this)
    }

    //click
    override fun onClick(view: View) {
        when (view.id) {
            R.id.ivBackArrow -> {
                finish()
            }
            R.id.btn_submit -> if (passwordValidate()) {
                changePasswordpApi()
            }
        }
    }

    /**
     * change password Api
     */
    private fun changePasswordpApi() {

        if (AppUtils.isConnectedToInternet(activity)) {
            showProgressDialog(this)
            val params = JSONObject()
            try {
                params.put("old_password", AppUtils.getText(ed_current_pass))
                params.put("new_password", AppUtils.getText(et_con_new_pass))
                params.put("confirm_password", AppUtils.getText(et_con_new_pass))
                params.put("user_id", MySharedPreferences.mySharedPreferences.doctorID).toString()
                params.put("user_device_id", MySharedPreferences.mySharedPreferences.deviceId)
                params.put("access_token", MySharedPreferences.mySharedPreferences.accessToken)
                params.put("role", "Doctor")
            } catch (e: JSONException) {
                e.printStackTrace()
            }
            Log.e("--->ChangePassword", params.toString())

            val jsonParser = JsonParser()
            val param = jsonParser.parse(params.toString()) as JsonObject

            val call: Call<GeneralResponse>
            call = RetrofitRestClient_Encryption.getInstance().getChangePasswordApi(param)

            if (call == null) return
            call.enqueue(object : Callback<GeneralResponse> {
                override fun onResponse(call: Call<GeneralResponse>, response: Response<GeneralResponse>) {
                    hideProgressDialog()
                    val generalResponse: GeneralResponse?
                    if (response.isSuccessful) {
                        generalResponse = response.body()
                        when {
                            generalResponse!!.code == 200 -> {
                                Toast.makeText(this@ResetActivity, generalResponse.message, Toast.LENGTH_SHORT).show()
                                logOutApi()
                            }
                            generalResponse.code == 999 -> {
                                Toast.makeText(activity, resources.getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show()
                                logout()
                            }
                            else -> {
                                showSnackBar(activity, generalResponse.message)
                            }
                        }
                    } else {
                        showSnackBar(activity, response.message())
                    }
                }

                override fun onFailure(call: Call<GeneralResponse>, t: Throwable) {
                    hideProgressDialog()
                    getMethodFailure(t)
                }
            })
        } else {
            showSnackBar(activity, getString(R.string.please_check_your_network))
        }
    }

    fun getMethodFailure(t: Throwable?) {
        try {
            when {
                t is SocketTimeoutException -> {
                    showSnackBar(activity, getString(R.string.connection_timeout))
                }
                t is NetworkErrorException -> {
                    showSnackBar(activity, getString(R.string.network_error))
                }
                t is AuthenticatorException -> {
                    showSnackBar(activity, getString(R.string.authentiation_error))
                }
                else -> {
                    showSnackBar(activity, resources.getString(R.string.something_went_wrong))
                }
            }

        } catch (e: Exception) {
        }
    }

    /*
          logout Api
     */
    private fun logOutApi() {
        if (AppUtils.isConnectedToInternet(activity)) {
            showProgressDialog(this)
            val params = JSONObject()
            try {
                params.put("user_id", MySharedPreferences.mySharedPreferences.doctorID).toString()
                params.put("user_device_id", MySharedPreferences.mySharedPreferences.deviceId)
                params.put("access_token", MySharedPreferences.mySharedPreferences.accessToken)
                params.put("role", "Doctor")
            } catch (e: JSONException) {
                e.printStackTrace()
            }
            Log.e("Logout --->", params.toString())

            val jsonParser = JsonParser()
            val param = jsonParser.parse(params.toString()) as JsonObject

            val call: Call<LogOutResponse>?
            call = RetrofitRestClient_Encryption.getInstance().getLogOutApi(param)
            if (call == null) return
            /*if (AppUtils.isConnectedToInternet(activity)) {
            showProgressDialog(this@ResetActivity)
            val params = HashMap<String, String>()
            params["user_id"] = MySharedPreferences.getMySharedPreferences().doctorID.toString()
            params["user_device_id"] = MySharedPreferences.getMySharedPreferences().deviceId
            params["access_token"] = MySharedPreferences.getMySharedPreferences().accessToken
            params["role"] = "Doctor"
            val call: Call<LogOutResponse>?
            call = RetrofitRestClient.getInstance().getLogOutApi(params)
            if (call == null) return
        */
            call.enqueue(object : Callback<LogOutResponse?> {
                override fun onResponse(call: Call<LogOutResponse?>, response: Response<LogOutResponse?>) {
                    hideProgressDialog()
                    val logInResponse: LogOutResponse?
                    if (response.isSuccessful) {
                        logInResponse = response.body()
                        when {
                            logInResponse!!.code == 200 -> {
                                Toast.makeText(this@ResetActivity, logInResponse.message, Toast.LENGTH_SHORT).show()
                                val mySharedPreferences = MySharedPreferences.getMySharedPreferences()
                                if (mySharedPreferences.isRemember) {
                                    if (mySharedPreferences.password != null) {
                                        mySharedPreferences.password = AppUtils.getText(et_new_pass)
                                    }
                                }
                                mySharedPreferences.isLogin = false
                                val device_id = mySharedPreferences.deviceId
                                val login_id = mySharedPreferences.userLoginId
                                val password = mySharedPreferences.password
                                val isRemember = mySharedPreferences.isRemember
                                val intent = Intent(activity, LoginActivity::class.java)
                                mySharedPreferences.clearPreferences()
                                mySharedPreferences.deviceId = device_id
                                mySharedPreferences.password = password
                                mySharedPreferences.isRemember = isRemember
                                mySharedPreferences.userLoginId = login_id
                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
                                startActivity(intent)
                            }
                            logInResponse.code == 999 -> {
                                Toast.makeText(activity, resources.getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show()
                                logout()
                            }
                            else -> {
                                showSnackBar(activity, logInResponse.message)
                            }
                        }

                    } else {
                        showSnackBar(activity, response.message())
                    }
                }

                override fun onFailure(call: Call<LogOutResponse?>, t: Throwable) {
                    hideProgressDialog()
                    getMethodFailure(t)
                }
            })
        } else {
            showSnackBar(activity, getString(R.string.please_check_your_network))
        }
    }

    /**
     * validate change password detail
     */
    private fun passwordValidate(): Boolean {
        return when {
            TextUtils.isEmpty(AppUtils.getText(ed_current_pass)) -> {
                showSnackBar(activity, getString(R.string.please_enter_current_password))
                return false
            }
            AppUtils.getText(ed_current_pass).length < 8->{
                showSnackBar(activity, getString(R.string.please_enter_correct))
                return false
            }
            TextUtils.isEmpty(AppUtils.getText(et_new_pass)) -> {
                showSnackBar(activity, getString(R.string.please_enter_new_password))
                return false
            }
            AppUtils.getText(et_new_pass).length < 8->{
                showSnackBar(activity, getString(R.string.pleasee_enter_minimum_charracter))
                return false
            }  TextUtils.isEmpty(AppUtils.getText(et_con_new_pass)) -> {

                showSnackBar(activity, getString(R.string.please_enter_confirm_password))
                return false
            }
            AppUtils.getText(et_new_pass) != (AppUtils.getText(et_con_new_pass)) -> {
                showSnackBar(this, getString(R.string.new_password_confirm_password))
                return false
            }
            else -> {
                true
            }
        }
    }
}