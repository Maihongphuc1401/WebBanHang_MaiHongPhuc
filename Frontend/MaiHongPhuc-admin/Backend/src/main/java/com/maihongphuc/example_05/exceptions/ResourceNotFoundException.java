package com.maihongphuc.example_05.exceptions;

public class ResourceNotFoundException extends RuntimeException { // ✅ đổi Exception → RuntimeException
    private static final long serialVersionUID = 1L;

    private String resourceName;
    private String fieldName;
    private Long fieldId;
    @SuppressWarnings("unused")
    private Object fieldValue; 
    public ResourceNotFoundException(String resourceName, String fieldName, Long fieldId) {
        super(String.format("%s not found with %s : %s", resourceName, fieldName, fieldId));
        this.resourceName = resourceName;
        this.fieldName = fieldName;
        this.fieldId = fieldId;
    }
    public ResourceNotFoundException(String resourceName, String fieldName, String fieldValue) {
        super(String.format("%s not found with %s : %s", resourceName, fieldName, fieldValue));
        this.resourceName = resourceName;
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
    }
    public String getResourceName() {
        return resourceName;
    }

    public String getFieldName() {
        return fieldName;
    }

    public Long getFieldId() {
        return fieldId;
    }
}
