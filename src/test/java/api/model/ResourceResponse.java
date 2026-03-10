package api.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ResourceResponse {

    private String path;
    private String type;
    private String name;
    private String created;
    private String modified;

    public ResourceResponse() {
    }

    public ResourceResponse(String path, String type, String created, String name, String modified) {
        this.path = path;
        this.type = type;
        this.created = created;
        this.name = name;
        this.modified = modified;
    }

    public String getPath() { return path; }
    public String getType() { return type; }
    public String getName() { return name; }
    public String getCreated() { return created; }
    public String getModified() { return modified; }
}

