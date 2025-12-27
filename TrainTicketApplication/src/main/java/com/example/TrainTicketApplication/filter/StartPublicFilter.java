package com.example.TrainTicketApplication.filter;

import com.example.TrainTicketApplication.model.Node;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public class StartPublicFilter implements RouteFilter {

    private final Map<String, Node> nodeByName;

    public StartPublicFilter(Map<String, Node> nodeByName) {
        this.nodeByName = Objects.requireNonNull(nodeByName);
    }

    @Override
    public boolean matches(List<String> path) {
        if (path == null || path.isEmpty()) return false;
        Node first = nodeByName.get(path.get(0));
        return first != null && Boolean.TRUE.equals(first.getPublicExposed());
    }
}
