package com.devopslab.hello_docker;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;
import com.devopslab.hello_docker.MasterClass;
@RestController
public class HelloController {

    @Value("${APP_ENV:development}")
    private String environment;

    @GetMapping("/api/hello")
    public Map<String, String> hello() {
        return Map.of(
            "message", "Hello from Spring Boot running inside Docker!",
            "application", "hello-docker",
            "environment", environment
        );
    }

    @GetMapping("/api/masterclass-catalog")
    public MasterClass catalog() {
        MasterClass masterclass = new MasterClass();

        masterclass.setCode("MC01");
        masterclass.setDesignation("Customer & Client Management System");
        masterclass.setNiveau("Débutant à intermédiaire");
        masterclass.setDuree(10);
        masterclass.setTarif(100);
        masterclass.setDevise("USD");
        return masterclass;
    }
}

