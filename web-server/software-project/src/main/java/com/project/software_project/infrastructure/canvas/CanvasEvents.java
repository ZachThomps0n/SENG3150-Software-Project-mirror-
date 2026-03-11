package com.project.software_project.infrastructure.canvas;

import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class CanvasEvents {
    private static final Logger log = LoggerFactory.getLogger(CanvasService.class);
    
    private String TOKEN = System.getProperty("CANVAS_ACCESS_TOKEN");
    private String BASE_URL = "http://localhost:3000";


    
}
