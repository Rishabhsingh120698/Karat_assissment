
package com.discover.authorization.iso8583.elements;

public class FieldDefinitionRegistryTest {

    public static void main(String[] args) {

        // Create registry
        FieldDefinitionRegistry registry =
                new FieldDefinitionRegistry();

        // Retrieve DE2
        FieldDefinition pan =
                registry.getDefinition(2);

        // Retrieve DE3
        FieldDefinition processingCode =
                registry.getDefinition(3);

        // Retrieve DE48
        FieldDefinition additionalData =
                registry.getDefinition(48);

        System.out.println("FIELD DEFINITION REGISTRY");
        System.out.println("--------------------------------");

        System.out.println(pan);
        System.out.println(processingCode);
        System.out.println(additionalData);
    }
}
