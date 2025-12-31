package com.lckj.browser.jsinterface;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.widget.Toast;

import com.example.lc_print_sdk.PrintUtil;
import com.lckj.browser.utils.BitmapUtils;

import org.json.JSONException;
import org.json.JSONObject;


public class LcPrinterJSInterface extends BaseJSInterface implements PrintUtil.PrinterBinderListener {


    private static final String TAG="LcPrinterJSInterface";

    PrintUtil util;

    public LcPrinterJSInterface(Activity activity, WebView wb) {
        super (activity, wb);

    }


    @JavascriptInterface
    public void js_initPrinter() {
        Log.e (TAG, "initPrinter: ");
        JSONObject data=new JSONObject ();

        util=PrintUtil.getInstance (mWebView.getContext ());
        Toast.makeText (mActivity, "初始化", Toast.LENGTH_SHORT).show ();
        util.setPrintEventListener (this);//设置打印监听

        //TODO:2024-5-17 --> 测试子线程设置打印监听
        mActivity.runOnUiThread (new Runnable () {
            @Override
            public void run() {
                PrintUtil.removePrintListener(LcPrinterJSInterface.this);//移除打印监听
                PrintUtil.setPrintEventListener (LcPrinterJSInterface.this);//设置打印监听
                PrintUtil.printEnableMark(true);
            }
        });
        //TODO:END
    }

    //TODO:2024-05-17
    @JavascriptInterface
    public void js_printBlankLabel() {

    }
    //TODO:END

    @JavascriptInterface
    public void js_removePrinter() {
        Log.e (TAG, "removePrinter: ");
        JSONObject data=new JSONObject ();

        util=PrintUtil.getInstance (mWebView.getContext ());
        //Toast.makeText (mActivity, "", Toast.LENGTH_SHORT).show ();
        util.removePrintListener (this);//设置打印监听
    }

    @JavascriptInterface
    public void js_closePrinter() {

        util.close ();

    }


    @JavascriptInterface
    public void js_printFontSize(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            Integer fontSize=jsonObject.getInt ("fontSize");
            Log.e (TAG, "setFontSize: " + fontSize);
            util.printFontSize (fontSize);
        } catch (JSONException e) {
            e.printStackTrace ();
        }
    }

    @JavascriptInterface
    public void js_getFontSize() {

        int fontSize=util.getFontSize ();

        mActivity.runOnUiThread (new Runnable () {
            @Override
            public void run() {

                mWebView.loadUrl ("javascript:getFontSize('" + fontSize + "')");
            }
        });

    }

    @JavascriptInterface
    public void js_setTextBold(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            boolean bold=jsonObject.getBoolean ("fontBold");
            Log.e (TAG, "setTextBold: " + bold);
            util.printTextBold (bold);
        } catch (JSONException e) {
            e.printStackTrace ();
        }
    }

    @JavascriptInterface
    public void js_isFontBold() {

        boolean fontBold=util.isFontBold ();

        mActivity.runOnUiThread (new Runnable () {
            @Override
            public void run() {
                mWebView.loadUrl ("javascript:isFontBold('" + fontBold + "')");
            }
        });

    }

    @JavascriptInterface
    public void js_setLineSpacing(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            int lineSpacing=jsonObject.getInt ("lineSpacing");
            Log.e (TAG, "setLineSpacing: " + lineSpacing);
            util.setPrintLineSpacing ((float) lineSpacing);
        } catch (JSONException e) {
            e.printStackTrace ();
        }
    }

    @JavascriptInterface
    public void js_getLineSpacing() {

        float lineSpacing=util.getPrintLineSpacing ();

        mActivity.runOnUiThread (new Runnable () {
            @Override
            public void run() {
                mWebView.loadUrl ("javascript:getLineSpacing('" + lineSpacing + "')");
            }
        });

    }

    @JavascriptInterface
    public void js_getsupportprint() {

        int supportprint=util.getSupportPrint ();

        mActivity.runOnUiThread (new Runnable () {
            @Override
            public void run() {
                mWebView.loadUrl ("javascript:getsupportprint('" + supportprint + "')");
            }
        });

    }

    @JavascriptInterface
    public void js_setUnderLine(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            boolean enable=jsonObject.getBoolean ("enable");
            Log.e (TAG, "setUnderLine: " + enable);
            util.setUnderLine (enable);
        } catch (JSONException e) {
            e.printStackTrace ();
        }
    }

    @JavascriptInterface
    public void js_isUnderLine() {

        boolean enable=util.isUnderLine ();

        mActivity.runOnUiThread (new Runnable () {
            @Override
            public void run() {
                mWebView.loadUrl ("javascript:isUnderLine('" + enable + "')");
            }
        });

    }

    @JavascriptInterface
    public void js_printConcentration(String param) {//Android底层默认的浓度是3，映射5-8，最大浓度10，映射36-39
        try {
            JSONObject jsonObject=new JSONObject (param);
            Integer density=jsonObject.getInt ("density");
            Log.e (TAG, "setConcentration: " + density);
            util.printConcentration (density);

        } catch (JSONException e) {
            e.printStackTrace ();
        }
    }


    @JavascriptInterface
    public void js_getVersion(String param) {

        Log.e (TAG, "getVersion");
        String version=util.getVersion ();

        mActivity.runOnUiThread (new Runnable () {
            @Override
            public void run() {
                mWebView.loadUrl ("javascript:onVersion('" + version + "')");
            }
        });


    }


    @JavascriptInterface
    public void js_printEnableMark(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            boolean enable=jsonObject.getBoolean ("enable");
            util.printEnableMark (enable);
        } catch (JSONException e) {
            e.printStackTrace ();
        }
    }


    @JavascriptInterface
    public void js_isBlackLabel() {

        boolean blackLabel=util.isBlackLabel ();

        mActivity.runOnUiThread (new Runnable () {
            @Override
            public void run() {
                mWebView.loadUrl ("javascript:isBlackLabel('" + blackLabel + "')");
            }
        });

    }

    @JavascriptInterface
    public void js_printGoToNextMark() {

        util.printGoToNextMark ();

    }

    @JavascriptInterface
    public void js_printGoToNextMark1(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            Integer distance=jsonObject.getInt ("distance");
            util.printGoToNextMark (distance);
        } catch (JSONException e) {
            e.printStackTrace ();
        }
    }

    @JavascriptInterface
    public void js_resetPrint() {

        Log.e (TAG, "resetPrint: ");
        util.resetPrint ();

    }

    @JavascriptInterface
    public void js_printLine(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            Integer line_length=jsonObject.getInt ("line");
            Log.e (TAG, "printLine: " + line_length);
            util.printLine (line_length);
        } catch (JSONException e) {
            e.printStackTrace ();
        }
    }


    @JavascriptInterface
    public void js_printText(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            String text=jsonObject.getString ("text");
            Log.e (TAG, " js_printText " + text);
            util.printText (text);
        } catch (JSONException e) {
            e.printStackTrace ();
        }
    }

    @JavascriptInterface
    public void js_printText1(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            int offset=jsonObject.getInt ("offset");//设置对齐方式
            int fontSize=jsonObject.getInt ("fontSize");
            boolean isBold=jsonObject.getBoolean ("isBold");
            boolean isUnderLine=jsonObject.getBoolean ("isUnderLine");
            String text=jsonObject.getString ("text");
            Log.e (TAG, " js_printText " + text);
            util.printText(offset, fontSize, isBold, isUnderLine, text);
        } catch (JSONException e) {
            e.printStackTrace ();
        }
    }


    /**
     * 打印二维码
     *
     * @param
     */
    @JavascriptInterface
    public void js_printQR(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            String text=jsonObject.getString ("text");
            util.printQR (text);
        } catch (JSONException e) {
            e.printStackTrace ();
        }
    }

    @JavascriptInterface
    public void js_printQR1(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            int offset=jsonObject.getInt ("offset");
            int height=jsonObject.getInt ("height");
            String text=jsonObject.getString ("text");
            util.printQR (offset, height, text);
        } catch (JSONException e) {
            e.printStackTrace ();
        }
    }

    /**
     * 打印条码
     */
    @JavascriptInterface
    public void js_printBarcode(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            String text=jsonObject.getString ("text");
            Integer height=jsonObject.getInt ("height");
            Integer barcodetype=jsonObject.getInt ("barcodetype");
            util.printBarcode (height, text, barcodetype);
        } catch (JSONException e) {
            e.printStackTrace ();
        }
    }

    @JavascriptInterface
    public void js_printBarcode1(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            Integer offset=jsonObject.getInt ("offset");
            String text=jsonObject.getString ("text");
            Integer height=jsonObject.getInt ("height");
            Integer barcodetype=jsonObject.getInt ("barcodetype");
            Integer hriPosition=jsonObject.getInt ("hriPosition");
            util.printBarcode (offset, height, text, barcodetype, hriPosition);
        } catch (JSONException e) {
            e.printStackTrace ();
        }
    }


    /**
     * 打印图片
     */
    @JavascriptInterface
    public void js_printBitmap(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            String base64=jsonObject.getString ("base64");
            byte[] decodedString=Base64.decode (base64.trim (), Base64.DEFAULT);
            Bitmap bitmap=BitmapFactory.decodeByteArray (decodedString, 0, decodedString.length);
            BitmapUtils.compressPic (bitmap);
            util.printBitmap (bitmap);
        } catch (JSONException e) {
            e.printStackTrace ();
        }
    }

    @JavascriptInterface
    public void js_printBitmap1(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            int offset=jsonObject.getInt ("offset");//设置对齐方式
            String base64=jsonObject.getString ("base64");
            /*int width=jsonObject.getInt ("width");//设置宽
            int height=jsonObject.getInt ("height");//设置高*/
            byte[] decodedString=Base64.decode (base64.trim (), Base64.DEFAULT);
            Bitmap bitmap=BitmapFactory.decodeByteArray (decodedString, 0, decodedString.length);
            /*Bitmap bitmap1 = BitmapUtils.compressPic(bitmap,width,height,80);
            Log.d("aa", "js_printBitmap1: width"+width+",height="+height);
            util.printBitmap (offset, bitmap1);*/
            BitmapUtils.compressPic (bitmap);
            util.printBitmap (offset, bitmap);
        } catch (JSONException e) {
            e.printStackTrace ();
        }
    }

    @JavascriptInterface
    public void js_setFeedPaperSpace(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            int space=jsonObject.getInt ("space");
            Log.e (TAG, "setFeedPaperSpace: " + space);
            util.setFeedPaperSpace (space);
        } catch (JSONException e) {
            e.printStackTrace ();
        }
    }

    @JavascriptInterface
    public void js_getFeedPaperSpace() {

        Log.e (TAG, "getFeedPaperSpace");
        int space=util.getFeedPaperSpace ();

        mActivity.runOnUiThread (new Runnable () {
            @Override
            public void run() {
                mWebView.loadUrl ("javascript:getFeedPaperSpace('" + space + "')");
            }
        });

    }

    @JavascriptInterface
    public void js_setUnwindPaperLen(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            int length=jsonObject.getInt ("length");
            Log.e (TAG, "setUnwindPaperLen: " + length);
            util.setUnwindPaperLen (length);
        } catch (JSONException e) {
            e.printStackTrace ();
        }
    }


    @JavascriptInterface
    public void js_getUnwindPaperLen() {

        Log.e (TAG, "js_getUnwindPaperLen");
        int length=util.getUnwindPaperLen ();

        mActivity.runOnUiThread (new Runnable () {
            @Override
            public void run() {
                mWebView.loadUrl ("javascript:getUnwindPaperLen('" + length + "')");
            }
        });

    }

    @JavascriptInterface
    public void js_start() {

        util.start ();

    }

    @JavascriptInterface
    public void js_setReverse(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            boolean reverse=jsonObject.getBoolean ("reverse");
            Log.e (TAG, "setReverse: " + reverse);
            util.setReverse (reverse);
        } catch (JSONException e) {
            e.printStackTrace ();
        }
    }

    @JavascriptInterface
    public void js_isReverse() {

        Log.e (TAG, "js_isReverse");
        boolean reverse=util.isReverse ();

        mActivity.runOnUiThread (new Runnable () {
            @Override
            public void run() {

                mWebView.loadUrl ("javascript:isReverse('" + reverse + "')");
            }
        });

    }


    @Override
    public void onPrintCallback(int state) {//打印成功的回调中
        mWebView.loadUrl ("javascript:onPrintStatus('" + state + "')");
    }

    @Override
    public void onVersion(String s) {
        mWebView.loadUrl ("javascript:onVersion('" + s + "')");
    }

    @JavascriptInterface
    public void js_screenshot() {//截屏打印,打印截屏到的屏幕内容,并打印出来

        View view=mActivity.getWindow ().getDecorView ();
        Bitmap bitmap=Bitmap.createBitmap (view.getWidth (), view.getHeight (), Bitmap.Config.ARGB_8888);
        Canvas canvas=new Canvas (bitmap);
        view.draw (canvas);
        Bitmap bitmap1=BitmapUtils.compressPic (bitmap);
        util.printBitmap (bitmap1);
        util.printGoToNextMark ();

    }
}
