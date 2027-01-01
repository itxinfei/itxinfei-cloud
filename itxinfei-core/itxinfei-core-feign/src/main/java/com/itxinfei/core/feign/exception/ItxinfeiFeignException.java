package com.itxinfei.core.feign.exception;

/**
 * @author itxinfei（心飞为你飞）
 * @date 2024/3/6 21:10
 * @description
 */
public class ItxinfeiFeignException extends RuntimeException{

    private int code;

    public ItxinfeiFeignException(String message) {
        super(message);
    }

    public ItxinfeiFeignException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return super.getMessage();
    }

}
