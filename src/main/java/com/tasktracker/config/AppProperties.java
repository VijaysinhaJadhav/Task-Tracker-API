package com.tasktracker.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Getter
@Setter
public class AppProperties {

    @Value("${app.name}")
    private String name;

    @Value("${app.version}")
    private String version;

    @Value("${task.default-priority}")
    private String taskDefaultPriority;

    @Value("${pagination.default-page-size}")
    private int paginationDefaultPageSize;
}
