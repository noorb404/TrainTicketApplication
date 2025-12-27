package com.example.TrainTicketApplication.filter;

import java.util.List;

@FunctionalInterface
public interface RouteFilter {
    boolean matches(List<String> path);
}
