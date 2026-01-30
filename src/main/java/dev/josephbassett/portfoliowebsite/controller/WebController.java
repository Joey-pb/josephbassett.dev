package dev.josephbassett.portfoliowebsite.controller;

import lombok.NoArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/")
@NoArgsConstructor
public class WebController {

    public String index() {
        return "index";
    }
}
