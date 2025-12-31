package com.lckj.browser.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class DateUtil {

    /**
     * 格式化日期类型
     * @param data 日期类型数据
     * @param formatType 日期字符串格式 例如，yyyy-MM-dd HH:mm:ss//yyyy年MM月dd日 HH时mm分ss秒
     * @return 格式化后的字符串
     */
    public static String dateToString(Date data, String formatType) {
        return new SimpleDateFormat(formatType).format(data);
    }

    /**
     * 格式化日期类型字符串为Date类型
     * @param strTime 日期字符串
     * @param formatType 格式化日期类型格式，例如yyyy-MM-dd HH:mm:ss
     * @return 日期类型数据
     * @throws ParseException 转换失败异常
     */
    public static Date stringToDate(String strTime, String formatType)
            throws ParseException {
        SimpleDateFormat formatter = new SimpleDateFormat(formatType);
        Date date = null;
        date = formatter.parse(strTime);
        return date;
    }
}
