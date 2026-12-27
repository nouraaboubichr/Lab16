package com.example.demo;
import java.util.Map;
public final class VersionInfo {
    private VersionInfo() {}
    public static Map<String,String> info(String version, String pod) {
        return Map.of("message", "Hello from Spring Boot on Kubernetes!", "version", version, "pod", pod);
    }
}
