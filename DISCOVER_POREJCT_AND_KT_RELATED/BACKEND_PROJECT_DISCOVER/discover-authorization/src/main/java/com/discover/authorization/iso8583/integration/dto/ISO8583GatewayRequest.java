package com.discover.authorization.iso8583.integration.dto;

import jakarta.validation.constraints.NotBlank;

/** Simulator request envelope. rawData contains fields in bitmap order. */
public class ISO8583GatewayRequest {
    @NotBlank private String mti;
    @NotBlank private String bitmap;
    @NotBlank private String rawData;
    public String getMti() { return mti; }
    public void setMti(String mti) { this.mti = mti; }
    public String getBitmap() { return bitmap; }
    public void setBitmap(String bitmap) { this.bitmap = bitmap; }
    public String getRawData() { return rawData; }
    public void setRawData(String rawData) { this.rawData = rawData; }
}
