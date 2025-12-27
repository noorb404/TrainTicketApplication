package com.example.TrainTicketApplication.loader;

import com.example.TrainTicketApplication.model.Graph;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class GraphLoader {

    public Graph loadGraph() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(
                    new ClassPathResource("graph.json").getInputStream(),
                    Graph.class
            );
        } catch (IOException e) {
            throw new RuntimeException("Failed to load graph JSON", e);
        }
    }
}
