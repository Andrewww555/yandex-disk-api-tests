package api.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ErrorResponse {

    private String error;
    private String description;
    private String message;

    public ErrorResponse() {}

    public ErrorResponse(String error, String description, String message) {
        this.error = error;
        this.description = description;
        this.message = message;
    }

    public String getError() { return error; }
    public String getDescription() { return description; }
    public String getMessage() { return message; }
}

