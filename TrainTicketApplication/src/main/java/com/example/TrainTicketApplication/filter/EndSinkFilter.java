package com.example.TrainTicketApplication.filter;

import com.example.TrainTicketApplication.model.Node;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public class EndSinkFilter implements RouteFilter {

    private final Map<String, Node> nodeByName;

    public EndSinkFilter(Map<String, Node> nodeByName) {
        this.nodeByName = Objects.requireNonNull(nodeByName);
    }

    @Override
    public boolean matches(List<String> path) {
        if (path == null || path.isEmpty()) return false;
        String lastName = path.get(path.size() - 1);
        Node last = nodeByName.get(lastName);
        if (last == null || last.getKind() == null) return false;

        String kind = last.getKind().toLowerCase(Locale.ROOT);
        return kind.equals("rds") || kind.equals("sql");
    }
}
