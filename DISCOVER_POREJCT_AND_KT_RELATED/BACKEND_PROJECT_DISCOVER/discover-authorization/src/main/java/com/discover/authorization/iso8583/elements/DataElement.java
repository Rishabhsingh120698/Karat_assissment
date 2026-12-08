
package com.discover.authorization.iso8583.elements;

public class DataElement {

    private int elementNumber;
    private String elementName;
    private String value;

    public DataElement() {
    }

    public DataElement(int elementNumber, String elementName, String value) {
        this.elementNumber = elementNumber;
        this.elementName = elementName;
        this.value = value;
    }

    public int getElementNumber() {
        return elementNumber;
    }

    public void setElementNumber(int elementNumber) {
        this.elementNumber = elementNumber;
    }

    public String getElementName() {
        return elementName;
    }

    public void setElementName(String elementName) {
        this.elementName = elementName;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return "DE" + elementNumber
                + " | " + elementName
                + " | " + value;
    }
}
