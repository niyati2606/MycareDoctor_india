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
import com.mycaredoctor_india.retrofit.RetrofitRestClient_Encryption
import com.mycaredoctor_india.util.AppUtils
import kotlinx.android.synthetic.main.activity_forgot.*
import kotlinx.android.synthetic.main.activity_new_password.*
import kotlinx.android.synthetic.main.activity_new_password.btn_submit
import kotlinx.android.synthetic.main.activity_new_password.ivBackArrow
import org.json.JSONException
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.net.SocketTimeoutException
import java.util.*

class NewPasswordActivity : BaseActivity(), View.OnClickListener {
    var phoneNum: String? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_new_password)
        val intent = intent
        phoneNum = intent.getStringExtra("PHONE_NUM")
        ivBackArrow.setOnClickListener(this)
        btn_submit.setOnClickListener(this)
    }

    /**
     * change password Api
     */
    private fun changePasswordpApi() {
        if (AppUtils.isConnectedToInternet(activity)) {
            showProgressDialog(this@NewPasswordActivity)
            val params = JSONObject()
            try {
                params.put("role", "Doctor")
                params.put("mobile_no", phoneNum)
                params.put("confirm_password", AppUtils.getText(et_confirm_pass))
                params.put("new_password", AppUtils.getText(ed_new_pass))

            } catch (e: JSONException) {
                e.printStackTrace()
            }
            Log.e("Forgot--->", params.toString())

            val param = JsonParser.parseString(params.toString()) as JsonObject

            val call: Call<GeneralResponse>?
            call = RetrofitRestClient_Encryption.getInstance().forgotNewPassword_Api(param)
            if (call == null) return
            call.enqueue(object : Callback<GeneralResponse?> {
                override fun onResponse(call: Call<GeneralResponse?>, response: Response<GeneralResponse?>) {
                    hideProgressDialog()
                    val generalResponse: GeneralResponse?
                    if (response.isSuccessful) {
                        generalResponse = response.body()
                        if (generalResponse!!.code == 200) {
                            Toast.makeText(this@NewPasswordActivity, generalResponse.message, Toast.LENGTH_SHORT).show()
                            val i = Intent(activity, LoginActivity::class.java)
                            startActivity(i)
                            AppUtils.startFromRightToLeft(activity)
                            finish()
                        } else if (generalResponse.code == 999) {
                            Toast.makeText(activity, resources.getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show()
                            logout()
                        } else {
                            showSnackBar(activity, generalResponse.message)
                        }
                    } else {
                        showSnackBar(activity, response.message())
                    }
                }

                override fun onFailure(call: Call<GeneralResponse?>, t: Throwable) {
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
            if (t is SocketTimeoutException) {
                showSnackBar(activity, getString(R.string.connection_timeout))
            } else if (t is NetworkErrorException) {
                showSnackBar(activity, getString(R.string.network_error))
            } else if (t is AuthenticatorException) {
                showSnackBar(activity, getString(R.string.authentiation_error))
            } else {
                showSnackBar(activity, resources.getString(R.string.something_went_wrong))
            }
        } catch (e: Exception) {
        }
    }

    /**
     * validate password
     */
    private fun passwordValidate(): Boolean {
        if (TextUtils.isEmpty(AppUtils.getText(ed_new_pass))) {
            showSnackBar(activity, getString(R.string.please_enter_new_pass))
            return false
        }
        if (ed_new_pass.length() < 8) {
            showSnackBar(activity, getString(R.string.password_max))
            return false
        }
        if (TextUtils.isEmpty(AppUtils.getText(et_confirm_pass))) {
            showSnackBar(activity, getString(R.string.please_enter_confirm_new_pass))
            return false
        }
        if (AppUtils.getText(ed_new_pass)!=(AppUtils.getText(et_confirm_pass))) {
            showSnackBar(this, getString(R.string.password_not_match))
            return false
        }
        return true
    }

    //click
    override fun onClick(view: View) {
        when (view.id) {
            R.id.ivBackArrow -> {
                AppUtils.finishFromLeftToRight(this)
                finish()
            }
            R.id.btn_submit -> if (passwordValidate()) {
                changePasswordpApi()
            }
        }

    }
}