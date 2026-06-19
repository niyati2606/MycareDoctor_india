package com.mycaredoctor_india.activity;

import android.content.Intent;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import androidx.appcompat.widget.AppCompatTextView;
import android.view.View;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;

import com.mycaredoctor_india.R;
import com.mycaredoctor_india.dialog.TockenDialog;
import com.mycaredoctor_india.util.AppUtils;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class WebViewActivity extends BaseActivity {
    TockenDialog dialog;
    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    private String url = "";
    @BindView(R.id.webview)
    WebView webview;
    @BindView(R.id.main_progress)
    ProgressBar mainProgress;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_web_view);
        ButterKnife.bind(this);

        Intent intent = getIntent();
        if (intent != null) {
            url = intent.getStringExtra("url");
        }
        initView();
    }

    //initialize
    private void initView() {
        txtHeaderTitle.setText("Pdf Viewer");
        dialog = new TockenDialog(this);
        webview.setWebViewClient(new AppWebViewClients());
        webview.getSettings().setJavaScriptEnabled(true);
        webview.getSettings().setBuiltInZoomControls(true);
        try {
            url = URLEncoder.encode(url, "UTF-8");
            webview.loadUrl("http://docs.google.com/gview?embedded=true&url=" + url);
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
    }

    //click
    @OnClick({R.id.ivBackArrow, R.id.ivRight})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.ivBackArrow:
                finish();
                AppUtils.finishFromLeftToRight(getActivity());
                break;
            case R.id.ivRight:
                dialog.show();
                break;

        }
    }
    public class AppWebViewClients extends WebViewClient {
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            // TODO Auto-generated method stub
            view.loadUrl(url);
            mainProgress.setVisibility(View.VISIBLE);
            return true;
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            // TODO Auto-generated method stub
            //   super.onPageFinished(view, url);
            mainProgress.setVisibility(View.GONE);
        }
    }

}
