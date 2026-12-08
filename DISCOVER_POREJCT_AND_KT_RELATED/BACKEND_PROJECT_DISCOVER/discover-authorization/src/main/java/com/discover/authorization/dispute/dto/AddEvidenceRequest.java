package com.discover.authorization.dispute.dto;
public class AddEvidenceRequest { private String submittedBy; private String evidenceType; private String description; private String documentReference;
 public String getSubmittedBy(){return submittedBy;} public void setSubmittedBy(String v){submittedBy=v;} public String getEvidenceType(){return evidenceType;} public void setEvidenceType(String v){evidenceType=v;} public String getDescription(){return description;} public void setDescription(String v){description=v;} public String getDocumentReference(){return documentReference;} public void setDocumentReference(String v){documentReference=v;}
}
