package com.eddie.research.ai_research.home;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping
    public String rootHandler() {
        return "welcome to ai research project";
    }
}
