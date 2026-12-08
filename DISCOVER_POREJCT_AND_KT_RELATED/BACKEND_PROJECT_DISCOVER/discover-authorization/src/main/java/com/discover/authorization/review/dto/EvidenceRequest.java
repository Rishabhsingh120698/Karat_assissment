package com.discover.authorization.review.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public class EvidenceRequest {
 @NotBlank @Size(max=50) private String evidenceType;
 @NotBlank @Size(max=1000) private String description;
 @Size(max=255) private String documentReference;
 public String getEvidenceType(){return evidenceType;} public void setEvidenceType(String v){evidenceType=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
 public String getDocumentReference(){return documentReference;} public void setDocumentReference(String v){documentReference=v;}
}
