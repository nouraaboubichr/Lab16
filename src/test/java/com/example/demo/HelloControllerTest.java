package com.example.demo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties={"APP_VERSION=v2","HOSTNAME=test-pod"})
@AutoConfigureMockMvc
class HelloControllerTest {
    @Autowired MockMvc mvc;
    @Test void hello() throws Exception {
        mvc.perform(get("/hello")).andExpect(status().isOk())
            .andExpect(jsonPath("$.version").value("v2"))
            .andExpect(jsonPath("$.pod").value("test-pod"));
    }
    @Test void health() throws Exception {
        mvc.perform(get("/actuator/health/liveness")).andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("UP"));
    }
}
