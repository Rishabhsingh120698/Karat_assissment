
package com.discover.authorization.iso8583.elements;

public class DataElementTest {

    public static void main(String[] args) {

        DataElement amount = new DataElement(
                4,
                "Transaction Amount",
                "000000025000"
        );

        DataElement processingCode = new DataElement(
                3,
                "Processing Code",
                "000000"
        );

        System.out.println("ISO8583 DATA ELEMENTS");
        System.out.println("----------------------------");

        System.out.println(amount);
        System.out.println(processingCode);
    }
}
