package com.mycaredoctor_india.activity

import android.accounts.AuthenticatorException
import android.accounts.NetworkErrorException
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.Toast
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.mycaredoctor_india.R
import com.mycaredoctor_india.adaptor.Laboratory_PrescriptionAdapter
import com.mycaredoctor_india.model.GeneralResponse
import com.mycaredoctor_india.model.Medical
import com.mycaredoctor_india.model.MedicalDetails
import com.mycaredoctor_india.onclick_listener.OnClickvalue
import com.mycaredoctor_india.retrofit.RetrofitRestClient_Encryption
import com.mycaredoctor_india.util.AppUtils
import com.mycaredoctor_india.util.MySharedPreferences
import kotlinx.android.synthetic.main.activity_laboratory__eprescription.*
import kotlinx.android.synthetic.main.common_layout.*
import org.json.JSONException
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.net.SocketTimeoutException
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*

class Laboratory_Eprescription : BaseActivity(), View.OnClickListener, OnClickvalue {
    var medicineDetalAdapter: Laboratory_PrescriptionAdapter? = null
    var medicalDetailslist = ArrayList<MedicalDetails>()
    var al = ArrayList<Medical>()
    var id: Int? = null
    var patient_id: kotlin.String? = null
    var flag: kotlin.String? = ""
    var datePickerDialog: DatePickerDialog? = null
    var calendar = Calendar.getInstance()
    var isavailable = false
    var date1: Date ? = null
    var date2: Date ? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_laboratory__eprescription)
        ivRight.setVisibility(View.INVISIBLE)
        id = intent.getIntExtra("ID", 0)
        patient_id = intent.getStringExtra("PATIENT_ID")
        flag = intent.getStringExtra("FLAG")
        txt_header_title.setText(getString(R.string.eprescription))
        val medicalDetails = MedicalDetails()
        medicalDetails.name = ""
        medicalDetails.frequency = ""
        medicalDetails.totaldays = ""
        medicalDetailslist.add(medicalDetails)
        medicineDetalAdapter = Laboratory_PrescriptionAdapter(medicalDetailslist, getActivity(), this@Laboratory_Eprescription)
        val mnLayoutManager: RecyclerView.LayoutManager = LinearLayoutManager(applicationContext)
        recycle_medicine.setLayoutManager(mnLayoutManager)
        recycle_medicine.setItemAnimator(DefaultItemAnimator())
        recycle_medicine.setAdapter(medicineDetalAdapter)
        layout_additems.setOnClickListener(this)
        bt_send.setOnClickListener(this)
        li_startdate.setOnClickListener(this)
        li_enddate.setOnClickListener(this)
        ivBackArrow.setOnClickListener(this)
    }

    override fun onClick(view: View?) {
        when (view?.id) {
            R.id.layout_additems -> {
                setview()

            }
            R.id.ivBackArrow -> {
                finish()

            }

            R.id.bt_send -> {
                if (validation()) {
                    sendApi_laboratory()
                }

            }
            R.id.li_startdate -> {
                hideKeyboard(this)
                datePickerDialog = DatePickerDialog(this@Laboratory_Eprescription,
                        { datePicker, year, month, day ->
                            val simpledateformat = SimpleDateFormat("yyyy-MM-dd")
                            val newDate = Calendar.getInstance()
                            newDate[year, month] = day
                            val selectedDate = simpledateformat.format(newDate.time)
                            txt_starttime.text = selectedDate
                        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
                datePickerDialog!!.datePicker.minDate = calendar.getTimeInMillis()
                datePickerDialog!!.show()

            }
            R.id.li_enddate -> {
                hideKeyboard(this)
                datePickerDialog = DatePickerDialog(this@Laboratory_Eprescription,
                        { datePicker, year, month, day ->
                            val simpledateformat = SimpleDateFormat("yyyy-MM-dd")
                            val newDate = Calendar.getInstance()
                            newDate[year, month] = day
                            val selectedDate = simpledateformat.format(newDate.time)
                            txt_end.text = selectedDate
                        }, calendar[Calendar.YEAR], calendar[Calendar.MONTH], calendar[Calendar.DAY_OF_MONTH])
                datePickerDialog!!.datePicker.minDate = calendar.timeInMillis
                datePickerDialog!!.show()


            }
        }
    }

    //validtion
    private fun validation(): Boolean {
        datedifference()
        isavailable = true
        al.clear()
        for (i in medicalDetailslist.indices) {
            val views = recycle_medicine.getChildAt(i)
            val et_labtest = views.findViewById<EditText>(R.id.et_labtest)
            val medical = Medical()
            medical.name = et_labtest.text.toString()
            al.add(medical)
            if (TextUtils.isEmpty(AppUtils.getText(et_labtest))) {
                showSnackBar(activity, getString(R.string.please_enter_test_name))
                isavailable = false
                break
            }
        }
        return if (isavailable == false) {
            false
        } else if (TextUtils.isEmpty(AppUtils.getText(txt_starttime))) {
            showSnackBar(activity, getString(R.string.please_enter_start_Date))
            false
        } else if (TextUtils.isEmpty(AppUtils.getText(txt_end))) {
            showSnackBar(activity, getString(R.string.please_enter_end_Date))
            false
        } /*else if (TextUtils.isEmpty(AppUtils.getText(et_remark))) {
            showSnackBar(activity, getString(R.string.please_enter_remark))
            false
        }*/ else if (isTimeAfter(date1, date2) == false) {
            showSnackBar(activity, "Please enter start date less than  end date")
            return false
        }else {
            true
        }
    }

    private fun datedifference() {
        date2 = null
        try {
            date2 = SimpleDateFormat("yyyy-MM-dd").parse(txt_end.text.toString())
        } catch (e: ParseException) {
            e.printStackTrace()
        }
        val sDate1 = txt_starttime.text.toString()
        date1 = null
        try {
            date1 = SimpleDateFormat("yyyy-MM-dd").parse(sDate1)
        } catch (e: ParseException) {
            e.printStackTrace()
        }
        println(sDate1 + "\t" + date1)

    }

    //set the view
    private fun setview() {
        // al.add(1);
        val medicalDetails = MedicalDetails()
        medicalDetails.name = ""
        medicalDetailslist.add(medicalDetails)
        medicineDetalAdapter = Laboratory_PrescriptionAdapter(medicalDetailslist, getActivity(), this@Laboratory_Eprescription)
        val mnLayoutManager: RecyclerView.LayoutManager = LinearLayoutManager(applicationContext)
        recycle_medicine.layoutManager = mnLayoutManager
        recycle_medicine.itemAnimator = DefaultItemAnimator()
        recycle_medicine.adapter = medicineDetalAdapter
    }

    private fun sendApi_laboratory() {

        val gson = GsonBuilder().create()
        val medicalarray = gson.toJsonTree(al).asJsonArray
        if (AppUtils.isConnectedToInternet(activity)) {
            showProgressDialog(this)
            val params = JSONObject()
            try {
                if (MySharedPreferences.getMySharedPreferences().accositedType.equals("Hospital"))
                    params.put("hospital_id", MySharedPreferences.getMySharedPreferences().hospitalId.toString())

                params.put("physician_user_id", MySharedPreferences.getMySharedPreferences().doctorID.toString())
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().deviceId)
                params.put("access_token", MySharedPreferences.getMySharedPreferences().accessToken)
                if (id!! >0)
                params.put("laboratory_id", "" + id)
                params.put("e_prescription", "" + medicalarray)
                params.put("start_date", AppUtils.getText(txt_starttime))
                params.put("expire_date", AppUtils.getText(txt_end))
                params.put("patient_user_id", patient_id)
                params.put("remarks", AppUtils.getText(et_remark))
            } catch (e: JSONException) {
                e.printStackTrace()
            }
            Log.e("--->sendApi_laboratory", params.toString())

            val jsonParser = JsonParser()
            val param = jsonParser.parse(params.toString()) as JsonObject

            val call: Call<GeneralResponse>
            call = RetrofitRestClient_Encryption.getInstance().sendpres_laboratory(param)

            call.enqueue(object : Callback<GeneralResponse?> {
                override fun onResponse(call: Call<GeneralResponse?>, response: Response<GeneralResponse?>) {
                    hideProgressDialog()
                    val generalResponse: GeneralResponse?
                    if (response.isSuccessful) {
                        generalResponse = response.body()
                        if (Objects.requireNonNull(generalResponse)!!.code == 200) {
                            Toast.makeText(this@Laboratory_Eprescription, generalResponse!!.message, Toast.LENGTH_LONG).show()
                            startActivity(Intent(this@Laboratory_Eprescription, DashBoardActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK))
                            finish()
                        } else if (Objects.requireNonNull(generalResponse)!!.code == 999) {
                            Toast.makeText(activity, resources.getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show()
                            logout()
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
            //      txtNoData.setText(getResources().getString(R.string.please_check_your_network));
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

    //keyboar handle
    fun hideKeyboard(activity: Laboratory_Eprescription) {
        val imm = activity.getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        //Find the currently focused view, so we can grab the correct window token from it.
        var view = activity.currentFocus
        //If no view currently has focus, create a new one, just so we can grab a window token from it
        if (view == null) {
            view = View(activity)
        }
        imm.hideSoftInputFromWindow(view.windowToken, 0)
    }

    //remove dynamic item
    override fun onclick(pos: Int, s: String?) {
        medicalDetailslist.removeAt(pos)
        medicineDetalAdapter = Laboratory_PrescriptionAdapter(medicalDetailslist, getActivity(), this@Laboratory_Eprescription)
        val mnLayoutManager: RecyclerView.LayoutManager = LinearLayoutManager(applicationContext)
        recycle_medicine.layoutManager = mnLayoutManager
        recycle_medicine.itemAnimator = DefaultItemAnimator()
        recycle_medicine.adapter = medicineDetalAdapter

    }
}

