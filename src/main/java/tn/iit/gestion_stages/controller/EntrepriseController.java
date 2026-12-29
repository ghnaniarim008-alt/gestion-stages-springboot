package tn.iit.gestion_stages.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import tn.iit.gestion_stages.service.EntrepriseService;

@Controller
@RequestMapping("/entreprises")
@RequiredArgsConstructor
public class EntrepriseController {

    private final EntrepriseService entrepriseService;

    @GetMapping
    public String lister(Model model) {
                model.addAttribute("entreprises", entrepriseService.lister());
                        return "entreprises/liste";
    }
}       
 