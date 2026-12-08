
package com.discover.authorization.controller;

import jakarta.validation.constraints.NotBlank;

public class ISO8583Request {

    @NotBlank(message = "MTI cannot be blank")
    private String mti;

    @NotBlank(message = "Bitmap cannot be blank")
    private String bitmap;

    @NotBlank(message = "Raw data cannot be blank")
    private String rawData;

    public ISO8583Request() {
    }

    public ISO8583Request(
            String mti,
            String bitmap,
            String rawData) {

        this.mti = mti;
        this.bitmap = bitmap;
        this.rawData = rawData;
    }

    public String getMti() {
        return mti;
    }

    public void setMti(String mti) {
        this.mti = mti;
    }

    public String getBitmap() {
        return bitmap;
    }

    public void setBitmap(String bitmap) {
        this.bitmap = bitmap;
    }

    public String getRawData() {
        return rawData;
    }

    public void setRawData(String rawData) {
        this.rawData = rawData;
    }
}
