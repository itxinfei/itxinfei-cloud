package top.xinfei.core.exception.throwable;


import top.xinfei.core.exception.enums.XinfeiError;

/**
 * @author mr.gmac
 */
public class XinfeiException extends RuntimeException {
    private int code;

    public XinfeiException(String message) {
        super(message);
    }

    public XinfeiException(int code, String message) {
        super(message);
        this.code = code;
    }

    public XinfeiException(XinfeiError err) {
        super(err.getMessage());
        this.code = err.getCode();
    }

    public XinfeiException(Throwable cause) {
        super(cause);
    }

    public XinfeiException(XinfeiError err, Throwable cause) {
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
