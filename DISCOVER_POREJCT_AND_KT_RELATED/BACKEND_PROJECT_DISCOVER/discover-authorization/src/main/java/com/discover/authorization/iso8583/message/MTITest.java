
package com.discover.authorization.iso8583.message;

public class MTITest {

    public static void main(String[] args) {

        MTI requestMTI = new MTI("1100");

        System.out.println("Authorization Request");
        System.out.println("MTI: " + requestMTI.getValue());
        System.out.println("Version: " + requestMTI.getVersion());
        System.out.println("Message Class: " + requestMTI.getMessageClass());
        System.out.println("Function: " + requestMTI.getFunction());
        System.out.println("Origin: " + requestMTI.getOrigin());

        System.out.println("-------------------------");

        MTI responseMTI = new MTI("1110");

        System.out.println("Authorization Response");
        System.out.println("MTI: " + responseMTI.getValue());
        System.out.println("Version: " + responseMTI.getVersion());
        System.out.println("Message Class: " + responseMTI.getMessageClass());
        System.out.println("Function: " + responseMTI.getFunction());
        System.out.println("Origin: " + responseMTI.getOrigin());
    }
}
