
package com.example.TrainTicketApplication.controller;

import com.example.TrainTicketApplication.model.Graph;
import com.example.TrainTicketApplication.service.GraphService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/graph")
public class GraphController {

    private final GraphService graphService;

    public GraphController(GraphService graphService) {
        this.graphService = graphService;
    }

    @GetMapping
    public Graph getGraph(
            @RequestParam(required = false) Boolean startPublic,
            @RequestParam(required = false) Boolean endSink,
            @RequestParam(required = false) Boolean hasVulnerabilities
    ) {
        return graphService.queryGraph(startPublic, endSink, hasVulnerabilities);
    }
}
