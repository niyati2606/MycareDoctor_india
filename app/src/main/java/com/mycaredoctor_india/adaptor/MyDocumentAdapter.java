package com.mycaredoctor_india.adaptor;

import android.app.ProgressDialog;
import android.content.Context;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import com.mycaredoctor_india.R;
import com.mycaredoctor_india.model.DocumentDataListResponse.DocumentDataList;
import com.mycaredoctor_india.video_calling.activity.MultiPartyActivity;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;

import butterknife.BindView;
import butterknife.ButterKnife;

public class MyDocumentAdapter extends RecyclerView.Adapter<MyDocumentAdapter.MyViewHolder> {

    private final WebView webview;
    private final LinearLayout layout_document;
    private final LinearLayout li_webvie;
    private int backflag;
    private final AppCompatTextView txtHeaderTitle;
    private final AppCompatImageView ivBackArrow;
    Context context;
    ArrayList<DocumentDataList> list;
    private DocumentAdapter.OnItemClickLister onItemClickLister = null;
    public ProgressDialog progressDialog;

    public MyDocumentAdapter(Context context, ArrayList<DocumentDataList> list, WebView webView, LinearLayout li_webvie, LinearLayout layout_document, int backflag, AppCompatTextView txtHeaderTitle, AppCompatImageView ivBackArrow) {
        this.context = context;
        this.list = list;
        this.webview = webView;
        this.li_webvie = li_webvie;
        this.layout_document = layout_document;
        this.backflag = backflag;
        this.txtHeaderTitle = txtHeaderTitle;
        this.ivBackArrow = ivBackArrow;
    }


    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        return new MyViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_document,
                viewGroup, false));
    }

    public void setOnItemClickLister(DocumentAdapter.OnItemClickLister onItemClickLister) {
        this.onItemClickLister = onItemClickLister;
    }

    public interface OnItemClickLister {
        void itemClicked(View view, int position);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int i) {

        holder.txtPdfName.setText(list.get(i).getTitle());
        holder.llItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                    Intent intent = new Intent();
                intent.setDataAndType(Uri.parse(list.get(i).getFilename()), "application/pdf");
                Intent chooserIntent = Intent.createChooser(intent, "Open Report");
                context.startActivity(chooserIntent);

           /*     li_webvie.setVisibility(View.VISIBLE);
                layout_document.setVisibility(View.GONE);
                MultiPartyActivity.backflag = 4;
                webview.setWebViewClient(new AppWebViewClients());
                webview.getSettings().setJavaScriptEnabled(true);
                webview.getSettings().setBuiltInZoomControls(true);
                try {
                    String url = URLEncoder.encode(list.get(i).getFilename(), "UTF-8");
                    webview.loadUrl("http://docs.google.com/gview?embedded=true&url=" + url);
                } catch (UnsupportedEncodingException e) {
                    e.printStackTrace();
                }*/
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class AppWebViewClients extends WebViewClient {
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            // TODO Auto-generated method stub
            view.loadUrl(url);
//            mainProgress.setVisibility(View.VISIBLE);
            showProgressDialog(context);
            return true;
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            // TODO Auto-generated method stub
            //   super.onPageFinished(view, url);
            //          mainProgress.setVisibility(View.GONE);
        hideProgressDialog();
        }
    }

    /**
     * SIMPLE DIALOG PROGRESS
     */
    public void showProgressDialog(Context ctx) {
        try {
            progressDialog = ProgressDialog.show(ctx, "", context.getString(R.string.str_please_wait), true, false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //hicedialog
    public void hideProgressDialog() {
        try {
            if (progressDialog != null && progressDialog.isShowing()) {
                progressDialog.cancel();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public class MyViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        @BindView(R.id.txt_pdf_name)
        AppCompatTextView txtPdfName;
        @BindView(R.id.llItem)
        RelativeLayout llItem;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            ButterKnife.bind(this, itemView);
            itemView.setOnClickListener(this);

        }

        @Override
        public void onClick(View v) {
            if (onItemClickLister != null) {
                onItemClickLister.itemClicked(v, getAdapterPosition());
            }
        }
    }
}
