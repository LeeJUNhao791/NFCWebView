package com.lckj.browser.jsinterface;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.device.ScanDevice;
import android.graphics.Bitmap;
import android.provider.MediaStore;
import android.util.Log;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.widget.Toast;

import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
import com.lckj.browser.act.QrCodeActivity;
import com.lckj.browser.utils.BitmapUtils;
import com.lckj.browser.utils.SoundUtil;

import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

import static android.app.Activity.RESULT_OK;
import static com.lckj.browser.Constants.CAMERA_REQUEST_CODE;

public class ZxingJSInterface extends BaseJSInterface {

    private final String TAG = ZxingJSInterface.class.getSimpleName();


    public ZxingJSInterface(Activity activity, WebView wb) {
        super(activity, wb);


    }

    @JavascriptInterface
    public void js_test() {
        Toast.makeText (mActivity, "js_test", Toast.LENGTH_SHORT).show ();

        Log.d (TAG, "js_test: ");

        new IntentIntegrator (mActivity)
                .setDesiredBarcodeFormats(IntentIntegrator.ALL_CODE_TYPES)// 扫码的类型,可选：一维码，二维码，一/二维码
                //.setPrompt("请对准二维码")// 设置提示语
                .setCameraId(0)// 选择摄像头,可使用前置或者后置
                .setBeepEnabled(true)// 是否开启声音,扫完码之后会"哔"的一声
                .setCaptureActivity(QrCodeActivity.class)//自定义扫码界面
                .initiateScan();// 初始化扫码

    }

    public  void activityResult(int requestCode, int resultCode, Intent data){
        //扫码结果
        IntentResult intentResult = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (intentResult != null) {
            if (intentResult.getContents() == null) {
                //扫码失败
            } else {
                String result = intentResult.getContents();//返回值
                Toast.makeText (mActivity, "扫描结果"+result, Toast.LENGTH_LONG).show ();
                //返回JS显示

               String jsResult="javascript:onQrResult('" + result + "')";
                mWebView.post(() -> mWebView.evaluateJavascript(jsResult, value -> Log.e(TAG, value)));


            }
        }

    }


}
