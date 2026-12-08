package com.discover.authorization.iso8583.elements;

import java.util.HashMap;
import java.util.Map;

public class FieldDefinitionRegistry {
    private final Map<Integer, FieldDefinition> definitions = new HashMap<>();
    public FieldDefinitionRegistry() {
        register(new FieldDefinition(2, "Primary Account Number", 19, "LLVAR"));
        register(new FieldDefinition(3, "Processing Code", 6, "FIXED"));
        register(new FieldDefinition(4, "Transaction Amount", 12, "FIXED"));
        register(new FieldDefinition(7, "Transmission Date and Time", 10, "FIXED"));
        register(new FieldDefinition(11, "System Trace Audit Number", 6, "FIXED"));
        register(new FieldDefinition(18, "Merchant Category Code", 4, "FIXED"));
        register(new FieldDefinition(38, "Authorization Identification Response", 6, "FIXED"));
        register(new FieldDefinition(39, "Response Code", 2, "FIXED"));
        register(new FieldDefinition(48, "Additional Data", 999, "LLLVAR"));
        register(new FieldDefinition(49, "Currency Code, Transaction", 3, "FIXED"));
    }
    public void register(FieldDefinition definition) { definitions.put(definition.getFieldNumber(), definition); }
    public FieldDefinition getDefinition(int fieldNumber) { return definitions.get(fieldNumber); }
}
