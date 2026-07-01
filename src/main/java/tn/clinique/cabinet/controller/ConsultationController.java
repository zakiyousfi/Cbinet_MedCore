package tn.clinique.cabinet.controller;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import tn.clinique.cabinet.service.AgendaService;
import tn.clinique.cabinet.service.AiAssistantService;
import tn.clinique.cabinet.service.ConsultationService;

@Controller
@RequestMapping("/consultations")
public class ConsultationController {

    private final ConsultationService consultationService;
    private final AgendaService       agendaService;
    private final AiAssistantService  aiAssistantService;

    public ConsultationController(ConsultationService consultationService,
                                   AgendaService agendaService,
                                   AiAssistantService aiAssistantService) {
        this.consultationService = consultationService;
        this.agendaService       = agendaService;
        this.aiAssistantService  = aiAssistantService;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("consultations", consultationService.findAll());
        return "consultations/list";
    }

    @GetMapping("/nouvelle")
    public String formulaire(Model model) {
        model.addAttribute("rdvsTerminables", agendaService.findAll().stream()
                .filter(r -> "CONFIRME".equals(r.getStatut()))
                .toList());
        return "consultations/add";
    }

    @PostMapping("/nouvelle")
    public String creer(@RequestParam String rdvId,
                        @RequestParam String diagnostic,
                        @RequestParam(required = false) String notes,
                        RedirectAttributes flash) {
        var c = consultationService.creer(rdvId, diagnostic, notes);
        flash.addFlashAttribute("succes", "Consultation enregistrée. ID : " + c.getId());
        return "redirect:/consultations/" + c.getId();
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable String id, Model model) {
        var c = consultationService.findById(id);
        model.addAttribute("consultation", c);
        return "consultations/detail";
    }

    @GetMapping("/{id}/ordonnance")
    public String formulaireOrdonnance(@PathVariable String id, Model model) {
        model.addAttribute("consultation", consultationService.findById(id));
        return "consultations/ordonnance";
    }

    @PostMapping("/{id}/ordonnance")
    public String genererOrdonnance(@PathVariable String id,
                                     @RequestParam String medicamentsRaw,
                                     @RequestParam(required = false) String instructions,
                                     RedirectAttributes flash) {
        List<String> meds = Arrays.stream(medicamentsRaw.split("\\n"))
                .map(String::trim).filter(s -> !s.isBlank()).toList();
        var o = consultationService.genererOrdonnance(id, meds, instructions);
        flash.addFlashAttribute("succes", "Ordonnance émise. Réf : " + o.getId());
        return "redirect:/consultations/" + id;
    }

    @GetMapping("/ordonnance/{ordId}")
    public String voirOrdonnance(@PathVariable String ordId, Model model) {
        model.addAttribute("ordonnance", consultationService.findOrdonnance(ordId));
        return "consultations/ordonnance-detail";
    }

    // ── AI Assistant ──────────────────────────────────────────────────────────
    @GetMapping("/{id}/ai-suggest")
    public String aiSuggestForm(@PathVariable String id, Model model) {
        var c = consultationService.findById(id);
        model.addAttribute("consultation", c);
        return "consultations/ai-suggest";
    }

    @PostMapping("/{id}/ai-suggest")
    public String aiSuggest(@PathVariable String id,
                            @RequestParam String symptoms,
                            Model model, RedirectAttributes flash) {
        var c = consultationService.findById(id);
        model.addAttribute("consultation", c);

        var suggestions = aiAssistantService.suggestTreatment(symptoms.trim());
        if (suggestions.size() == 1 && suggestions.get(0).contains("Pas de suggestion")) {
            model.addAttribute("error", "Aucune suggestion trouvée pour '" + symptoms + "'. Essayez: grippe, fièvre, etc.");
        } else {
            model.addAttribute("suggestions", suggestions);
            flash.addFlashAttribute("succes", "Suggestion IA générée!");
        }
        return "consultations/ai-suggest";
    }

// ── Certificat d'Absence ──────────────────────────────────────────────────
    @GetMapping("/{id}/certificat")
    public String certificat(@PathVariable String id, Model model) {
        var c = consultationService.findById(id);
        model.addAttribute("consultation", c);
        model.addAttribute("patient", c.getRendezVous().getPatient());
        model.addAttribute("medecin", c.getRendezVous().getMedecin());
        model.addAttribute("today", LocalDate.now());
        return "consultations/certificat";
    }
}

