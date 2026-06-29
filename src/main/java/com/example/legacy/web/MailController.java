package com.example.legacy.web;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.legacy.mail.MailService;

/** Mail subsystem: send a message through the Liberty mail provider to GreenMail. */
@Controller
@RequestMapping("/mail")
public class MailController {

    private final MailService mailService;

    @Autowired
    public MailController(MailService mailService) {
        this.mailService = mailService;
    }

    @GetMapping
    public String form() {
        return "mail";
    }

    @PostMapping
    public String send(@RequestParam String to,
                       @RequestParam String subject,
                       @RequestParam(required = false) String body,
                       Model model) {
        try {
            mailService.send(to, subject, body);
            model.addAttribute("sent", Boolean.TRUE);
        } catch (Exception e) {
            model.addAttribute("error", "Mail send failed: " + e.getMessage());
        }
        return "mail";
    }
}
