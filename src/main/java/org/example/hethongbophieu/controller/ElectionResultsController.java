package org.example.hethongbophieu.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/")
class ElectionResultsController {
    @GetMapping("/electionresults")
    public String showFeatures() {

        return "election_results";
    }
}
