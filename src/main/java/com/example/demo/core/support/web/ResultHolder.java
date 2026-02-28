package com.example.demo.core.support.web;

import lombok.experimental.UtilityClass;

@UtilityClass
public class ResultHolder {

    public static <DATA> ResultData<DATA> out(DATA data) {
        return new ResultData<>(data);
    }

    public static ResultErrors error() {
        return new ResultErrors();
    }

}
