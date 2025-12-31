package com.lckj.browser.jsinterface;

import android.app.Activity;
import android.device.SystemManager;
import android.os.Build;
import android.util.JsonReader;
import android.util.Log;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;

import com.lckj.browser.utils.DateUtil;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Method;
import java.text.ParseException;
import java.util.Calendar;
import java.util.Date;

public class DeviceManagerJSInterface extends BaseJSInterface {

    private final String TAG = DeviceManagerJSInterface.class.getSimpleName();
    private SystemManager systemManager = null;

    public DeviceManagerJSInterface(Activity activity, WebView wb) {
        super(activity, wb);
        systemManager = new SystemManager();
    }

    /**
     * 获取HOME键状态
     *
     * @return
     */
    @JavascriptInterface
    public boolean js_GetHomeKeyStatus() {
        return systemManager.getForbiddenHome();
    }

    /**
     * 获取返回键状态
     *
     * @return
     */
    @JavascriptInterface
    public boolean js_GetBackKeyStatus() {
        return systemManager.getForbiddenBack();
    }

    /**
     * 获取回车键状态
     *
     * @return
     */
    @JavascriptInterface
    public boolean js_GetEnterKeyStatus() {
        return systemManager.getForbiddenEnter();
    }

    /**
     * 获取近期任务列表键状态
     *
     * @return
     */
    @JavascriptInterface
    public boolean js_GetRecentListKeyStatus() {
        return systemManager.getHideRecentApps();
    }

    /**
     * 获取下拉通知栏状态
     *
     * @return
     */
    @JavascriptInterface
    public boolean js_GetSlideBarStatus() {
        return systemManager.getHideSlideStatusBar();
    }

    /**
     * 禁用/启用Home键
     *
     * @param param json数据，disable=true：禁用, false：启用
     */
    @JavascriptInterface
    public void js_setForbiddenHome(String param) {
        try {
            JSONObject jsonObject = new JSONObject(param);
            boolean enable = jsonObject.getBoolean("disable");
            systemManager.setForbiddenHome(enable);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    /**
     * 禁用/启用返回键
     *
     * @param param json数据，disable=true：禁用, false：启用
     */
    @JavascriptInterface
    public void js_setForbiddenBack(String param) {
        try {
            JSONObject jsonObject = new JSONObject(param);
            boolean disable = jsonObject.getBoolean("disable");
            systemManager.setForbiddenBack(disable);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    /**
     * 禁用/启用Enter键
     *
     * @param param json数据，disable=true：禁用, false：启用
     */
    @JavascriptInterface
    public void js_setForbiddenEnter(String param) {
        try {
            JSONObject jsonObject = new JSONObject(param);
            boolean disable = jsonObject.getBoolean("disable");
            systemManager.setForbiddenEnter(disable);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    /**
     * 禁用/启用下拉通知栏
     *
     * @param param json数据，disable=true：禁用, false：启用
     */
    @JavascriptInterface
    public void js_setHideSlideStatusBar(String param) {
        try {
            JSONObject jsonObject = new JSONObject(param);
            boolean disable = jsonObject.getBoolean("disable");
            systemManager.setHideSlideStatusBar(disable);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    /**
     * 禁用/启用近期任务列表键
     *
     * @param param json数据，disable=true：禁用, false：启用
     */
    @JavascriptInterface
    public void js_setHideRecentApps(String param) {
        try {
            JSONObject jsonObject = new JSONObject(param);
            boolean disable = jsonObject.getBoolean("disable");
            systemManager.setHideRecentApps(disable);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    /**
     * 禁用/启用NFC
     *
     * @param param json数据，disable=true：禁用, false：启用
     */
    @JavascriptInterface
    public void js_setSelectNfc(String param) {
        try {
            JSONObject jsonObject = new JSONObject(param);
            boolean disable = jsonObject.getBoolean("disable");
            systemManager.setSelecteNfc(disable);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    /**
     * 设置系统时间
     *
     * @param param json数据，dateTime字段。格式：yyyy-MM-dd HH:mm:ss
     *              例:2021-06-05 12:25:48
     */
    @JavascriptInterface
    public boolean js_setSysTime(String param) {
        try {
            JSONObject jsonObject = new JSONObject(param);
            String strDateTime = jsonObject.getString("dateTime");
            if (strDateTime == null || strDateTime.length() == 0) {
                return false;
            }
            Date dtTime = DateUtil.stringToDate(strDateTime, "yyyy-MM-dd HH:mm:ss");
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(dtTime);
            systemManager.setSysTime(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1, calendar.get(Calendar.DAY_OF_MONTH), dtTime.getHours(), dtTime.getMinutes(), dtTime.getSeconds());
            return true;
        } catch (ParseException pex) {
            Log.e("Parse date error", pex.getLocalizedMessage());
            return false;
        } catch (JSONException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 获取设备SN
     *
     * @return
     */
    @JavascriptInterface
    public String js_getDeviceId() {
        String strSerial = "";
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) { // 9.0 +
                strSerial = Build.getSerial();
            } else if (Build.VERSION.SDK_INT > Build.VERSION_CODES.N) { // 8.0 +
                strSerial = Build.SERIAL;
            } else { // 8.0 -
                Class c = Class.forName("android.os.SystemProperties");
                Method get = c.getMethod("get", String.class);
                strSerial = (String) get.invoke(c, "ro.serialno");
            }
        } catch (Exception e) {
            e.printStackTrace();
            Log.e(TAG, "Error getting serial number");
        }
        return strSerial;
    }
}
