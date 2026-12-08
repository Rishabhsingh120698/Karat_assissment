
package com.discover.authorization.iso8583.elements;

public class FieldDefinition {

    private int fieldNumber;

    private String fieldName;

    private int maxLength;

    private String lengthType;

    public FieldDefinition() {
    }

    public FieldDefinition(
            int fieldNumber,
            String fieldName,
            int maxLength,
            String lengthType) {

        this.fieldNumber = fieldNumber;
        this.fieldName = fieldName;
        this.maxLength = maxLength;
        this.lengthType = lengthType;
    }

    public int getFieldNumber() {
        return fieldNumber;
    }

    public void setFieldNumber(int fieldNumber) {
        this.fieldNumber = fieldNumber;
    }

    public String getFieldName() {
        return fieldName;
    }

    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }

    public int getMaxLength() {
        return maxLength;
    }

    public void setMaxLength(int maxLength) {
        this.maxLength = maxLength;
    }

    public String getLengthType() {
        return lengthType;
    }

    public void setLengthType(String lengthType) {
        this.lengthType = lengthType;
    }

    @Override
    public String toString() {

        return "DE" + fieldNumber
                + " | " + fieldName
                + " | Max Length: " + maxLength
                + " | Length Type: " + lengthType;
    }
}
