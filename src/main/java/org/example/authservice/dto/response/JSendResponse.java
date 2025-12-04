package org.example.authservice.dto.response;

//Simple response wrapper following the JSend spec.
public class JSendResponse {

    private String status; // success | fail | error
    private Object data; //used in success and fail
    private String message; //error messages
    private Integer code; // error code

    public JSendResponse(String status, Object data, String message, Integer code) {
        this.status = status;
        this.data = data;
        this.message = message;
        this.code = code;
    }

    public static JSendResponse success(Object data) {
        return new JSendResponse("success", data, null, null);
    }

    public static JSendResponse error(String message, Integer code) {
        return new JSendResponse("error", null, message, code);
    }

    public static JSendResponse fail(Object data) {
        return new JSendResponse("fail", data, null, null);
    }

    public static JSendResponse error(String message) {
        return new JSendResponse("error", null, message, null);
    }


    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }
}
