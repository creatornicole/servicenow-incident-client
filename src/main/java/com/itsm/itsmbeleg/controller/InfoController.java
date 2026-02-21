package com.itsm.itsmbeleg.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/info")
public class InfoController {
    @Value("${spring.application.version:unknown}")
    private String version;

    @Value("#{systemEnvironment['POD_NAME'] ?: 'unbekannt'}")
    private String podName;

    @GetMapping
    public Map<String, String> info() {
        Map<String, String> result = new HashMap<>();
        result.put("Version", version);
        result.put("Hostname", podName);
        result.put("Hosttest", System.getenv("WEBSITE_HOSTNAME"));
        result.put("Hosttest2", System.getenv("HOSTNAME"));
        return result;
    }
}