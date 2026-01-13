package org.example.hethongbophieu.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/")
class VoteHistoryController {
    @GetMapping("/history")
    public String showHistory() {

        return "vote_history";
    }
}
