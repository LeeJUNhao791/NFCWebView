package com.lckj.browser.jsinterface;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Log;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;

import com.example.lc_print_sdk.PrintUtil;
import com.lckj.browser.R;
import com.lckj.browser.utils.BitmapUtils;

import org.json.JSONException;
import org.json.JSONObject;

public class TusinJSInterface extends BaseJSInterface implements PrintUtil.PrinterBinderListener {

    private static final String TAG = "TusinJSInterface";
    private String printCallbackFuncName;
    private String scanCallbackFuncName;
    PrintUtil util;

    //客户封装的打印API接口
    public TusinJSInterface(Activity activity, WebView wb) {
        super(activity, wb);
        Log.e(TAG, "TusinJSInterface: mWebView.getContext() --> " + mWebView.getContext());
        util = PrintUtil.getInstance(mWebView.getContext());
        Log.e(TAG, "TusinJSInterface: util --> " + util);
//        PrintUtil.resetPrint();
        util.printEnableMark(true);//开启黑标

//        scanDevice = new ScanDevice();
//        SoundUtil.initSoundPool(activity);
//        util.printEnableMark(true);
        util.setUnwindPaperLen(60);//设置回纸距离(回纸距离默认60)
    }

    // 打印相关
    @JavascriptInterface
    public void resetPrinter() {
        Log.e(TAG, "resetPrinter: test reset begin" );
        PrintUtil.resetPrint();//重置打印机接口
//        PrintUtil.removePrintListener(TusinJSInterface.this);
//        PrintUtil.printEnableMark(true);
//        PrintUtil.setPrintEventListener(TusinJSInterface.this);
        Log.e(TAG, "resetPrinter: test reset end" );
//        util.printEnableMark(true);
        /*PrintUtil.printEnableMark(true);
        PrintUtil.setUnwindPaperLen(60);*/
    }

    // 设置参数相关
    @JavascriptInterface
    public void setBlackLabel() {
        PrintUtil.printEnableMark(true);
    }

    @JavascriptInterface
    public void onPrintEvent(String callback) {
        Log.e(TAG, "onPrintEvent: " + callback);

        printCallbackFuncName = callback;

        mActivity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                util = PrintUtil.getInstance(mWebView.getContext());
                PrintUtil.removePrintListener(TusinJSInterface.this);
                PrintUtil.printEnableMark(true);
                PrintUtil.setPrintEventListener(TusinJSInterface.this);
//                util.printEnableMark(true);
//                util.setPrintEventListener (TusinJSInterface.this);//设置打印监听
            }
        });
    }

    @JavascriptInterface
    public void offPrintEvent() {
        Log.e(TAG, "offPrintEvent: ");
        util = PrintUtil.getInstance(mWebView.getContext());
        PrintUtil.removePrintListener(this);
//        util.removePrintListener(this);//移除打印监听
    }

    @Override
    public void onPrintCallback(int state) {//打印的回调方法
        if (printCallbackFuncName == null || printCallbackFuncName.isEmpty()) {
            printCallbackFuncName = "printStatusCallback";
        }
        mWebView.loadUrl("javascript:" + printCallbackFuncName + "('" + state + "')");
    }

    @Override
    public void onVersion(String s) {
        Log.e(TAG, "onVersion: " + s);
    }

    @JavascriptInterface
    public void printBlankLabel() {
        /*PrintUtil.printEnableMark(true);
        PrintUtil.setUnwindPaperLen(0);*/
//        util.printEnableMark(true);
        PrintUtil.printLine(1);
        util.printGoToNextMark();
    }

    @JavascriptInterface
    public void printLabel(String param) {
        try {
//            util.printEnableMark(true);
//            PrintUtil.setUnwindPaperLen(60);
            JSONObject jsonObject = new JSONObject(param);
            /*String traceNo = jsonObject.getString("traceNo");
            String billNo = jsonObject.getString("billNo");
            String qrContent = jsonObject.getString("url");
            PrintUtil.printQR(3, 300, qrContent);
            PrintUtil.printText(3, 5, false, false, billNo + "\r\n");
            PrintUtil.printText(3, 5, false, false, traceNo + "\r\n");*/
//             Bitmap bmp = QRCodeUtil.createLabelImage(qrContent, billNo, traceNo);
            // BitmapUtils.compressPic (bmp);
            Bitmap bitmap2 = BitmapFactory.decodeResource(this.mActivity.getResources(), R.drawable.picturetest); //R.drawable.test1);
            bitmap2 = BitmapUtils.compressPic(bitmap2, 384, 208, 80);
            PrintUtil.printBitmap(bitmap2);
            util.printGoToNextMark();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

}