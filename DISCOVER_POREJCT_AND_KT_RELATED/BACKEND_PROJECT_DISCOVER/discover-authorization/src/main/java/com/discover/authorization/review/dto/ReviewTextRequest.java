package com.discover.authorization.review.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public class ReviewTextRequest {
 @NotBlank @Size(max=2000) private String text;
 public String getText(){return text;} public void setText(String v){text=v;}
}
