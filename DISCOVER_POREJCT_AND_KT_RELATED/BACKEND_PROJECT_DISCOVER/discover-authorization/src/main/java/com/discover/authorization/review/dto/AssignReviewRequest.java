package com.discover.authorization.review.dto;
import jakarta.validation.constraints.NotBlank;
@jakarta.validation.Valid
public class AssignReviewRequest {
 @NotBlank private String username;
 public String getUsername(){return username;} public void setUsername(String v){username=v;}
}
