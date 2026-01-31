package com.bookyourorder.bookyourorder.user.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
public class ErrorResponse {
    private Integer status;
    private String message;
    private String path;
    private String timestamp;
    private List<String> errors;
    
    public ErrorResponse(Integer status, String message, String path) {
        this.status = status;
        this.message = message;
        this.path = path;
    }
    
    public void setErrors(List<String> errors) {
        this.errors = errors;
    }
    
    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }
}

