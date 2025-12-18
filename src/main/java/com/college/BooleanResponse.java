package com.college;

public class BooleanResponse extends BasicResponse {
    private boolean result;


    public BooleanResponse(boolean success, Integer errorCode, boolean result) {
        super(success, errorCode); // בונה את חלק האבא, (זה מתוך מחלקת האב)
        this.result = result;      // בונה את חלק הבן
    }
    public boolean isResult() {
        return result;
    }

    public void setResult(boolean result) {
        this.result = result;
    }
}
