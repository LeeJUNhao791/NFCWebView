package com.lckj.browser.bean;

import java.io.Serializable;

/**
 * Created by JinXing
 * on 2021/7/15
 */
public class Blue implements Serializable {
    public String getName() {
        return name;
    }

    public Blue setName(String name) {
        this.name=name;
        return this;
    }

    public String getMac() {
        return mac;
    }

    public Blue setMac(String mac) {
        this.mac=mac;
        return this;
    }

    private String name;
    private String mac;



}