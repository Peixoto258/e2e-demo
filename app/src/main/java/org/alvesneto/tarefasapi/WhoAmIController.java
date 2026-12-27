package org.alvesneto.tarefasapi;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class WhoAmIController {

    @GetMapping("/whoami")
    public Map<String, String> whoami() {
        return Map.of(
                "pod", System.getenv().getOrDefault("HOSTNAME", "local"),
                "versao", "v3");
    }
}