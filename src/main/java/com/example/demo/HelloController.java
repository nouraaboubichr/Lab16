package com.example.demo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;
@RestController
public class HelloController {
    @Value("${APP_VERSION:v1}") private String version;
    @Value("${HOSTNAME:local}") private String pod;
    @GetMapping({"/", "/hello"})
    public Map<String,String> hello() { return VersionInfo.info(version,pod); }
}
