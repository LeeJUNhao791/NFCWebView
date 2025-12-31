package com.lckj.browser;

/**
 * 常量数据
 */
public class Constants {

    /**
     * 首页地址
     */
    public final static String HOMEPAGE_URL = "HOMEPAGE_URL";

    /**
     *  ID显示格式
      */
    public final static String ID_FORMART = "ID_FORMART";

    /**
     * 附件事件
     */
    public final static String ADDITIONAL_EVENT = "ADDITIONAL_EVENT";

    /**
     * 事件类型
     * 0，未设置
     * 1，回车事件
     * 2，TAB事件
     */
    public enum EVENT_TYPE{
        NULL,
        ENTER,
        TAB
    }

    /**
     * ID显示格式类型
     * 0，10进制
     * 1，16进制
     */
    public enum FORMART_TYPE{
        DEC,
        HEX
    }

    public static final int CAMERA_REQUEST_CODE=100;
    public static final int PHOTO_REQUEST_GALLERY = 2;// 从相册中选择
}
