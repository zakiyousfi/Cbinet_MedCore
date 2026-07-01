package tn.clinique.cabinet.controller;

import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import tn.clinique.cabinet.models.RendezVous;
import tn.clinique.cabinet.service.AgendaService;
import tn.clinique.cabinet.service.MedecinService;
import tn.clinique.cabinet.service.PatientService;

@Controller
@RequestMapping("/agenda")
public class AgendaController {

    private final AgendaService   agendaService;
    private final PatientService  patientService;
    private final MedecinService  medecinService;

    public AgendaController(AgendaService agendaService,
                             PatientService patientService,
                             MedecinService medecinService) {
        this.agendaService  = agendaService;
        this.patientService = patientService;
        this.medecinService = medecinService;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("rdvs",         agendaService.findAll());
        model.addAttribute("listeAttente", agendaService.getListeAttente());
        return "agenda/list";
    }

    @GetMapping("/nouveau")
    public String formulaire(Model model) {
        model.addAttribute("rdv",      new RendezVous());
        model.addAttribute("patients", patientService.findAll());
        model.addAttribute("medecins", medecinService.findAll());
        return "agenda/add";
    }

    @PostMapping("/nouveau")
    public String programmer(@RequestParam String patientId,
                             @RequestParam String medecinId,
                             @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime dateHeure,
                             @RequestParam String motif,
                             @RequestParam(defaultValue = "3") int priorite,
                             RedirectAttributes flash) {
        var patient = patientService.findById(patientId);
        var medecin = medecinService.findById(medecinId);
        
        try {
            RendezVous rdv = agendaService.programmer(patient, medecin, dateHeure, motif, priorite);

            if (rdv.getStatut().equals("EN_ATTENTE"))
                flash.addFlashAttribute("info",
                        "Créneau occupé — " + patient.getNomComplet() + " ajouté à la liste d'attente.");
            else
                flash.addFlashAttribute("succes", "Rendez-vous confirmé pour " + patient.getNomComplet());
        } catch (Exception e) {
            flash.addFlashAttribute("error", "Conflit d'horaire: " + e.getMessage() + " — Choisissez un autre créneau.");
        }

        return "redirect:/agenda";
    }

    @PostMapping("/{id}/confirmer")
    public String confirmer(@PathVariable String id, RedirectAttributes flash) {
        agendaService.confirmer(id);
        flash.addFlashAttribute("succes", "Rendez-vous confirmé.");
        return "redirect:/agenda";
    }

    @PostMapping("/{id}/annuler")
    public String annuler(@PathVariable String id, RedirectAttributes flash) {
        agendaService.annuler(id);
        flash.addFlashAttribute("succes", "Rendez-vous annulé. Liste d'attente mise à jour.");
        return "redirect:/agenda";
    }
}
