package org.example.hethongbophieu.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/")
class VotingController {
    @GetMapping("/vote")
    public String showVote() {
        return "voting";
    }
}
