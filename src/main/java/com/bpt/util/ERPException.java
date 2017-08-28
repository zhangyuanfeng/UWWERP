package com.bpt.util;

public class ERPException extends RuntimeException {
	private static final long serialVersionUID = 1L;
	
	private String errCode ;  //异常对应的返回码
    private String msgDesc;  	//异常对应的描述信息
     
    public ERPException() {
        super();
    }
 
    public ERPException(String message) {
        super(message);
        msgDesc = message;
    }
 
    public ERPException(String errorCode, String message) {
        super();
        this.errCode = errorCode;
        this.msgDesc = message;
    }

	public String getErrCode() {
		return errCode;
	}

	public String getMsgDesc() {
		return msgDesc;
	}
}
