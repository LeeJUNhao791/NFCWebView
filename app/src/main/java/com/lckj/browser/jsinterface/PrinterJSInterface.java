package com.lckj.browser.jsinterface;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.util.Log;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.widget.Toast;


import com.example.print_sdk.PrintUtil;
import com.example.print_sdk.enums.ALIGN_MODE;
import com.example.print_sdk.enums.BARCODE_1D_TYPE;
import com.example.print_sdk.enums.MODE_ENLARGE;
import com.example.print_sdk.interfaces.OnPrintEventListener;
import com.google.zxing.BarcodeFormat;
import com.lckj.browser.App;
import com.lckj.browser.R;
import com.lckj.browser.utils.BitmapUtils;
import com.lckj.browser.utils.DateUtil;


import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.text.ParseException;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class PrinterJSInterface extends BaseJSInterface {
    public static int number=1000000001; // 初始化票据流水号 Initial bill serial number
    private static final String TAG=PrinterJSInterface.class.getName ();
    PrintUtil util;
    public String MARK_ENABLE="mark_enable";
    // 字体
    public String FONT_SIZE="font_size";
    // 是否加粗
    public String FONT_BOLD="font_bold";
    // 浓度 25 - 39
    public String FONT_LEVEl="font_level";
    // 退纸距离
    public String BACK_LENGTH="back_length";
    // 编码格式 1、2
    public String ENCODE="encode";
    // 语言
    public String LANGUAGE="language";
    // 对齐方式
    public String ALIGNMODE="align_mode";
    // 空格
    public String TAB_LENGTH="tab_length";
    // 转行
    public String LINE_LENGTH="line_length";
    //行间距
    public String LINE_SPACING="line_spacing";

    // 文本
    public String TITLE="title";
    public String CONTENT="content";

    public String LEFT_TEXT="left_text";
    public String CENTER_TEXT="center_text";
    public String RIGHT_TEXT="right_text";


    // 二维码
    public String QR_TEXT="qr_text";
    public String QR_HEIGHT="qr_height";
    public String QR_WIDTH="qr_width";

    // 条码
    public String BARCODE_TEXT="barcode_text";
    public String BARCODE_HEIGHT="barcode_height";
    public String BARCODE_WIDTH="barcode_width";

    // 图片
    public String IMG_BASE64="img_base64";
    private String barContent="12345678";

    public PrinterJSInterface(Activity activity, WebView wb) {
        super (activity, wb);


    }


    @JavascriptInterface
    public void js_initPrinter() {
        Log.e (TAG, "initPrinter: ");
        JSONObject data=new JSONObject ();
        try {
            util=PrintUtil.getInstance ();
            util.printEnableCertificate(true);//开启一票一控
            util.printAutoEnableMark(false);//是否开启自动走纸
            util.printLanguage(15);//语言设置
            util.printEncode(3);//编码设置
            util.setPrintDefLineSpacing();//恢复默认行间距
            Toast.makeText (mActivity, "初始化", Toast.LENGTH_SHORT).show ();
            util.setPrintEventListener (new OnPrintEventListener () {
                @Override
                public void onPrintStatus(int state) {
                    Log.e (TAG, "onPrintStatus: " + state);
                    number+=1; // 流水号自加1 Serial number plus 1

                    mWebView.loadUrl("javascript:onPrintStatus('" + state + "')");
                }

                @Override
                public void onVersion(String s) {
                    Log.e (TAG, "onVersion: " + s);

                    mWebView.loadUrl("javascript:onVersion('" + s + "')");
                }

                @Override
                public void onTemperature(String s) {
                    Log.e (TAG, "onTemperature: " + s);

                    mWebView.loadUrl("javascript:onTemperature('" + s + "')");
                }
            });
            util.printEnableCertificate (true);
        } catch (Exception e) {
            e.printStackTrace ();

        }

    }

    @JavascriptInterface
    public void js_closePrinter() {
        try {
            util.closeDev ();
        } catch (Exception e) {
            e.printStackTrace ();
        }
    }
    @JavascriptInterface
    public void js_printEnableCertificate(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            Boolean certificate=jsonObject.getBoolean ("CERTIFICATE");
            util.printEnableCertificate (certificate);
        } catch (Exception e) {
            e.printStackTrace ();
        }
    }

    @JavascriptInterface
    public void js_printFontSize(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            Integer fontSize=jsonObject.getInt ("FONT_SIZE");

            Log.e (TAG, "setFontSize: " + fontSize);
            if (fontSize == 0) {
                util.printFontSize (MODE_ENLARGE.NORMAL);
            } else if (fontSize == 1) {
                util.printFontSize (MODE_ENLARGE.HEIGHT_DOUBLE);
            } else if (fontSize == 2) {
                util.printFontSize (MODE_ENLARGE.HEIGHT_WIDTH_DOUBLE);
            }
        } catch (Exception e) {
            e.printStackTrace ();
        }
    }

    @JavascriptInterface
    public void js_setTextBold(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            boolean bold=jsonObject.getBoolean ("FONT_BOLD");

            Log.e (TAG, "setTextBold: " + bold);
            util.printTextBold (bold);
        } catch (Exception e) {
            e.printStackTrace ();
        }
    }

    @JavascriptInterface
    public void js_setLineSpacing(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            int lineSpacing=jsonObject.getInt ("LINE_SPACING");

            Log.e (TAG, "setLineSpacing: " + lineSpacing);
            util.setPrintLineSpacing ((byte) lineSpacing);
        } catch (Exception e) {
            e.printStackTrace ();
        }
    }

    @JavascriptInterface
    public void js_printConcentration(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            Integer level=jsonObject.getInt ("FONT_LEVEl");

            Log.e (TAG, "setConcentration: " + level);
            util.printConcentration (level);
        } catch (Exception e) {
            e.printStackTrace ();
        }
    }

    @JavascriptInterface
    public void js_setBackPaper(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            Integer length=jsonObject.getInt ("BACK_LENGTH");

            Log.e (TAG, "setBackPaper: " + length);
            util.printBackPaper (length);
        } catch (Exception e) {
            e.printStackTrace ();
        }
    }

    @JavascriptInterface
    public void js_getVersion(String param) {
        try {
            Log.e (TAG, "getVersion");
            util.getVersion ();
        } catch (Exception e) {
            e.printStackTrace ();
        }
    }

    @JavascriptInterface
    public void js_getTemperature(String param) {
        try {
            Log.e (TAG, "getTemperature");
            util.getTemperature ();
        } catch (Exception e) {
            e.printStackTrace ();
        }
    }

    @JavascriptInterface
    public void js_printLanguage(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            Integer language=jsonObject.getInt ("LANGUAGE");

            Log.e (TAG, "setLanguage: " + language);
            util.printLanguage (language);
        } catch (Exception e) {
            e.printStackTrace ();
        }
    }


    @JavascriptInterface
    public void js_printEncode(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            Integer encode=jsonObject.getInt ("ENCODE");

            Log.e (TAG, "setEncode: " + encode);
            if (encode == 1) {
                util.printEncode (2);
            } else if (encode == 2) {
                util.printEncode (3);
            }
        } catch (Exception e) {
            e.printStackTrace ();
        }
    }

    @JavascriptInterface
    public void js_printEnableMark(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            boolean enable=jsonObject.getBoolean ("MARK_ENABLE");

            util.printEnableMark (enable);
        } catch (Exception e) {
            e.printStackTrace ();
        }
    }

    @JavascriptInterface
    public void js_printGoToNextMark() {
        try {
            util.printGoToNextMark ();
        } catch (Exception e) {
            e.printStackTrace ();
        }
    }

    @JavascriptInterface
    public void js_printAlignment(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            Integer mode=jsonObject.getInt ("ALIGNMODE");

            Log.e (TAG, "printAlignment: " + mode);
            if (mode == ALIGN_MODE.ALIGN_LEFT.Get ()) {
                util.printAlignment (ALIGN_MODE.ALIGN_LEFT);
            } else if (mode == ALIGN_MODE.ALIGN_CENTER.Get ()) {
                util.printAlignment (ALIGN_MODE.ALIGN_CENTER);
            } else if (mode == ALIGN_MODE.ALIGN_RIGHT.Get ()) {
                util.printAlignment (ALIGN_MODE.ALIGN_RIGHT);
            }

        } catch (Exception e) {
            e.printStackTrace ();
        }
    }

    @JavascriptInterface
    public void js_printState() {
        try {
            util.printState ();
            Thread.sleep (100);
        } catch (Exception e) {
            e.printStackTrace ();
        }
    }

    @JavascriptInterface
    public void js_printStartNumber() {
        try {
            Log.e (TAG, "printStartNumber: ");
            util.printStartNumber (number);
        } catch (Exception e) {
            e.printStackTrace ();
        }
    }

    @JavascriptInterface
    public void js_printEndNumber() {
        try {
            Log.e (TAG, "printEndNumber: ");
            util.printEndNumber ();
        } catch (Exception e) {
            e.printStackTrace ();
        }
    }

    @JavascriptInterface
    public void js_printFeatureList() {
        try {
            Log.e (TAG, "printFeatureList: ");
            util.printFeatureList ();
        } catch (Exception e) {
            e.printStackTrace ();
        }
    }

    @JavascriptInterface
    public void js_resetPrint() {
        try {
            Log.e (TAG, "resetPrint: ");
            util.resetPrint ();
        } catch (Exception e) {
            e.printStackTrace ();
        }
    }

    @JavascriptInterface
    public void js_printTabSpace(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            Integer tabLength=jsonObject.getInt ("TAB_LENGTH");

            Log.e (TAG, "printTabSpace: " + tabLength);
            util.printTabSpace (tabLength);
        } catch (Exception e) {
            e.printStackTrace ();
        }
    }


    @JavascriptInterface
    public void js_printLine(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            Integer line_length=jsonObject.getInt ("LINE_LENGTH");
            Log.e (TAG, "printLine: " + line_length);
            util.printLine (line_length);
        } catch (Exception e) {
            e.printStackTrace ();
        }
    }

    @JavascriptInterface
    public void js_printLine() {
        try {
            util.printLine ();
        } catch (Exception e) {
            e.printStackTrace ();
        }
    }

    @JavascriptInterface
    public void js_printDashLine() {
        try {
            Log.e (TAG, "printDashLine: ");
            util.printDashLine ();
        } catch (Exception e) {
            e.printStackTrace ();
        }
    }

    @JavascriptInterface
    public void js_printText(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            String strDateTime=jsonObject.getString ("DATATEXT");
            Log.e (TAG, " strDateTime " + strDateTime);
            util.printText (strDateTime);
        } catch (Exception e) {
            e.printStackTrace ();
        }
    }

    @JavascriptInterface
    public void js_printTwoColumn(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            String title=jsonObject.getString ("TITLE");
            String content=jsonObject.getString ("CONTENT");

            Log.e (TAG, "title: " + title + " content " + content);
            util.printTwoColumn (title, content);
        } catch (Exception e) {
            e.printStackTrace ();
        }
    }


    @JavascriptInterface
    public void js_printThreeColumn(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            String left_text=jsonObject.getString ("LEFT_TEXT");
            String center_text=jsonObject.getString ("CENTER_TEXT");
            String right_text=jsonObject.getString ("RIGHT_TEXT");

            Log.e (TAG, "left_text: " + left_text + " center_text " + center_text + " right_text " + right_text);
            util.printThreeColumn (left_text, center_text, right_text);
        } catch (Exception e) {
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
            String text=jsonObject.getString ("QR_TEXT");
            Integer height=jsonObject.getInt ("QR_HEIGHT");
            Integer width=jsonObject.getInt ("QR_WIDTH");
            Log.e (TAG, "printQR: ");
            String s_gbk=new String (text.getBytes (), "utf-8");
            Bitmap bitmap=BitmapUtils.encode2dAsBitmap (s_gbk, width, height, 2);
            bitmap=BitmapUtils.compressPic (bitmap, width, height, 100);
            Log.e (TAG, "QR text: " + text + " height " + height + " width " + width);
            util.printBitmap2 (bitmap);
        } catch (IOException | JSONException e) {
            e.printStackTrace ();
        }
    }

    /**
     * 打印二维码
     *
     * @param
     */
    @JavascriptInterface
    public void js_printQR2(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            Integer pix=jsonObject.getInt ("QR_PIX");
            Integer unit=jsonObject.getInt ("QR_UNIT");
            Integer level=jsonObject.getInt ("QR_LEVEL");
            Integer align=jsonObject.getInt ("QR_ALIGN");
            String text=jsonObject.getString ("QR_TEXT");
            String s_gbk=new String (text.getBytes (), "utf-8");
            if (align==0){
                util.printQR2 (pix, unit, level,ALIGN_MODE.ALIGN_LEFT , s_gbk);
            }else if (align==2){
                util.printQR2 (pix, unit, level,ALIGN_MODE.ALIGN_RIGHT , s_gbk);

            }else {
                util.printQR2 (pix, unit, level,ALIGN_MODE.ALIGN_CENTER , s_gbk);
            }


        } catch (IOException | JSONException e) {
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
            String text=jsonObject.getString ("BARCODE_TEXT");
            Integer height=jsonObject.getInt ("QR_HEIGHT");
            Integer width=jsonObject.getInt ("QR_WIDTH");
            Log.e (TAG, "printBarcode: ");

            Log.e (TAG, "Barcode left_text: " + text + " center_text " + height + " right_text " + width);
            util.printBarcode (text, height, width);
        } catch (Exception e) {
            e.printStackTrace ();
        }
    }

    /**
     * 去掉条码文本
     */
    @JavascriptInterface
    public void js_printNoBarcodeText() {
        try {
            Log.e (TAG, "printBarcode: ");
            util.printNoBarcodeText ();
        } catch (Exception e) {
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
            String base64=jsonObject.getString ("IMG_BASE64");

            byte[] decodedString=Base64.decode (base64.trim (), Base64.DEFAULT);
            Bitmap bitmap=BitmapFactory.decodeByteArray (decodedString, 0, decodedString.length);
            BitmapUtils.compressPic (bitmap);
            util.printBitmap2 (bitmap);
        } catch (Exception e) {
            e.printStackTrace ();
        }
    }



    /**
     * 左边距 Param:0-384
     *
     * @param param
     */
    @JavascriptInterface
    public void js_printMarginLeft(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            Integer marginleft=jsonObject.getInt ("MARGINLEFT");

            Log.e (TAG, "marginleft: " + marginleft);
            util.printMarginLeft (marginleft);
        } catch (Exception e) {
            e.printStackTrace ();
        }
    }

    /**
     * 标题文本
     * printLargeText
     */
    @JavascriptInterface
    public void js_printLargeText(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            String text=jsonObject.getString ("TITLE_TEXT");

            Log.e (TAG, "marginleft: " + text);
            util.printLargeText (text);
        } catch (Exception e) {
            e.printStackTrace ();
        }
    }

    /**
     * setEncoding
     * 设置打印机编码格式
     */
    @JavascriptInterface
    public void js_setEncoding(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            String text=jsonObject.getString ("ENCODING");

            Log.e (TAG, "ENCODING: " + text);
            util.setEncoding (text);
        } catch (Exception e) {
            e.printStackTrace ();
        }
    }

    /**
     * printThicken
     * 是否开启加浓模式
     */
    @JavascriptInterface
    public void js_printThicken(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            Boolean thicken=jsonObject.getBoolean ("Thicken");

            Log.e (TAG, "thicken: " + thicken);
            util.printThicken (thicken);
        } catch (Exception e) {
            e.printStackTrace ();
        }
    }

    /**
     * printAutoEnableMark
     * 是否开启自动走纸
     */
    @JavascriptInterface
    public void js_printAutoEnableMark(String param) {
        try {
            JSONObject jsonObject=new JSONObject (param);
            Boolean autoEnableMark=jsonObject.getBoolean ("AutoEnableMark");

            Log.e (TAG, "autoEnableMark: " + autoEnableMark);
            util.printAutoEnableMark (autoEnableMark);
        } catch (Exception e) {
            e.printStackTrace ();
        }
    }

    /**
     * setPrintDefLineSpacing
     * 恢复默认行间距
     */
    @JavascriptInterface
    public void js_setPrintDefLineSpacing(String param) {
        util.setPrintDefLineSpacing ();

    }

}
