package api.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FolderCreatedResponse {

    private String method;
    private String href;
    private Boolean templated;

    public FolderCreatedResponse() {}

    public FolderCreatedResponse(String method, String href, Boolean templated) {
        this.method = method;
        this.href = href;
        this.templated = templated;
    }

    public String getMethod() { return method; }
    public String getHref() { return href; }
    public Boolean getTemplated() { return templated; }
}

