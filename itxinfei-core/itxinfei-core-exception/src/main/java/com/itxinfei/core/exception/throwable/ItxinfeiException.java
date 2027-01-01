package com.itxinfei.core.exception.throwable;


import com.itxinfei.core.exception.enums.ItxinfeiError;

/**
 * @author itxinfei（心飞为你飞）
 */
public class ItxinfeiException extends RuntimeException {
    private int code;

    public ItxinfeiException(String message) {
        super(message);
    }

    public ItxinfeiException(int code, String message) {
        super(message);
        this.code = code;
    }

    public ItxinfeiException(ItxinfeiError err) {
        super(err.getMessage());
        this.code = err.getCode();
    }

    public ItxinfeiException(Throwable cause) {
        super(cause);
    }

    public ItxinfeiException(ItxinfeiError err, Throwable cause) {
        super(err.getMessage(), cause);
        this.code = err.getCode();
    }

    public int getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return super.getMessage();
    }


}
