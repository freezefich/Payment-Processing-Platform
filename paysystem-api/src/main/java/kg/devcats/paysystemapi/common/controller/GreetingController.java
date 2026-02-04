package kg.devcats.paysystemapi.common.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/")
public class GreetingController {

    @GetMapping
    public String getGreetingMessage() {
        return "Spring AI (Nexus) Pattern";
    }
}
