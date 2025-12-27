package com.example.TrainTicketApplication.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;
@JsonIgnoreProperties(ignoreUnknown = true)
public class Node {

    private String name;
    private String kind;
    private Boolean publicExposed;
    private List<Vulnerability> vulnerabilities;

    public Node() {}

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getKind() { return kind; }
    public void setKind(String kind) { this.kind = kind; }

    public Boolean getPublicExposed() { return publicExposed; }
    public void setPublicExposed(Boolean publicExposed) {
        this.publicExposed = publicExposed;
    }

    public List<Vulnerability> getVulnerabilities() { return vulnerabilities; }
    public void setVulnerabilities(List<Vulnerability> vulnerabilities) {
        this.vulnerabilities = vulnerabilities;
    }

    // ✅ ADD THIS
    public boolean hasVulnerabilities() {
        return vulnerabilities != null && !vulnerabilities.isEmpty();
    }
}
