package tn.clinique.cabinet.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import tn.clinique.cabinet.service.StatistiquesService;

@Controller
public class HomeController {

    private final StatistiquesService stats;

    @Value("${app.cabinet.nom:Clinique Ibn Sina}")
    private String cabinetNom;

    public HomeController(StatistiquesService stats) {
        this.stats = stats;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("cabinetNom",         cabinetNom);
        model.addAttribute("totalPatients",      stats.totalPatients());
        model.addAttribute("totalMedecins",      stats.totalMedecins());
        model.addAttribute("totalConsultations", stats.totalConsultations());
        model.addAttribute("totalAttente",       stats.totalListeAttente());
        return "home";
    }
}
