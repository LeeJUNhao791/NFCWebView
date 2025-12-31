package com.lckj.browser;

import com.hjq.toast.Toaster;

import androidx.annotation.StringRes;


public interface ToastAction {

    default void toast(CharSequence text) {
        Toaster.show(text);
    }

    default void toast(@StringRes int id) {
        Toaster.show(id);
    }

    default void toast(Object object) {
        Toaster.show(object);
    }
}