
package com.example.TrainTicketApplication.service;

import com.example.TrainTicketApplication.filter.EndSinkFilter;
import com.example.TrainTicketApplication.filter.HasVulnerabilitiesFilter;
import com.example.TrainTicketApplication.filter.RouteFilter;
import com.example.TrainTicketApplication.filter.StartPublicFilter;
import com.example.TrainTicketApplication.loader.GraphLoader;
import com.example.TrainTicketApplication.model.Edge;
import com.example.TrainTicketApplication.model.Graph;
import com.example.TrainTicketApplication.model.Node;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class GraphService {

    private final Graph graph;

    private final Map<String, Node> nodeByName = new HashMap<>();
    private final Map<String, List<String>> adjacencyMap = new HashMap<>();

    // Safety: prevent infinite traversal
    private static final int MAX_DEPTH = 25;

    public GraphService(GraphLoader loader) {
        this.graph = loader.loadGraph();
        buildIndexes();
    }

    private void buildIndexes() {
        // nodeByName
        for (Node n : graph.getNodes()) {
            nodeByName.put(n.getName(), n);
        }

        // adjacencyMap
        for (Edge e : graph.getEdges()) {
            adjacencyMap.computeIfAbsent(e.getFrom(), k -> new ArrayList<>())
                    .addAll(e.getTo());
        }
    }

    /**
     * Main query: returns a filtered subgraph.
     *
     * Filters are combined using AND:
     * - if multiple are true, a route must satisfy ALL selected filters.
     */
    public Graph queryGraph(Boolean startPublic, Boolean endSink, Boolean hasVulnerabilities) {

        // 1) Build active filters (generic & extensible)
        List<RouteFilter> filters = new ArrayList<>();
        if (Boolean.TRUE.equals(startPublic)) {
            filters.add(new StartPublicFilter(nodeByName));
        }
        if (Boolean.TRUE.equals(endSink)) {
            filters.add(new EndSinkFilter(nodeByName));
        }
        if (Boolean.TRUE.equals(hasVulnerabilities)) {
            filters.add(new HasVulnerabilitiesFilter(nodeByName));
        }

        // 2) Choose traversal start nodes
        // Optimization: if "startPublic" is requested, start only from public nodes.
        // Otherwise traverse from all nodes.
        List<String> startNodes;
        if (Boolean.TRUE.equals(startPublic)) {
            startNodes = nodeByName.values().stream()
                    .filter(n -> Boolean.TRUE.equals(n.getPublicExposed()))
                    .map(Node::getName)
                    .collect(Collectors.toList());
        } else {
            startNodes = new ArrayList<>(nodeByName.keySet());
        }

        // 3) Collect all paths from those start nodes using DFS
        List<List<String>> allPaths = new ArrayList<>();
        for (String start : startNodes) {
            dfsCollectPaths(start, new ArrayList<>(), new HashSet<>(), allPaths);
        }

        // 4) Apply filters (AND) on the collected paths
        List<List<String>> matchedPaths;
        if (filters.isEmpty()) {
            matchedPaths = allPaths;
        } else {
            matchedPaths = allPaths.stream()
                    .filter(path -> filters.stream().allMatch(f -> f.matches(path)))
                    .collect(Collectors.toList());
        }

        // 5) Build and return subgraph from matched paths
        return buildSubGraphFromPaths(matchedPaths);
    }

    /**
     * DFS that collects "routes" (paths) as lists of node names.
     */
    private void dfsCollectPaths(
            String current,
            List<String> path,
            Set<String> onPath,
            List<List<String>> allPaths
    ) {
        // stop if node name not known
        if (!nodeByName.containsKey(current)) return;

        // prevent cycles (if a node repeats on the same path)
        if (onPath.contains(current)) return;

        // depth limit safety
        if (path.size() >= MAX_DEPTH) return;

        path.add(current);
        onPath.add(current);

        List<String> neighbors = adjacencyMap.getOrDefault(current, Collections.emptyList());

        // If no outgoing edges OR current is a sink, treat as end of a route
        if (neighbors.isEmpty() || isSink(current)) {
            allPaths.add(new ArrayList<>(path));
        } else {
            for (String next : neighbors) {
                dfsCollectPaths(next, path, onPath, allPaths);
            }
        }

        // backtrack
        onPath.remove(current);
        path.remove(path.size() - 1);
    }

    /**
     * Sink = rds/sql (per assignment).
     */
    private boolean isSink(String nodeName) {
        Node n = nodeByName.get(nodeName);
        if (n == null) return false;

        String kind = n.getKind();
        if (kind == null) return false;

        String k = kind.toLowerCase(Locale.ROOT);
        return k.equals("rds") || k.equals("sql");
    }

    /**
     * Build a subgraph (nodes + edges) out of the selected paths.
     */
    private Graph buildSubGraphFromPaths(List<List<String>> paths) {

        Set<String> usedNodes = new HashSet<>();
        Map<String, Set<String>> edgeMap = new HashMap<>(); // from -> set(to)

        for (List<String> path : paths) {
            for (int i = 0; i < path.size(); i++) {
                usedNodes.add(path.get(i));
                if (i < path.size() - 1) {
                    String from = path.get(i);
                    String to = path.get(i + 1);
                    edgeMap.computeIfAbsent(from, k -> new HashSet<>()).add(to);
                }
            }
        }

        // Build node list
        List<Node> nodes = usedNodes.stream()
                .map(nodeByName::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        // Build edges list in original JSON shape (from -> [to...])
        List<Edge> edges = new ArrayList<>();
        for (Map.Entry<String, Set<String>> entry : edgeMap.entrySet()) {
            Edge e = new Edge();
            e.setFrom(entry.getKey());
            e.setTo(new ArrayList<>(entry.getValue()));
            edges.add(e);
        }

        Graph result = new Graph();
        result.setNodes(nodes);
        result.setEdges(edges);
        return result;
    }
}
