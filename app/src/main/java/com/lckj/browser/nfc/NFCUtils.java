package com.lckj.browser.nfc;

import android.content.Context;
import android.nfc.NfcAdapter;
import android.nfc.NfcManager;

/**
 * Created by WenXiong
 * on 2021/4/25
 */
public class NFCUtils {

    /**
     * 判断NFC模块是否开启
     * @param context
     * @return 0：未开启；1：已开启；-1：找不到NFC模块；-2：方法参数错误
     */
    public static int hasNFC(Context context) {
        int iRet = 0;
        if (context == null)
            return -2;//参数错误
        NfcManager manager = (NfcManager) context.getSystemService(Context.NFC_SERVICE);
        NfcAdapter adapter = manager.getDefaultAdapter();
        if(adapter == null){
            iRet = -1;//模块不存在
        }else if (adapter != null && adapter.isEnabled()) {
            // NFC存在，已开启
            iRet = 1;
        }
        return iRet;
    }

}