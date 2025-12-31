package com.lckj.browser.jsinterface;

import android.app.Activity;
import android.webkit.WebView;

public abstract class BaseJSInterface {

    protected WebView mWebView = null;
    protected Activity mActivity = null;

    public BaseJSInterface(Activity activity, WebView wb) {
        this.mActivity = activity;
        this.mWebView = wb;
    }

}
