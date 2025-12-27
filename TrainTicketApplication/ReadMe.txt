Overview

This service loads a static JSON file describing a microservices system as a graph and exposes a REST API to query it.
The API returns filtered subgraphs that can be easily rendered by a client application.

The solution is implemented in Java Spring Boot and keeps all data in memory.

Design & Approach

The JSON file is loaded once at application startup.

Nodes and edges are mapped to Java model objects.

The graph is traversed using Depth-First Search (DFS) to discover routes.

Filters are applied at the route level, not per node.

The response is always a graph structure (nodes + edges).

No database is used, as persistence is not required.

Filters

The API supports the following optional filters:

startPublic – routes starting from public services

endSink – routes ending in a sink (RDS / SQL)

hasVulnerabilities – routes containing vulnerable nodes

When multiple filters are provided, they are combined using AND semantics.
If no route satisfies all filters, an empty result is returned.

Extensibility

Filters are implemented in a generic way, allowing new filters to be added without changing the core traversal logic.

API

GET /api/graph

Returns a filtered graph:

{
  "nodes": [...],
  "edges": [...]
}