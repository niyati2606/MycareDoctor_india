 package com.mycaredoctor_india.activity

import android.accounts.AuthenticatorException
import android.accounts.NetworkErrorException
import android.content.Intent
import android.os.Bundle
import android.text.InputFilter
import android.text.InputFilter.LengthFilter
import android.text.InputType
import android.text.TextUtils
import android.text.method.DigitsKeyListener
import android.util.Log
import android.view.View
import android.widget.Toast
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.mycaredoctor_india.R
import com.mycaredoctor_india.model.GeneralResponse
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

 class ForgotActivity : BaseActivity(), View.OnClickListener {
    var selectedCountryCode = "+91"
    var selectedCountryName: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot)

        rb_number!!.isChecked = true
 //       img_email!!.visibility = View.GONE
        img_email.setImageResource(R.drawable.ic_phone)
        countrypicker!!.visibility = View.VISIBLE
        et_email!!.hint = getString(R.string.mobilenumber)
        et_email!!.inputType = InputType.TYPE_CLASS_NUMBER
        et_email!!.requestFocus()
        et_email.setFilters(arrayOf<InputFilter>(LengthFilter(10)))
        et_email.setKeyListener(DigitsKeyListener.getInstance("0123456789"))
        //country picket
        countrypicker!!.setOnCountryChangeListener {
            selectedCountryCode = countrypicker!!.selectedCountryCodeWithPlus
            selectedCountryName = countrypicker!!.selectedCountryName
        }

        //click
        btn_submit.setOnClickListener(this)
        txt_login.setOnClickListener(this)
        rb_email.setOnClickListener(this)
        rb_number.setOnClickListener(this)
        ivBackArrow.setOnClickListener(this)
    }

    //click
    override fun onClick(view: View) {
        when (view.id) {
            R.id.btn_submit -> {
                if (forgotPassValidation()) {
                    if (rb_email!!.isChecked) {
                        forgotPassAPI()
                    }
                    else
                    {
                        sendOTP()
                    }
                      /*  when {
                        AppUtils.isNumeric(AppUtils.getText(et_email)) -> {
                            if (et_email!!.length() < 10 || et_email!!.length() != 10) {
                                showSnackBar(activity,"Please enter 10 digit number")
                            } else {
                                sendOTP()
                            }
                        }
                        AppUtils.isEmailValid(AppUtils.getText(et_email)) -> {
                            forgotPassAPI()
                        }
                        else -> {
                            showSnackBar(activity,"Please enter valid Email")
                        }*/
                   // }
                }
            }
            R.id.txt_login -> {
                startActivity(Intent(this@ForgotActivity, LoginActivity::class.java))
                AppUtils.startFromRightToLeft(this@ForgotActivity)
            }
            R.id.ivBackArrow -> {
                startActivity(Intent(this@ForgotActivity, LoginActivity::class.java))
                AppUtils.finishFromLeftToRight(this@ForgotActivity)
                finish()
            }
            R.id.rb_email -> {
                rb_email.isChecked = true
                rb_number.isChecked = false
                img_email.setImageResource(R.drawable.email)
                img_email.setVisibility(View.VISIBLE)
                countrypicker.visibility = View.GONE
                et_email.hint = getString(R.string.emailId)
                et_email.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
                et_email.setText("")
                et_email.setFilters(arrayOf<InputFilter>(LengthFilter(80)))
                //MySharedPreferences.getMySharedPreferences().settype("email")
                img_email.setImageResource(R.drawable.email)
                rb_email.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
                img_email.setImageResource(R.drawable.email)
                MySharedPreferences.getMySharedPreferences().settype("email")
                rb_email.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
            }
            R.id.rb_number -> {
                rb_email!!.isChecked = false
                rb_number!!.isChecked = true
//                img_email!!.visibility = View.GONE
                countrypicker!!.visibility = View.VISIBLE
                et_email!!.hint = getString(R.string.mobilenumber)
                et_email!!.inputType = InputType.TYPE_CLASS_NUMBER
                et_email!!.requestFocus()
                et_email.setText("")
                et_email.setFilters(arrayOf<InputFilter>(LengthFilter(10)))
                img_email.setImageResource(R.drawable.ic_phone)
                MySharedPreferences.getMySharedPreferences().settype("mobile")
                et_email.setKeyListener(DigitsKeyListener.getInstance("0123456789"))
            }
        }
    }

    /*
     * forgot Api
     * */
    private fun forgotPassAPI() {
        if (AppUtils.isConnectedToInternet(activity)) {
            showProgressDialog(this@ForgotActivity)
            val params = JSONObject()
            try {
                params.put("email", AppUtils.getText(et_email))
                params.put("role", "Doctor")

            } catch (e: JSONException) {
                e.printStackTrace()
            }
            val param = JsonParser.parseString(params.toString()) as JsonObject

            val call: Call<GeneralResponse>?
            call = RetrofitRestClient_Encryption.getInstance().getForgotPasswordApi(param)

            if (call == null) return
            call.enqueue(object : Callback<GeneralResponse?> {
                override fun onResponse(call: Call<GeneralResponse?>, response: Response<GeneralResponse?>) {
                    hideProgressDialog()
                    val generalResponse: GeneralResponse?
                    if (response.isSuccessful) {
                        generalResponse = response.body()
                        when {
                            generalResponse!!.code == 200 -> {
                                Toast.makeText(this@ForgotActivity, generalResponse.message, Toast.LENGTH_SHORT).show()
                                val intent = Intent(this@ForgotActivity, LoginActivity::class.java)
                                startActivity(intent)
                                AppUtils.startFromRightToLeft(this@ForgotActivity)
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

                override fun onFailure(call: Call<GeneralResponse?>, t: Throwable) {
                    hideProgressDialog()
                    getMethodFailure(t)
                }
            })
        } else {
            showSnackBar(activity, getString(R.string.please_check_your_network))
        }
    }

    //send otp
    private fun sendOTP() {
        if (AppUtils.isConnectedToInternet(activity)) {
            showProgressDialog(this@ForgotActivity)
            val params = JSONObject()
            try {
                params.put("role", "Doctor")
                params.put("mobile_no", selectedCountryCode + AppUtils.getText(et_email))
            } catch (e: JSONException) {
                e.printStackTrace()
            }
            Log.e("Forgot--->", params.toString())

            val param = JsonParser.parseString(params.toString()) as JsonObject

            val call: Call<GeneralResponse>?
            call = RetrofitRestClient_Encryption.getInstance().getForgotOtpSendApi(param)

            if (call == null) return
            call.enqueue(object : Callback<GeneralResponse?> {
                override fun onResponse(call: Call<GeneralResponse?>, response: Response<GeneralResponse?>) {
                    hideProgressDialog()
                    val generalResponse: GeneralResponse?
                    if (response.isSuccessful) {
                        generalResponse = response.body()
                        when {
                            generalResponse!!.code == 200 -> {
                                Toast.makeText(this@ForgotActivity, generalResponse.message, Toast.LENGTH_SHORT).show()
                                val intent = Intent(this@ForgotActivity, VerifyActivity::class.java)
                                intent.putExtra("INTENT", "FORGOTPASS")
                                intent.putExtra("PHONENUM", AppUtils.getText(et_email))
                                intent.putExtra("COUNTRY_CODE", selectedCountryCode)
                                intent.putExtra("COUNTRY_NAME", selectedCountryName)
                                startActivity(intent)
                                AppUtils.startFromRightToLeft(this@ForgotActivity)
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

                override fun onFailure(call: Call<GeneralResponse?>, t: Throwable) {
                    hideProgressDialog()
                    getMethodFailure(t)
                }
            })
        } else {
            showSnackBar(activity, getString(R.string.please_check_your_network))
        }
    }

    //set validation
    fun getMethodFailure(t: Throwable?) {
        try {
            when (t) {
                is SocketTimeoutException -> {
                    showSnackBar(activity, getString(R.string.connection_timeout))
                }
                is NetworkErrorException -> {
                    showSnackBar(activity, getString(R.string.network_error))
                }
                is AuthenticatorException -> {
                    showSnackBar(activity, getString(R.string.authentiation_error))
                }
                else -> {
                    showSnackBar(activity, resources.getString(R.string.something_went_wrong))
                }
            }
        } catch (e: Exception) {
        }
    }

    /***check validation */
    private fun forgotPassValidation(): Boolean {
        if (rb_email!!.isChecked) {
            if (TextUtils.isEmpty(AppUtils.getText(et_email))) {
                showSnackBar(activity, getString(R.string.please_enter_email_id))
                return false
            }
           else if (!AppUtils.isEmailValid(AppUtils.getText(et_email))) {
                showSnackBar(activity, getString(R.string.please_enter_valid_email))
                return false
            }
            }
        if (rb_number!!.isChecked) {
            if (TextUtils.isEmpty(AppUtils.getText(et_email))) {
                showSnackBar(activity, getString(R.string.please_enter_mobile))
                return false
            }
           else if (et_email.length() < 10 || et_email.length() > 10) {
                showSnackBar(activity, getString(R.string.please_enter_valid_mobile))
                return false
            }
              }
        return true
    }

}