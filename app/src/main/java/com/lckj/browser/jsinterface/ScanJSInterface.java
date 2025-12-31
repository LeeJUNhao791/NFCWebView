package com.lckj.browser.jsinterface;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.device.ScanDevice;
import android.util.Log;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;

import com.lckj.browser.utils.SoundUtil;

import org.json.JSONObject;


public class ScanJSInterface extends BaseJSInterface {

    private final String TAG = ScanJSInterface.class.getSimpleName();
    private ScanDevice scanDevice;
    private final String SCAN_ACTION = "scan.rcv.message";//广播名
    String jsBarcode;

    public ScanJSInterface(Activity activity, WebView wb) {
        super(activity, wb);
        scanDevice = new ScanDevice();
        SoundUtil.initSoundPool(activity);
    }


    private BroadcastReceiver mScanReceiver = new BroadcastReceiver() {//广播接收数据

        @Override
        public void onReceive(Context context, Intent intent) {

            Log.e("TAG", "onReceive: " + intent.getAction());
            String action = intent.getAction();
            if (action.equals(SCAN_ACTION)) {
                byte[] barcode = intent.getByteArrayExtra("barocode");
                int barcodeLen = intent.getIntExtra("length", 0);
                byte temp = intent.getByteExtra("barcodeType", (byte) 0);
                byte[] aimId = intent.getByteArrayExtra("aimid");
                //try {
                    //String strBarcode = URLEncoder.encode(new String(barcode, 0, barcodeLen), "UTF-8");//UTF-8编码
                    String barcodeStr = new String(barcode, 0, barcodeLen);

                    //jsBarcode = "javascript:onBarcodeReceive('" + strBarcode + "')";
                    jsBarcode = "javascript:onBarcodeReceive('" + barcodeStr + "')";
                /**} catch (UnsupportedEncodingException e) {
                    e.printStackTrace();
                    jsBarcode = "javascript:onBarcodeReceive('')";
                }**/

                scanDevice.stopScan();//停止扫描
                SoundUtil.play();
                mWebView.post(() -> mWebView.evaluateJavascript(jsBarcode, value -> Log.e(TAG, value)));
            }
        }
    };

    public void registerScanReceiver() {
        IntentFilter filter = new IntentFilter();
        filter.addAction(SCAN_ACTION);
        mActivity.registerReceiver(mScanReceiver, filter);
    }

    public void unregisterScanReceiver() {
        mActivity.unregisterReceiver(mScanReceiver);
    }

    /**
     * 开启扫描头并设置为广播模式
     *
     * @return
     */
    @JavascriptInterface
    public boolean js_open() {
        scanDevice.openScan();
        scanDevice.setOutScanMode(0);
        return scanDevice.isScanOpened();
    }

    @JavascriptInterface
    public void js_start() {
        scanDevice.startScan();
    }

    @JavascriptInterface
    public void js_stop() {
        scanDevice.stopScan();
    }

    @JavascriptInterface
    public void js_startcontinue() {
        scanDevice.setScanLaserMode(4);
    }

    @JavascriptInterface
    public void js_stopcontinue() {
        scanDevice.setScanLaserMode(8);
    }

    /**
     * 关闭扫描头
     *
     * @return
     */
    @JavascriptInterface
    public void js_close() {
        scanDevice.closeScan();
    }

    /**
     * 设置持续模式
     *
     * @param param json数据。 mode=4：开启持续模式 8：停止持续模式
     * @return
     */
    @JavascriptInterface
    public boolean js_setScanLaserMode(String param) {
        try {
            JSONObject jsonObject = new JSONObject(param);
            int mode = jsonObject.getInt("mode");
            scanDevice.setScanLaserMode(mode);
            return true;
        } catch (Exception ex) {
            ex.printStackTrace();
            Log.e(TAG, ex.getMessage());
            return false;
        }
    }
}
