package com.example.legacy.web;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.legacy.files.LandingPadService;

/** File subsystem: read/write/list files in the MSFT landing pad directory. */
@Controller
@RequestMapping("/files")
public class FileController {

    private final LandingPadService landingPadService;

    @Autowired
    public FileController(LandingPadService landingPadService) {
        this.landingPadService = landingPadService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("root", landingPadService.getRoot());
        try {
            model.addAttribute("files", landingPadService.list());
        } catch (Exception e) {
            model.addAttribute("error", "Listing failed: " + e.getMessage());
        }
        return "files";
    }

    @PostMapping
    public String write(@RequestParam String name,
                        @RequestParam(required = false) String content,
                        Model model) {
        try {
            landingPadService.write(name, content == null ? "" : content);
        } catch (Exception e) {
            model.addAttribute("error", "Write failed: " + e.getMessage());
            return list(model);
        }
        return "redirect:/files";
    }
}
