package tn.clinique.cabinet.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import tn.clinique.cabinet.service.StatistiquesService;

import java.util.Map;

@Controller
@RequestMapping("/statistiques")
public class StatistiquesController {

    private final StatistiquesService stats;

    public StatistiquesController(StatistiquesService stats) { this.stats = stats; }

    @GetMapping
    public String statistiques(Model model) {
        Map<String, Long> topPathologies     = stats.topPathologies();
        Map<String, Long> consultationsParMed = stats.consultationsParMedecin();

        model.addAttribute("ageMoyen",            stats.ageMoyenPatients());
        model.addAttribute("topPathologies",      topPathologies);
        model.addAttribute("groupesSanguins",     stats.repartitionGroupesSanguins());
        model.addAttribute("consultationsParMed", consultationsParMed);
        model.addAttribute("medecinsParSpec",     stats.medecinsParSpecialite());
        model.addAttribute("chargesTravail",       stats.chargesTravailTriees());
        model.addAttribute("patientParAge",        stats.patientsTriesParAge());
        model.addAttribute("patientParNom",        stats.patientsTriesParNom());
        model.addAttribute("totalPatients",       stats.totalPatients());
        model.addAttribute("totalMedecins",       stats.totalMedecins());
        model.addAttribute("totalConsultations",  stats.totalConsultations());
        model.addAttribute("totalAttente",        stats.totalListeAttente());

        long maxPathologies   = topPathologies.values().stream().mapToLong(Long::longValue).max().orElse(1L);
        long maxConsultations = consultationsParMed.values().stream().mapToLong(Long::longValue).max().orElse(1L);
        model.addAttribute("maxPathologies",   maxPathologies);
        model.addAttribute("maxConsultations", maxConsultations);

        return "statistiques/view";
    }
}
