package com.mycaredoctor_india.activity

import android.os.Build
import android.os.Bundle
import android.text.Html
import android.text.Spanned
import android.text.method.LinkMovementMethod
import android.util.Log
import android.view.View
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.mycaredoctor_india.R
import com.mycaredoctor_india.dialog.TockenDialog
import com.mycaredoctor_india.model.TermsResponse
import com.mycaredoctor_india.retrofit.RetrofitRestClient
import com.mycaredoctor_india.retrofit.RetrofitRestClient_Encryption
import com.mycaredoctor_india.util.AppUtils
import com.mycaredoctor_india.util.MySharedPreferences
import kotlinx.android.synthetic.main.activity_how_it_works.*
import kotlinx.android.synthetic.main.common_layout.*
import org.json.JSONException
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.net.SocketTimeoutException
import java.util.*

class How_it_works : BaseActivity(), View.OnClickListener {

    var dialog: TockenDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_how_it_works)
        txt_header_title.setText(getString(R.string.how_it_works))
        ivBackArrow.setOnClickListener(this)
        ivRight.setOnClickListener(this)
        dialog = TockenDialog(this)
        how_to_connect()
    }

    private fun how_to_connect() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(getActivity())
            val params = JSONObject()
            try {
                params.put("slug", "how_to_work_doctor")
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences()!!.deviceId)
            } catch (e: JSONException) {
                e.printStackTrace()
            }
            Log.e("-->how_to_work_doctor", params.toString())

            val param = JsonParser.parseString(params.toString()) as JsonObject

            val call: Call<TermsResponse>
            call = RetrofitRestClient_Encryption.getInstance().getTermsApi(param)
            if (call == null) return
            call.enqueue(object : Callback<TermsResponse?> {
                override fun onResponse(call: Call<TermsResponse?>, response: Response<TermsResponse?>) {
                    hideProgressDialog()
                    val termsResponse: TermsResponse?
                    if (response.isSuccessful()) {
                        termsResponse = response.body()
                        if (termsResponse?.getCode() == 200) {
                            try {
                                val result: Spanned
                                result = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                                    Html.fromHtml(termsResponse.getData().getContent(), Html.FROM_HTML_MODE_LEGACY)
                                } else {
                                    Html.fromHtml(termsResponse.getData().getContent())
                                }
                                txt_content.setText(result)
                                txt_content.setMovementMethod(LinkMovementMethod.getInstance())
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        } else {
                            showSnackBar(getActivity(), termsResponse?.getMessage())
                        }
                    } else {
                        showSnackBar(getActivity(), response.message())
                    }
                }

                override fun onFailure(call: Call<TermsResponse?>, t: Throwable) {
                    hideProgressDialog()
                    if (t is SocketTimeoutException) {
                        showSnackBar(getActivity(), getString(R.string.connection_timeout))
                    } else {
                        t.printStackTrace()
                        showSnackBar(getActivity(), getString(R.string.something_went_wrong))
                    }
                }
            })
        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network))
        }
    }

    override fun onClick(v: View?) {
        when(v?.id){
            R.id.ivRight ->{
                dialog?.show()
            }
            R.id.ivBackArrow->{
                finish()
                //AppUtils.finishFromLeftToRight(this)
            }
        }
    }
}