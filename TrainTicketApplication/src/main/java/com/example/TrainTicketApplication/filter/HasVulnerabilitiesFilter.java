package com.example.TrainTicketApplication.filter;

import com.example.TrainTicketApplication.model.Node;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public class HasVulnerabilitiesFilter implements RouteFilter {

    private final Map<String, Node> nodeByName;

    public HasVulnerabilitiesFilter(Map<String, Node> nodeByName) {
        this.nodeByName = Objects.requireNonNull(nodeByName);
    }

    @Override
    public boolean matches(List<String> path) {
        if (path == null || path.isEmpty()) return false;

        for (String name : path) {
            Node n = nodeByName.get(name);
            if (n != null && n.hasVulnerabilities()) {
                return true;
            }
        }
        return false;
    }
}