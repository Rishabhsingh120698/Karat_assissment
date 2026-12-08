
package com.discover.authorization.iso8583.message;

public class MTI {

    private String value;

    public MTI() {
    }

    public MTI(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public int getVersion() {
        return Character.getNumericValue(value.charAt(0));
    }

    public int getMessageClass() {
        return Character.getNumericValue(value.charAt(1));
    }

    public int getFunction() {
        return Character.getNumericValue(value.charAt(2));
    }

    public int getOrigin() {
        return Character.getNumericValue(value.charAt(3));
    }
}
