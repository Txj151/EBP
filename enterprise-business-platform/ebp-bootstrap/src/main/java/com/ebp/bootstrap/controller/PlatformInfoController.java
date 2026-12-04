package com.ebp.bootstrap.controller;

import com.ebp.common.api.Result;
import java.time.Instant;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/platform")
public class PlatformInfoController {

    @GetMapping("/ping")
    public Result<Map<String, String>> ping() {
        return Result.success(Map.of(
                "service", "ebp",
                "status", "UP",
                "timestamp", Instant.now().toString()));
    }
}
