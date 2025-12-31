package com.lckj.browser;

import android.app.Application;

import com.hjq.toast.Toaster;

/**
 * Created by Jerry
 * on 2021/5/10
 */
public class App extends Application {

    private static App init;
    public static App getInstance(){
        return init;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        init = this;

        // 吐司工具类
        /*ToastUtils.init(this);
        // 设置 Toast 拦截器
        ToastUtils.setToastInterceptor(new ToastInterceptor () {
            @Override
            public boolean intercept(Toast toast, CharSequence text) {
                boolean intercept = super.intercept(toast, text);
                if (intercept) {
                    Log.e("Toast", "空 Toast");
                } else {
                    Log.i("Toast", text.toString());
                }
                return intercept;
            }
        });*/

//        ToastLogInterceptor.intercept(new ToastParams());
        Toaster.init(this);

    }


}