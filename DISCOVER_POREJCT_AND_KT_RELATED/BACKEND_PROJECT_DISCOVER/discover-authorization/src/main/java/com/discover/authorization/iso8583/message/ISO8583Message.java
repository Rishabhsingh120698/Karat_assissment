
package com.discover.authorization.iso8583.message;

import java.util.ArrayList;
import java.util.List;

import com.discover.authorization.iso8583.elements.DataElement;

public class ISO8583Message {

    private MTI mti;

    private String bitmap;

    private List<DataElement> dataElements;

    public ISO8583Message() {
        this.dataElements = new ArrayList<>();
    }

    public ISO8583Message(MTI mti) {
        this.mti = mti;
        this.dataElements = new ArrayList<>();
    }

    public MTI getMti() {
        return mti;
    }

    public void setMti(MTI mti) {
        this.mti = mti;
    }

    public String getBitmap() {
        return bitmap;
    }

    public void setBitmap(String bitmap) {
        this.bitmap = bitmap;
    }

    public List<DataElement> getDataElements() {
        return dataElements;
    }

    public void addDataElement(DataElement dataElement) {
        this.dataElements.add(dataElement);
    }

    public void displayMessage() {

        System.out.println("ISO8583 MESSAGE");
        System.out.println("----------------------------");

        System.out.println("MTI: " + mti.getValue());

        System.out.println("Bitmap: " + bitmap);

        System.out.println("\nDATA ELEMENTS:");

        for (DataElement element : dataElements) {
            System.out.println(element);
        }
    }
}
