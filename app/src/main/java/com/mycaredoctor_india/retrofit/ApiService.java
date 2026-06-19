package com.mycaredoctor_india.retrofit;


import com.google.gson.JsonObject;
import com.mycaredoctor_india.model.AcceptPatientResponse;
import com.mycaredoctor_india.model.AddPrescriptionResponse.AddPrescriptionModel;
import com.mycaredoctor_india.model.AppointmentListResponse.AppointmentListModel;
import com.mycaredoctor_india.model.AudioNote.AudioNoteResponse;
import com.mycaredoctor_india.model.CityResponse.CityResponse;
import com.mycaredoctor_india.model.ContactUsResponse;
import com.mycaredoctor_india.model.CountryResponse.CountryResponse;
import com.mycaredoctor_india.model.DocumentCountResponse;
import com.mycaredoctor_india.model.DocumentDataListResponse.DocumentListModel;
import com.mycaredoctor_india.model.EmailVerifyResponse;
import com.mycaredoctor_india.model.GeneralResponse;
import com.mycaredoctor_india.model.HospitalRefreshtoken;
import com.mycaredoctor_india.model.HospitalResponsde;
import com.mycaredoctor_india.model.HospitalResponse.HospitalResponse;
import com.mycaredoctor_india.model.Hospital_ListResponse;
import com.mycaredoctor_india.model.LabResponse;
import com.mycaredoctor_india.model.LaboratoryDictionaryResponse;
import com.mycaredoctor_india.model.LanguageResponse.LanguageList;
import com.mycaredoctor_india.model.LogInResponse;
import com.mycaredoctor_india.model.LogOutResponse;
import com.mycaredoctor_india.model.MedicalDocumentListResponse.DocumentListResponse;
import com.mycaredoctor_india.model.MyHospitalResponse.MyHospitalResponse;
import com.mycaredoctor_india.model.NoteListResponse.NoteListResponse;
import com.mycaredoctor_india.model.NotificationCountResponse;
import com.mycaredoctor_india.model.NotificationListResponse.NotificationList;
import com.mycaredoctor_india.model.PatientFolderListResponse.PatientFolderListResponse;
import com.mycaredoctor_india.model.PatientHospital_Resonse;
import com.mycaredoctor_india.model.PatientListResponse.PatientListResponse;
import com.mycaredoctor_india.model.PatientResponse;
import com.mycaredoctor_india.model.PharmacyDictionaryResponse;
import com.mycaredoctor_india.model.PharmacyResponse.PharmacyResponse;
import com.mycaredoctor_india.model.PharmacylistResponse;
import com.mycaredoctor_india.model.PrescripationDataResponse.PrescripationDateModel;
import com.mycaredoctor_india.model.PrescriptionDetailResponse.PrescriptionDetailResponse;
import com.mycaredoctor_india.model.PrescriptionListResponse.PrescriptionListModel;
import com.mycaredoctor_india.model.ProfileIndividual_Response;
import com.mycaredoctor_india.model.ProfileResponse;
import com.mycaredoctor_india.model.QRCode;
import com.mycaredoctor_india.model.RegisterResponse;
import com.mycaredoctor_india.model.ScheduleResponse;
import com.mycaredoctor_india.model.SearchHospitalResponse.SearchHospitalResponse;
import com.mycaredoctor_india.model.SelectDoctorResponse.SelectDoctorModel;
import com.mycaredoctor_india.model.SelectHospitalResponse;
import com.mycaredoctor_india.model.SpecialityResponse;
import com.mycaredoctor_india.model.StateResponse.StateResponse;
import com.mycaredoctor_india.model.TermsResponse;
import com.mycaredoctor_india.model.UpdateProfileResponse;
import com.mycaredoctor_india.model.UploadPrescription_Response;
import com.mycaredoctor_india.model.VideoAddResponse;
import com.mycaredoctor_india.model.VideoListResponse;
import com.mycaredoctor_india.model.Videocalling_response;
import com.mycaredoctor_india.model.WalletResponse.WalletResponse;
import com.mycaredoctor_india.model.WeeklyModel;

import java.util.HashMap;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.FieldMap;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.Headers;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.PartMap;

public interface ApiService {

     @POST(RestConstant.SIGN_UP)
    Call<RegisterResponse> getSignUpApi(@Body JsonObject parameters);

    @POST(RestConstant.SEND_OTP)
    Call<GeneralResponse> getOtpSendApi(@Body JsonObject parameters);

    @POST(RestConstant.FORGOT_SEND_OTP)
    Call<GeneralResponse> getForgotOtpSendApi(@Body JsonObject parameters);

    @POST(RestConstant.VERIFY_OTP)
    Call<GeneralResponse> getVerifyOtpApi(@Body JsonObject parameters);

    @POST(RestConstant.LOGIN_VERIFY_EMAIL_OTP)
    Call<EmailVerifyResponse> getEmailVerifyOtp(@Body JsonObject parameters);

    @FormUrlEncoded
    @POST(RestConstant.LOGIN_VERIFY_MYCARE_ID_OTP)
    Call<EmailVerifyResponse> getMycareIdVerifyOtp(@FieldMap HashMap<String, String> parameters);

    @POST(RestConstant.TERMS)
    Call<TermsResponse> getTermsApi(@Body JsonObject parameters);

    @POST(RestConstant.LOGIN)
    Call<LogInResponse> getLogInApi(@Body JsonObject parameters);

    @POST(RestConstant.LOGOUT)
    Call<LogOutResponse> getLogOutApi(@Body JsonObject parameters);

    @POST(RestConstant.CHANGEPASS)
    Call<GeneralResponse> getChangePasswordApi(@Body JsonObject parameters);

    @POST(RestConstant.UPDATEPROFILE)
    Call<UpdateProfileResponse> getUpDateProfile(@Body JsonObject parameters);

    @POST(RestConstant.FORGOTPASS)
    Call<GeneralResponse> getForgotPasswordApi(@Body JsonObject parameters);

    @FormUrlEncoded
    @POST(RestConstant.LANGUAGE)
    Call<LanguageList> getLanguage_List_Api(@FieldMap HashMap<String, String> parameters);

    @POST(RestConstant.PROFILE)
    Call<ProfileResponse> getProfile(@Body JsonObject parameters);

    @POST(RestConstant.PROFILE)
    Call<ProfileIndividual_Response> getProfile_individual(@Body JsonObject parameters);

    @POST(RestConstant.PATIENTLIST)
    Call<PatientListResponse> getPatient_List_Api(@Body JsonObject parameters);

    @FormUrlEncoded
    @POST(RestConstant.HOSPITAL)
    Call<HospitalResponse> getHospital_Api(@FieldMap HashMap<String, String> parameters);

    @FormUrlEncoded
    @POST(RestConstant.HOSPITAL)
    Call<SearchHospitalResponse> getHospital_search_list_Api(@FieldMap HashMap<String, String> parameters);

    @Headers("Content-Type: application/json")
    @POST(RestConstant.COUNTRYLIST)
    Call<CountryResponse> getCountry_Api(@Body JsonObject parameters);

    @Headers("Content-Type: application/json")
    @POST(RestConstant.STATE_LIST)
    Call<StateResponse> getState_Api(@Body JsonObject parameters);

    @POST(RestConstant.MAILSCAN)
    Call<TermsResponse> getscanmail(@Body JsonObject parameters);

     @POST(RestConstant.CITY_LIST)
    Call<CityResponse> getCity_Api(@Body JsonObject parameters);

    @FormUrlEncoded
    @POST(RestConstant.PHARMACY_LIST)
    Call<PharmacyResponse> getPharmacyList_Api(@FieldMap HashMap<String, String> parameters);
    
    @POST(RestConstant.PRESCRIPTION_DETAIL)
    Call<PrescriptionDetailResponse> prescriptionDetail_Api(@Body JsonObject parameters);

    @POST(RestConstant.PRESCRIPATION_DATA)
    Call<PrescripationDateModel> prescripation_data(@Body JsonObject parameters);

    @POST(RestConstant.ADD_NOTE)
    Call<GeneralResponse> addNote(@Body JsonObject parameters);

    @POST(RestConstant.NOTE_LIST)
    Call<NoteListResponse> noteList(@Body JsonObject parameters);

    @POST(RestConstant.AUDIOLIST)
    Call<AudioNoteResponse> audioList(@Body JsonObject parameters);

    @POST(RestConstant.EDIT_NOTE)
    Call<GeneralResponse> editNote(@Body JsonObject parameters);

    @POST(RestConstant.SELECT_DOCTOR)
    Call<SelectDoctorModel> doctorList_Api(@Body JsonObject parameters);

    @POST(RestConstant.APPOINTMENT_LIST)
    Call<AppointmentListModel> appoinmentList_Api(@Body JsonObject parameters);

    @POST(RestConstant.APPOINTMENT_CONFIRM_REJECT)
    Call<GeneralResponse> appoinment_confirm_reject_Api(@Body JsonObject parameters);

    @POST(RestConstant.FOLDER_DOCUMENT)
    Call<PatientFolderListResponse> folder_Document_Api(@Body JsonObject parameters);

    @POST(RestConstant.MEDICAL_DOCUMENT_LIST)
    Call<DocumentListResponse> medical_documentList_Api(@Body JsonObject parameters);

    @POST(RestConstant.NOTIFICATION_LIST)
    Call<NotificationList> notificationList_Api(@Body JsonObject parameters);

    @POST(RestConstant.CONTACT_US)
    Call<ContactUsResponse> contactUs_Api(@Body JsonObject parameters);

    @POST(RestConstant.DOCUMENT_COUNT)
    Call<DocumentCountResponse> documentCount_Api(@Body JsonObject parameters);

    @POST(RestConstant.FORGOT_NEW_PASSWORD)
    Call<GeneralResponse> forgotNewPassword_Api(@Body JsonObject params);

    @POST(RestConstant.MEDICAL_DOCUMENT_DELETE)
    Call<GeneralResponse> medicalDocumentDelete_Api(@Body JsonObject params);

    @POST(RestConstant.MY_WALLET)
    Call<WalletResponse> myWallet_Api(@Body JsonObject parameters);

    @POST(RestConstant.NOTIFICATION_COUNT)
    Call<NotificationCountResponse> notification_count_Api(@Body JsonObject parameters);

    @POST(RestConstant.NOTIFICATION_DELETE)
    Call<GeneralResponse> notification_Delete_Api(@Body JsonObject parameters);

    @POST(RestConstant.MYHOSPITAL)
    Call<MyHospitalResponse> myHospitalListApi(@Body JsonObject params);

    @POST(RestConstant.ACCEPT_REJECT)
    Call<GeneralResponse> getAccept_reject(@Body JsonObject params);

    @POST(RestConstant.SPECIALITY)
    Call<SpecialityResponse> getSpeciality(@Body JsonObject params);

    @POST(RestConstant.UPLOAD_PRESCRIPTION)
    Call<UploadPrescription_Response> getuploadprescription(@Body JsonObject parameters);

    @POST(RestConstant.ACCEPT_PATIENT_LIST)
    Call<AcceptPatientResponse> getacceptpatientlist(@Body JsonObject parameters);

    @POST(RestConstant.WORK_SCHEDULE)
    Call<GeneralResponse> updateWorkSchedule(@Body JsonObject parameters);

    @POST(RestConstant.GET_SCHEDULELIST)
    Call<ScheduleResponse> getScheduleList(@Body JsonObject parameters);

    @FormUrlEncoded
    @POST(RestConstant.HOSPITAL_PATIENT)
    Call<PatientHospital_Resonse> getPatient_Hospital(@FieldMap HashMap<String, String> params);


    @POST(RestConstant.VIDEOCALL_NOTIFICATION)
    Call<Videocalling_response> getVideocallNotification(@Body JsonObject parameters);

    @POST(RestConstant.DOCUMENT_LIST)
    Call<DocumentListModel> document_data_list(@Body JsonObject parameters);

    @FormUrlEncoded
    @POST(RestConstant.DISCONNECT_CONNECTION)
    Call<Videocalling_response> getdisconnectNotification(@FieldMap HashMap<String, String> params);

    @POST(RestConstant.Send_callingNotification)
    Call<Videocalling_response> get_SendCallingNotification(@Body JsonObject parameters);

    @FormUrlEncoded
    @POST(RestConstant.send_reject_notification)
    Call<GeneralResponse> get_RejectNotification(@FieldMap HashMap<String, String> params);

    @FormUrlEncoded
    @POST(RestConstant.SELECT_HOSPITAL_LIST)
    Call<Hospital_ListResponse> get_Hospital_listApi(@FieldMap HashMap<String, String> params);

    @FormUrlEncoded
    @POST(RestConstant.VIDEOCALL_LIST)
    Call<VideoListResponse> getVideoList(@FieldMap HashMap<String, String> params);

    @FormUrlEncoded
    @POST(RestConstant.SELECT_HOSPITAL)
    Call<HospitalResponsde> getHospital(@FieldMap HashMap<String, String> params);

    @POST(RestConstant.VIDEO_ADD)
    Call<VideoAddResponse> getVideoAdd(@Body JsonObject parameters);

    @POST(RestConstant.TIMECHECK)
    Call<WeeklyModel> timerCheck(@Body JsonObject parameters);

    @POST(RestConstant.REGISTERED_HOSPITAL)
    Call<MyHospitalResponse> registerHospital(@Body JsonObject parameters);

    @POST(RestConstant.SEND_REQUEST_HOSPITAL)
    Call<GeneralResponse> sendRequest_Hospital(@Body JsonObject parameters);

    @POST(RestConstant.SELECT_HOSPITAL_CLINIC)
    Call<SelectHospitalResponse> selectHospital_clinic(@Body JsonObject parameters);

    @POST(RestConstant.PATIENT)
    Call<PatientResponse> patientapi(@Body JsonObject parameters);

    @POST(RestConstant.PHARMACY_DICTIONAARY)
    Call<PharmacyDictionaryResponse> pharmacy_dictionary(@Body JsonObject parameters);

    @POST(RestConstant.LABORATORY_DICTIONARY)
    Call<LaboratoryDictionaryResponse> Laboratory_dictionary(@Body JsonObject parameters);

    @POST(RestConstant.AUDIO_FILE)
    Call<GeneralResponse> getuploadaudiofile(@Body JsonObject parameters);

    @POST(RestConstant.READNOTIFICATION)
    Call<GeneralResponse> getRead(@Body JsonObject parameters);

    @POST(RestConstant.HOSPITAL_WEEKLYSCHEDULE)
    Call<WeeklyModel> hospital_timerCheck(@Body JsonObject parameters);

    @POST(RestConstant.QRCODE_GENERATE)
    Call<QRCode> getQRCode(@Body JsonObject parameters);

    @POST(RestConstant.Hospital_token)
    Call<HospitalRefreshtoken> getHospitalrefreshtoken(@Body JsonObject parameters);

    @POST(RestConstant.ADD_LABORATORY)
    Call<GeneralResponse> add_laboratory(@Body JsonObject parameters);

    @POST(RestConstant.ADD_PHARMACY)
    Call<GeneralResponse> add_phrmacy(@Body JsonObject parameters);

    @POST(RestConstant.SELECTED_PHARMACYLIST)
    Call<PharmacylistResponse> getPharmacyLIst(@Body JsonObject parameters);

    @POST(RestConstant.SELECTED_LABLIST)
    Call<LabResponse> getLAb_List(@Body JsonObject parameters);

    @POST(RestConstant.SEND_PRESCRIPTION_LABORATORY)
    Call<GeneralResponse> sendpres_laboratory(@Body JsonObject parameters);

    @POST(RestConstant.SEND_PRESCRIPTION_PHARMACY)
    Call<GeneralResponse> sendPres_Pharmacy(@Body JsonObject parameters);
}