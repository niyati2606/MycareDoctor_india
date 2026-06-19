package com.mycaredoctor_india.activity

import android.accounts.AuthenticatorException
import android.accounts.NetworkErrorException
import android.os.Build
import android.os.Bundle
import android.text.Html
import android.text.Spanned
import android.text.method.LinkMovementMethod
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.widget.AppCompatTextView
import butterknife.BindView
import butterknife.ButterKnife
import butterknife.OnClick
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.mycaredoctor_india.R
import com.mycaredoctor_india.dialog.TockenDialog
import com.mycaredoctor_india.model.TermsResponse
import com.mycaredoctor_india.retrofit.RetrofitRestClient
import com.mycaredoctor_india.retrofit.RetrofitRestClient_Encryption
import com.mycaredoctor_india.util.AppUtils
import com.mycaredoctor_india.util.MySharedPreferences
import kotlinx.android.synthetic.main.activity_about_us.*
import kotlinx.android.synthetic.main.activity_reset.*
import kotlinx.android.synthetic.main.common_layout.*
import kotlinx.android.synthetic.main.common_layout.ivBackArrow
import org.json.JSONException
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.net.SocketTimeoutException
import java.util.*

class AboutUsActivity : BaseActivity(), View.OnClickListener {
    var dialog: TockenDialog? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about_us)
        ButterKnife.bind(this)
        initView()
    }

    //initview
    private fun initView() {
        dialog = TockenDialog(this)
        txt_header_title.text=getString(R.string.about_Us)
        ivBackArrow.setOnClickListener(this)
        ivRight.setOnClickListener(this)
        aboutApi()
    }

    //api calling
    private fun aboutApi() {
        if (AppUtils.isConnectedToInternet(activity)) {
            showProgressDialog(this@AboutUsActivity)
          /*  val params = HashMap<String, String>()
            params["slug"] = "about-us_doctor"
            params["user_device_id"] = MySharedPreferences.getMySharedPreferences().deviceId
          */  val params = JSONObject()
            try {
                params.put("slug", "about-us_doctor")
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences()!!.deviceId)
            } catch (e: JSONException) {
                e.printStackTrace()
            }
            Log.e("-->aboutus", params.toString())

            val param = JsonParser.parseString(params.toString()) as JsonObject

            val call: Call<TermsResponse>?
            call = RetrofitRestClient_Encryption.getInstance().getTermsApi(param)
            if (call == null) return
            call.enqueue(object : Callback<TermsResponse?> {
                override fun onResponse(call: Call<TermsResponse?>, response: Response<TermsResponse?>) {
                    hideProgressDialog()
                    val termsResponse: TermsResponse?
                    if (response.isSuccessful) {
                        termsResponse = response.body()
                       when
                       {
                           termsResponse!!.code == 200-> {
                               try {
                                   txt_header_title!!.text = termsResponse!!.data.title
                                   val result: Spanned
                                   result = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                                       Html.fromHtml(termsResponse.data.content, Html.FROM_HTML_MODE_LEGACY)
                                   } else {
                                       Html.fromHtml(termsResponse.data.content)
                                   }
                                   txt_terms!!.text = result
                                   txt_terms!!.movementMethod = LinkMovementMethod.getInstance()
                               } catch (e: Exception) {
                                   e.printStackTrace()
                               }
                           } termsResponse.code == 999-> {
                               Toast.makeText(activity, resources.getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show()
                               logout()
                           } else-> {
                               showSnackBar(activity, termsResponse!!.message)
                           }
                       }

                    } else {
                        showSnackBar(activity, response.message())
                    }
                }

                override fun onFailure(call: Call<TermsResponse?>, t: Throwable) {
                    hideProgressDialog()
                    getMethodFailure(t)
                }
            })
        } else {
            showSnackBar(activity, getString(R.string.please_check_your_network))
        }
    }

    //validation
    fun getMethodFailure(t: Throwable?) {
        try {
            when
            {
                t is SocketTimeoutException-> {
                    showSnackBar(activity, getString(R.string.connection_timeout))
                } t is NetworkErrorException-> {
                    showSnackBar(activity, getString(R.string.network_error))
                } t is AuthenticatorException-> {
                    showSnackBar(activity, getString(R.string.authentiation_error))
                } else ->{
                    showSnackBar(activity, resources.getString(R.string.something_went_wrong))
                }
            }

        } catch (e: Exception) {
        }
    }

    //click
    override fun onClick(view: View) {
        when (view.id) {
            R.id.ivBackArrow -> {
                finish()
                AppUtils.finishFromLeftToRight(this)
            }
            R.id.ivRight -> dialog!!.show()
        }
    }

}