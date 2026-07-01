package tn.clinique.cabinet.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.clinique.cabinet.enums.Specialite;
import tn.clinique.cabinet.models.Medecin;
import tn.clinique.cabinet.models.MedecinRemplacant;
import tn.clinique.cabinet.service.AgendaService;
import tn.clinique.cabinet.service.ConsultationService;
import tn.clinique.cabinet.service.MedecinService;

@Controller
@RequestMapping("/medecins")
public class MedecinController {

    private final MedecinService      medecinService;
    private final AgendaService       agendaService;
    private final ConsultationService consultationService;

    public MedecinController(MedecinService medecinService,
                              AgendaService agendaService,
                              ConsultationService consultationService) {
        this.medecinService      = medecinService;
        this.agendaService       = agendaService;
        this.consultationService = consultationService;
    }

    @GetMapping
    public String liste(@RequestParam(required = false) String recherche,
                        @RequestParam(required = false) Specialite specialite,
                        Model model) {
        if (recherche != null && !recherche.isBlank())
            model.addAttribute("medecins", medecinService.rechercher(recherche));
        else if (specialite != null)
            model.addAttribute("medecins", medecinService.findBySpecialite(specialite));
        else
            model.addAttribute("medecins", medecinService.findAll());

        model.addAttribute("specialites", Specialite.values());
        model.addAttribute("recherche",   recherche);
        model.addAttribute("specialite",  specialite);
        return "medecins/list";
    }

    @GetMapping("/nouveau")
    public String formulaireNouveau(Model model) {
        model.addAttribute("medecin",     new Medecin());
        model.addAttribute("specialites", Specialite.values());
        return "medecins/add";
    }

    @PostMapping("/nouveau")
    public String creer(@Valid @ModelAttribute("medecin") Medecin medecin,
                        BindingResult result, Model model, RedirectAttributes flash) {
        if (result.hasErrors()) {
            model.addAttribute("specialites", Specialite.values());
            return "medecins/add";
        }
        medecinService.enregistrer(medecin);
        flash.addFlashAttribute("succes", "Dr. " + medecin.getNomComplet() + " enregistré.");
        return "redirect:/medecins";
    }

    @GetMapping("/nouveau-remplacant")
    public String formulaireRemplacant(Model model) {
        model.addAttribute("medecin",     new MedecinRemplacant());
        model.addAttribute("medecins",    medecinService.findAll());
        model.addAttribute("specialites", Specialite.values());
        return "medecins/add-remplacant";
    }

    @PostMapping("/nouveau-remplacant")
    public String creerRemplacant(@Valid @ModelAttribute("medecin") MedecinRemplacant medecin,
                                   BindingResult result, Model model, RedirectAttributes flash) {
        if (result.hasErrors()) {
            model.addAttribute("medecins",    medecinService.findAll());
            model.addAttribute("specialites", Specialite.values());
            return "medecins/add-remplacant";
        }
        medecinService.enregistrer(medecin);
        flash.addFlashAttribute("succes", "Médecin remplaçant enregistré.");
        return "redirect:/medecins";
    }

    @GetMapping("/{id}/edit")
    public String formulaireEdit(@PathVariable String id, Model model) {
        model.addAttribute("medecin",     medecinService.findById(id));
        model.addAttribute("specialites", Specialite.values());
        return "medecins/edit";
    }

    @PostMapping("/{id}/edit")
    public String modifier(@PathVariable String id,
                            @Valid @ModelAttribute("medecin") Medecin medecin,
                            BindingResult result, Model model, RedirectAttributes flash) {
        if (result.hasErrors()) {
            model.addAttribute("specialites", Specialite.values());
            return "medecins/edit";
        }
        medecin.setId(id);
        medecinService.mettreAJour(medecin);
        flash.addFlashAttribute("succes", "Médecin mis à jour.");
        return "redirect:/medecins";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable String id, RedirectAttributes flash) {
        medecinService.supprimer(id);
        flash.addFlashAttribute("succes", "Médecin supprimé.");
        return "redirect:/medecins";
    }

    @GetMapping("/{id}/agenda")
    public String agenda(@PathVariable String id, Model model) {
        Medecin m = medecinService.findById(id);
        model.addAttribute("medecin",      m);
        model.addAttribute("rdvs",         agendaService.getAgendaMedecin(m));
        model.addAttribute("consultations",consultationService.getConsultationsMedecin(m));
        return "medecins/agenda";
    }
}
