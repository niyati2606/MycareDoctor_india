package com.mycaredoctor_india.activity;

import android.os.Bundle;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import android.text.TextUtils;
import android.view.View;

import com.mycaredoctor_india.R;
import com.mycaredoctor_india.util.AppUtils;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class TransferMoneyActivity extends BaseActivity {

    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    @BindView(R.id.ivRight)
    AppCompatImageView ivRight;
    @BindView(R.id.et_bank)
    AppCompatEditText etBank;
    @BindView(R.id.et_account_Number)
    AppCompatEditText etAccountNumber;
    @BindView(R.id.et_account_holder_name)
    AppCompatEditText etAccountHolderName;
    @BindView(R.id.et_amount)
    AppCompatEditText etAmount;
    @BindView(R.id.et_IFSC_code)
    AppCompatEditText etIFSCCode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transfer_money);
        ButterKnife.bind(this);
        initView();
    }

    private void initView() {

        ivRight.setVisibility(View.GONE);
        txtHeaderTitle.setText(getResources().getString(R.string.transfer_to_Bank_Account));

    }

    @OnClick({R.id.ivBackArrow, R.id.btn_transfer})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.ivBackArrow:
                finish();
                AppUtils.finishFromLeftToRight(this);
                break;
            case R.id.btn_transfer:
                if (transferMoneyValidation()) {

                }
                break;
        }
    }


    /***check validation***/
    private boolean transferMoneyValidation() {
        if (TextUtils.isEmpty(AppUtils.getText(etBank))) {
            showSnackBar(getActivity(), getString(R.string.please_enter_bank_name));
            return false;
        } else if (TextUtils.isEmpty(AppUtils.getText(etAccountNumber))) {
            showSnackBar(getActivity(), getString(R.string.please_enter_account_number));
            return false;
        } else if (TextUtils.isEmpty(AppUtils.getText(etAccountHolderName))) {
            showSnackBar(getActivity(), getString(R.string.please_enter_account_holder_name));
            return false;
        } else if (TextUtils.isEmpty(AppUtils.getText(etAmount))) {
            showSnackBar(getActivity(), getString(R.string.please_enter_amount));
            return false;
        } else if (TextUtils.isEmpty(AppUtils.getText(etIFSCCode))) {
            showSnackBar(getActivity(), getString(R.string.please_enter_IFSC_code));
            return false;
        } else {
            return true;
        }
    }
}
