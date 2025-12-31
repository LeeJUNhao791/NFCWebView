package com.lckj.browser;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.FileProvider;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.DownloadManager;
import android.app.PendingIntent;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.device.SystemManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.net.http.SslError;
import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.nfc.tech.IsoDep;
import android.nfc.tech.MifareClassic;
import android.nfc.tech.MifareUltralight;
import android.nfc.tech.NdefFormatable;
import android.nfc.tech.NfcA;
import android.nfc.tech.NfcB;
import android.nfc.tech.NfcF;
import android.nfc.tech.NfcV;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.webkit.CookieManager;
import android.webkit.CookieSyncManager;
import android.webkit.JsResult;
import android.webkit.SslErrorHandler;
import android.webkit.URLUtil;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.TextView;

import com.android.BuildConfig;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.lckj.browser.customs.ClearEditText;
import com.gyf.barlibrary.ImmersionBar;
import com.lckj.browser.jsinterface.BluetoothJSInterface;
import com.lckj.browser.jsinterface.CameraJSInterface;
import com.lckj.browser.jsinterface.DeviceManagerJSInterface;
import com.lckj.browser.jsinterface.LcPrinterJSInterface;
import com.lckj.browser.jsinterface.PrinterJSInterface;
import com.lckj.browser.jsinterface.ScanJSInterface;
import com.lckj.browser.jsinterface.TusinJSInterface;
import com.lckj.browser.jsinterface.ZxingJSInterface;
import com.lckj.browser.nfc.Converter;
import com.lckj.browser.nfc.NFCUtils;
import com.lckj.browser.utils.FileUtils;
import com.lckj.browser.utils.SPUtil;

import java.io.File;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;

import static com.lckj.browser.Constants.CAMERA_REQUEST_CODE;

@SuppressLint("SetJavaScriptEnabled")
public class MainActivity extends AppCompatActivity implements ToastAction, View.OnClickListener {
    private static final String TAG = MainActivity.class.getSimpleName();
    private static final String WEB_TAG = "----> WEBTAG";

    private ImageView ivBack, ivGoto, ivRefresh, ivSetting, ivHomepage;
    private TextView searchBtn;
    private ClearEditText searchText;

    private WebView mWebView;
    private ProgressBar mProgressBar;
    private BottomSheetDialog mBottomSheetDialog;

    private PrinterJSInterface printerJS = null;
    private ScanJSInterface scanJS = null;
    private DeviceManagerJSInterface deviceManagerJS = null;
    private BluetoothJSInterface bluetoothJSInterface = null;
    private CameraJSInterface cameraJSInterface = null;

    private LcPrinterJSInterface lcprinterJS = null;
    private ZxingJSInterface zxingJSInterface = null;
    private TusinJSInterface tusinJSInterface = null;
    private String homePageUrl = "", cardNo;
    private int additionalEvent = 0, idFormat = 0;
    private NfcAdapter nfcAdapter;
    private PendingIntent pendingIntent;
    LinearLayout ll_bottom;
    Toolbar search_layout;
    // 下载完成广播接收器
    private DownloadCompleteReceiver downloadReceiver = new DownloadCompleteReceiver();
    private final String[] arrPermissions = new String[]{Manifest.permission.INTERNET, Manifest.permission.NFC, Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE};
    final int REQUEST_CODE = 0x500;
    private static final int REQUEST_CODE_OPEN_FILE = 100;

    public static String[][] TECHLISTS;
    public static IntentFilter[] FILTERS;

    static {
        try {
            // Nfc card type
            TECHLISTS = new String[][]{
                    {IsoDep.class.getName()}, {NfcA.class.getName()},
                    {NfcV.class.getName()}, {NfcF.class.getName()},
                    {NfcB.class.getName()}, {NdefFormatable.class.getName(),
                    MifareClassic.class.getName(),
                    MifareUltralight.class.getName()}
            };
            // get intentFilter
            FILTERS = new IntentFilter[]{
                    new IntentFilter(NfcAdapter.ACTION_TECH_DISCOVERED, "*/*")
            };
        } catch (Exception e) {
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 权限检查
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            checkPermission();
        }

        findViewById(Window.ID_ANDROID_CONTENT).setOnClickListener(v -> hideSoftKeyboard());

        initView();
        initData();
    }

    private void initData() {
        String home = (String) SPUtil.get(MainActivity.this, Constants.HOMEPAGE_URL, "");
        //默认跳转到home
        loadUrl(home);
    }

    private void hideSystemNavigationBar() {
        if (Build.VERSION.SDK_INT > 11 && Build.VERSION.SDK_INT < 19) {
            View view = this.getWindow().getDecorView();
            view.setSystemUiVisibility(View.GONE);
        } else if (Build.VERSION.SDK_INT >= 19) {
            View decorView = getWindow().getDecorView();
            int uiOptions = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
            decorView.setSystemUiVisibility(uiOptions);
        }
    }

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    private void initView() {
        ImmersionBar.with(this).statusBarColor(R.color.colorPrimaryDark).init();
        ivBack = findViewById(R.id.wv_back);
        ivGoto = findViewById(R.id.wv_goto);
        ivRefresh = findViewById(R.id.wv_refresh);
        ivSetting = findViewById(R.id.wv_setting);
        searchBtn = findViewById(R.id.wv_search_btn);
        ivHomepage = findViewById(R.id.wv_homepage);
        searchText = findViewById(R.id.wv_search_text);
        mProgressBar = findViewById(R.id.wv_progress);

        search_layout = findViewById(R.id.search_layout);
        ll_bottom = findViewById(R.id.ll_bottom);
        ivBack.setOnClickListener(this);
        ivGoto.setOnClickListener(this);
        ivRefresh.setOnClickListener(this);
        ivSetting.setOnClickListener(this);
        searchBtn.setOnClickListener(this);
        ivHomepage.setOnClickListener(this);
        searchText.setOnKeyListener((v, keyCode, event) -> {
            Log.e(WEB_TAG, "  OnKey事件 -> \nkeyCode:" + keyCode + "   /   event:" + event.getAction());
            if (keyCode == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_DOWN) {
                hideSoftKeyboard();
                loadUrl(searchText.getText().toString());
            }
            return false;
        });

        initWebView();
        //注册下载接收器
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(DownloadManager.ACTION_DOWNLOAD_COMPLETE);
        registerReceiver(downloadReceiver, intentFilter);

        /* 检测NFC模块是否打开 */
        int nfcStatus = NFCUtils.hasNFC(App.getInstance());
        if (nfcStatus == 1) { //已开启
            nfcAdapter = NfcAdapter.getDefaultAdapter(App.getInstance());
            pendingIntent = PendingIntent.getActivity(this, 0, new Intent(this, getClass()).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP), PendingIntent.FLAG_IMMUTABLE);
        } else if (nfcStatus == 0) { // 未开启
            if (Build.VERSION.SDK_INT > 28) {
                toast(getResources().getString(R.string.web_notify_opennfc));
                startActivity(new Intent(Settings.ACTION_NFC_SETTINGS));
            } else {
                SystemManager systemManager = new SystemManager();
                systemManager.setSelecteNfc(true);
            }
        } else if (nfcStatus == -1){ //不支持nfc
            toast(getResources().getString(R.string.nfc_notsupported));
        }

        initSettingMenu(nfcStatus);

        backAndGotoStatus();

        hideSystemNavigationBar();

        homePageUrl = "";
        if (homePageUrl != null && homePageUrl.length() > 0) {
            loadUrl(homePageUrl);
        }
    }

    @SuppressLint("JavascriptInterface")
        private void initWebView() {
        mWebView = findViewById(R.id.webview);
        mWebView.setVerticalScrollBarEnabled(false);
        mWebView.setScrollBarStyle(View.SCROLLBARS_OUTSIDE_OVERLAY);

        WebSettings webSettings = mWebView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setUseWideViewPort(true);
        webSettings.setSupportZoom(true);
        webSettings.setLoadWithOverviewMode(true);
        webSettings.setBuiltInZoomControls(true);
        webSettings.setCacheMode(WebSettings.LOAD_NO_CACHE); //关闭webview中缓存
        webSettings.setAllowFileAccess(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setJavaScriptCanOpenWindowsAutomatically(true);
        webSettings.setLoadsImagesAutomatically(true);
        webSettings.setDefaultTextEncodingName("utf-8");
        webSettings.setAllowFileAccess(true);
        webSettings.setAllowFileAccessFromFileURLs(true);
        webSettings.setAllowUniversalAccessFromFileURLs(true);
        webSettings.setDatabaseEnabled(true);
        webSettings.setMediaPlaybackRequiresUserGesture(false);//设置WebView是否通过手势触发播放媒体，默认是true，需要手势触发。

        //注册JSInterface
        printerJS = new PrinterJSInterface(this, mWebView);
        scanJS = new ScanJSInterface(this, mWebView);
        deviceManagerJS = new DeviceManagerJSInterface(this, mWebView);
        bluetoothJSInterface = new BluetoothJSInterface(this, mWebView);
        cameraJSInterface = new CameraJSInterface(this, mWebView);
        lcprinterJS = new LcPrinterJSInterface(this, mWebView);
        zxingJSInterface = new ZxingJSInterface(this, mWebView);
        tusinJSInterface = new TusinJSInterface(this, mWebView);
        mWebView.addJavascriptInterface(printerJS, "Android_Printer");
        mWebView.addJavascriptInterface(scanJS, "Android_Scan");
        mWebView.addJavascriptInterface(deviceManagerJS, "Android_Device");
        mWebView.addJavascriptInterface(bluetoothJSInterface, "Android_Bluetooth");
        mWebView.addJavascriptInterface(cameraJSInterface, "Android_Camera");
        mWebView.addJavascriptInterface(lcprinterJS, "Android_LcPrinter");
        mWebView.addJavascriptInterface(zxingJSInterface, "Android_LcZxing");
        mWebView.addJavascriptInterface(tusinJSInterface, "SeeunseeAdapter");
        mWebView.setWebContentsDebuggingEnabled(true);

        initWebViewChromeClient();
    }

    private void initSettingMenu(int nfcStatus) {
        mBottomSheetDialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.layout_bottomsheetdialog, null);
        mBottomSheetDialog.setContentView(view);
        TextView btnClearCache = view.findViewById(R.id.txt_clear_cache);
        btnClearCache.setOnClickListener(v -> {
            if (mWebView != null) {
                mWebView.clearCache(true);
                //清空cookie
                CookieSyncManager.createInstance(mWebView.getContext());  //Create a singleton CookieSyncManager within a context
                CookieManager cookieManager = CookieManager.getInstance(); // the singleton CookieManager instance
                cookieManager.removeAllCookie();// Removes all cookies.
                CookieSyncManager.getInstance().sync(); // forces sync manager to sync now

                mWebView.getContext().deleteDatabase("webviewCache.db");
                mWebView.getContext().deleteDatabase("webview.db");
                toast(R.string.clear_cache_completed);
            }
        });
        TextView txtNFCSupported = view.findViewById(R.id.txt_nfc_supported);
        if (nfcStatus < 0) {
            txtNFCSupported.setText(getResources().getString(R.string.nfc_notsupported));
        } else {
            txtNFCSupported.setText("");
        }
        RadioButton rbDec = view.findViewById(R.id.rb_10dec);
        rbDec.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                idFormat = Constants.FORMART_TYPE.DEC.ordinal();
                SPUtil.put(this, Constants.ID_FORMART, idFormat);
            }
        });
        RadioButton rbHex = view.findViewById(R.id.rb_16hex);
        rbHex.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                idFormat = Constants.FORMART_TYPE.HEX.ordinal();
                SPUtil.put(this, Constants.ID_FORMART, idFormat);
            }
        });
        RadioButton rbNull = view.findViewById(R.id.rb_null);
        rbNull.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                additionalEvent = Constants.EVENT_TYPE.NULL.ordinal();
                SPUtil.put(this, Constants.ADDITIONAL_EVENT, additionalEvent);
            }
        });
        RadioButton rbEnter = view.findViewById(R.id.rb_enter);
        rbEnter.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                additionalEvent = Constants.EVENT_TYPE.ENTER.ordinal();
                SPUtil.put(this, Constants.ADDITIONAL_EVENT, additionalEvent);
            }
        });
        RadioButton rbTab = view.findViewById(R.id.rb_tab);
        rbTab.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                additionalEvent = Constants.EVENT_TYPE.TAB.ordinal();
                SPUtil.put(this, Constants.ADDITIONAL_EVENT, additionalEvent);
            }
        });
        EditText cetAddress = view.findViewById(R.id.cet_address);
        homePageUrl = SPUtil.get(this, Constants.HOMEPAGE_URL, "").toString();
        cetAddress.setText(homePageUrl);
        TextWatcher twAddress = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                SPUtil.put(MainActivity.this, Constants.HOMEPAGE_URL, cetAddress.getText().toString().trim());
            }
        };
        TextView tvVersion = view.findViewById(R.id.tvVersion);
        tvVersion.setText("v" + BuildConfig.VERSION_NAME);
        cetAddress.addTextChangedListener(twAddress);
        additionalEvent = Integer.parseInt(SPUtil.get(this, Constants.ADDITIONAL_EVENT, 0).toString());
        idFormat = Integer.parseInt(SPUtil.get(this, Constants.ID_FORMART, 0).toString());
        switch (additionalEvent) {
            case 0:
                rbNull.setChecked(true);
                break;
            case 1:
                rbEnter.setChecked(true);
                break;
            case 2:
                rbTab.setChecked(true);
                break;
        }
        switch (idFormat) {
            case 0:
                rbDec.setChecked(true);
                break;
            case 1:
                rbHex.setChecked(true);
                break;
        }
//        mBottomSheetDialog.getWindow().findViewById(R.id.design_bottom_sheet).setBackgroundColor(Color.TRANSPARENT);
        mBottomSheetDialog.setDismissWithAnimation(true);
        mBottomSheetDialog.setOnDismissListener(dialog -> {
            this.homePageUrl = SPUtil.get(this, Constants.HOMEPAGE_URL, "").toString();
        });
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        Log.e(TAG, "onNewIntent Aciton:" + intent.getAction());

        if (intent.getAction().contains("android.nfc.action")) {
            Tag tag = intent.getParcelableExtra(NfcAdapter.EXTRA_TAG);

            if (NfcAdapter.ACTION_NDEF_DISCOVERED.equals(intent.getAction())) {
                // TODO: 2021/5/9
            } else {
                if (tag != null) {
                    // 卡号
                    if (idFormat == 0) {
                        cardNo = String.valueOf(Long.parseLong(Converter.ByteArrayToHexString(tag.getId()), 16));
                    } else {
                        cardNo = Converter.ByteArrayToHexString(tag.getId());
                    }

                    //发送键盘广播
                    Intent intent1 = new Intent("scan.rcv.enter");
                    intent1.putExtra("codestr", cardNo);//数据
                    intent1.putExtra("keymode", additionalEvent);//1：附加回车，2：附加TAB
                    intent1.putExtra("codemode", 0);
                    sendBroadcast(intent1);
                }
            }
        }
    }

    private void initWebViewChromeClient() {
        mWebView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                super.onProgressChanged(view, newProgress);
                mProgressBar.setVisibility(newProgress == 100 ? View.GONE : View.VISIBLE);
                mProgressBar.setProgress(newProgress);
            }

            @Override
            public void onReceivedTitle(WebView view, String title) {
                super.onReceivedTitle(view, title);
            }

            @Override
            public boolean onJsAlert(WebView view, String url, String message, JsResult result) {
                Log.i(WEB_TAG, "  onJsAlert -> \nurl:" + url + "\nmsg:" + message + "\nJsResult:" + result.toString());
                return super.onJsAlert(view, url, message, result);
            }
        });

        mWebView.setWebViewClient(new WebViewClient() {

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                Log.d(WEB_TAG, "onPageStarted url:" + url);
                mProgressBar.setVisibility(View.VISIBLE);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                backAndGotoStatus();
                Log.d(WEB_TAG, "onPageFinished url:" + url);
                mProgressBar.setVisibility(View.GONE);
            }

            @Override
            public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
//                super.onReceivedSslError(view, handler, error);
//                error.getCertificate();
                handler.proceed();//表示忽略证书错误，继续加载
                Log.e(WEB_TAG, "onReceivedSslError -> url:" + error.getUrl() + "  /  " + error.getPrimaryError());
            }

            @Override
            public void onPageCommitVisible(WebView view, String url) {
                super.onPageCommitVisible(view, url);
                searchText.setText(url);
                hideSoftKeyboard();
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                if (shouldOverrideUrlLoadingByApp(view, url)) {
                    return true;
                }
                return super.shouldOverrideUrlLoading(view, url);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                super.onReceivedError(view, request, error);
                backAndGotoStatus();
            }
        });

        mWebView.setDownloadListener((url, userAgent, contentDisposition, mimetype, contentLength) -> {
            toast(getResources().getString(R.string.web_notify_appstartdownload));
            downloadBySystem(url, contentDisposition, mimetype);
        });
    }

    /**
     * 根据url的scheme处理跳转第三方app的业务
     */
    private boolean shouldOverrideUrlLoadingByApp(WebView view, String url) {
        if (url.startsWith("http") || url.startsWith("https") || url.startsWith("ftp") || url.startsWith("file")) {
            //不处理http, https, ftp的请求
            view.loadUrl(url);
            return true;
        }
        try {
            Intent intent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME);
            intent.setComponent(null);
            this.startActivity(intent);
        } catch (URISyntaxException e) {
            Log.e(TAG, "URISyntaxException: " + e.getLocalizedMessage());
        } catch (ActivityNotFoundException e) {
            Log.e(TAG, "ActivityNotFoundException: " + e.getLocalizedMessage());
//            toast(getResources().getString(R.string.web_notify_appnotfound));
        }
        return true;
    }

    private void downloadBySystem(String url, String contentDisposition, String mimeType) {
        // 指定下载地址
        DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url));
        // 允许媒体扫描，根据下载的文件类型被加入相册、音乐等媒体库
        request.allowScanningByMediaScanner();
        // 设置通知的显示类型，下载进行时和完成后显示通知
        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
        // 设置通知栏的标题，如果不设置，默认使用文件名
//        request.setTitle("This is title");
        // 设置通知栏的描述
//        request.setDescription("This is description");
        // 允许在计费流量下下载
        request.setAllowedOverMetered(false);
        // 允许该记录在下载管理界面可见
        request.setVisibleInDownloadsUi(false);
        // 允许漫游时下载
        request.setAllowedOverRoaming(true);
        // 允许下载的网路类型
        request.setAllowedNetworkTypes(DownloadManager.Request.NETWORK_WIFI);
        // 设置下载文件保存的路径和文件名
        String fileName = URLUtil.guessFileName(url, contentDisposition, mimeType);
        Log.e(TAG, fileName);
//        request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q){
            request.setDestinationInExternalFilesDir(this, Environment.DIRECTORY_DOWNLOADS, fileName);
        } else {
            request.setDestinationInExternalFilesDir(this, Environment.DIRECTORY_DOWNLOADS, fileName);
        }
//        另外可选一下方法，自定义下载路径
//        request.setDestinationUri()
//        request.setDestinationInExternalFilesDir()
        final DownloadManager downloadManager = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
        // 添加一个下载任务
        long downloadId = downloadManager.enqueue(request);
        Log.e(TAG, "downloadId:" + downloadId);
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.wv_back) {
            if (!mWebView.canGoBack()) {
                return;
            }
            mWebView.goBack();
        } else if (v.getId() == R.id.wv_goto) {
            if (!mWebView.canGoForward()) {
                return;
            }
            mWebView.goForward();
        } else if (v.getId() == R.id.wv_refresh) {
            mWebView.reload();
        } else if (v.getId() == R.id.wv_search_btn) {
            hideSoftKeyboard();
            loadUrl(searchText.getText().toString());
        } else if (v.getId() == R.id.wv_setting) {
            mBottomSheetDialog.show();
        } else if (v.getId() == R.id.wv_homepage) {
            homePageUrl = SPUtil.get(this, Constants.HOMEPAGE_URL, "").toString();
            loadUrl(homePageUrl);
        }
    }

    private void backAndGotoStatus() {
        Log.e("WEBVIEW", "canGoBack=" + mWebView.canGoBack() + " canGoForward=" + mWebView.canGoForward());
        if (mWebView.canGoBack()) {
            ivBack.setEnabled(true);
            ivBack.setImageDrawable(getResources().getDrawable(R.drawable.ic_back));
        } else {
            ivBack.setEnabled(false);
            ivBack.setImageDrawable(getResources().getDrawable(R.drawable.ic_back_disabled));
        }
        if (mWebView.canGoForward()) {
            ivGoto.setEnabled(true);
            ivGoto.setImageDrawable(getResources().getDrawable(R.drawable.ic_forward));
        } else {
            ivGoto.setEnabled(false);
            ivGoto.setImageDrawable(getResources().getDrawable(R.drawable.ic_forward_disabled));
        }
    }

    private void checkNFC() {
        if (nfcAdapter != null) {
            nfcAdapter.enableForegroundDispatch(this, pendingIntent, FILTERS, TECHLISTS);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.e(TAG, "onResume");
        hideSoftKeyboard();
        checkNFC();
        if (scanJS != null) {
            scanJS.registerScanReceiver();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.e(TAG, "onPause");
        if (nfcAdapter != null) {
            // 禁用前景服务
            nfcAdapter.disableForegroundDispatch(this);
        }
        if (scanJS != null) {
            scanJS.unregisterScanReceiver();
        }
    }

    @Override
    public void onBackPressed() {
        if (mWebView != null && mWebView.canGoBack()) {
            mWebView.goBack();
        } else {
            hideSoftKeyboard();
            super.onBackPressed();
        }
    }

    @SuppressLint("NewApi")
    @Override
    protected void onDestroy() {
        if (mWebView != null) {
            mWebView.removeAllViews();
            mWebView.destroy();
            mWebView = null;
        }

        unregisterReceiver(downloadReceiver);

        ImmersionBar.with(this).destroy();
        super.onDestroy();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        //TODO：2025-07-15--> 加载缓存文件
        if (requestCode == REQUEST_CODE_OPEN_FILE && resultCode == RESULT_OK && data != null){
            Uri uri = data.getData();
            if (uri != null){
                loadLocalFile(uri);
            }
        }
        //TODO:end
        cameraJSInterface.activityResult(requestCode, resultCode, data);
        zxingJSInterface.activityResult(requestCode, resultCode, data);

    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        hideSoftKeyboard();
    }

    /**
     * 隐藏软键盘
     */
    private void hideSoftKeyboard() {
        // 隐藏软键盘，避免软键盘引发的内存泄露
        View view = getCurrentFocus();
        if (view != null) {
            InputMethodManager manager = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (manager != null && manager.isActive(view)) {
                manager.hideSoftInputFromWindow(view.getWindowToken(), InputMethodManager.HIDE_NOT_ALWAYS);
            }
        }
    }

    private void loadUrl(String url) {
        String str = url.replace(" ", "");
        str = str.replace("\n", "");
        if ("".equals(url)) {
            mWebView.loadUrl("");
            return;
        }
        if (str.startsWith("https://") || str.startsWith("http://") || str.startsWith("file:///")) {
            mWebView.loadUrl(str);
        } else {
            String newUrl = "http://" + str;
            mWebView.loadUrl(newUrl);
        }

    }

    /*private void checkPermission() {
        // 先判断有没有权限
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.INTERNET) != PackageManager.PERMISSION_GRANTED ||
                ActivityCompat.checkSelfPermission(this, Manifest.permission.NFC) != PackageManager.PERMISSION_GRANTED ||
                ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED ||
                ActivityCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrPermissions, REQUEST_CODE);
        }
    }*/

    /**
     * 适配A10和A13的存储权限
     */
    private void checkPermission() {
        List<String> requiredPermissions = new ArrayList<>();

        requiredPermissions.add(Manifest.permission.INTERNET);
        requiredPermissions.add(Manifest.permission.NFC);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13 及以上：使用更细粒度的媒体权限
            requiredPermissions.add(Manifest.permission.READ_MEDIA_IMAGES);
            requiredPermissions.add(Manifest.permission.READ_MEDIA_VIDEO);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10-12：保留 READ_EXTERNAL_STORAGE
            requiredPermissions.add(Manifest.permission.READ_EXTERNAL_STORAGE);
        } else {
            // Android 9 及以下仍需 WRITE/READ_EXTERNAL_STORAGE
            requiredPermissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
            requiredPermissions.add(Manifest.permission.READ_EXTERNAL_STORAGE);
        }

        for (String perm : requiredPermissions) {
            if (ActivityCompat.checkSelfPermission(this, perm) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, requiredPermissions.toArray(new String[0]), REQUEST_CODE);
                return;
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }

    private class DownloadCompleteReceiver extends BroadcastReceiver {

        @Override
        public void onReceive(Context context, Intent intent) {
            Log.v("onReceive. intent:{}", intent != null ? intent.toUri(0) : null);
            if (intent != null) {
                if (DownloadManager.ACTION_DOWNLOAD_COMPLETE.equals(intent.getAction())) {
                    toast(MainActivity.this.getResources().getString(R.string.web_notify_appdownloadcomplete));
                    long downloadId = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1);
                    Log.e(TAG, "downloadId:" + downloadId);
                    DownloadManager downloadManager = (DownloadManager) context.getSystemService(DOWNLOAD_SERVICE);
                    String type = downloadManager.getMimeTypeForDownloadedFile(downloadId);
                    Log.e(TAG, "getMimeTypeForDownloadedFile:" + type);
                    if (TextUtils.isEmpty(type)) {
                        type = "*/*";
                    }
                    Uri uri = downloadManager.getUriForDownloadedFile(downloadId);
                    Log.e(TAG, "UriForDownloadedFile:" + uri);
                    if (uri != null) {
                        Intent handlerIntent = new Intent(Intent.ACTION_VIEW);
                        handlerIntent.setDataAndType(uri, type);
                        handlerIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        context.startActivity(handlerIntent);
                    }
                }
            }
        }
    }


    /**
     * 加载缓存文件
     * @param fileUri
     */
    private void loadLocalFile(Uri fileUri){
        try {
            String filePath = FileUtils.getPath(this, fileUri);
            if (filePath != null && new File(filePath).exists()){
                FileProvider.getUriForFile(this,getPackageName() + ".fileprovider",new File(filePath));
                mWebView.loadUrl("file://" + filePath);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void openFileWithSAF(){
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("*/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(intent, REQUEST_CODE_OPEN_FILE);
    }


}