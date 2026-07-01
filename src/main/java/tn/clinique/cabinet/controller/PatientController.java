package tn.clinique.cabinet.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.clinique.cabinet.models.DossierMedical;
import tn.clinique.cabinet.models.Patient;
import tn.clinique.cabinet.models.PatientChronique;
import tn.clinique.cabinet.service.ConsultationService;
import tn.clinique.cabinet.service.MedecinService;
import tn.clinique.cabinet.service.PatientService;

@Controller
@RequestMapping("/patients")
public class PatientController {

    private final PatientService      patientService;
    private final ConsultationService consultationService;
    private final MedecinService      medecinService;

    public PatientController(PatientService patientService,
                             ConsultationService consultationService,
                             MedecinService medecinService) {
        this.patientService      = patientService;
        this.consultationService = consultationService;
        this.medecinService      = medecinService;
    }

    // ── Liste ─────────────────────────────────────────────────────────────────
    @GetMapping
    public String liste(@RequestParam(required = false) String recherche,
                        @RequestParam(required = false) String pathologie,
                        Model model) {
        if (recherche != null && !recherche.isBlank())
            model.addAttribute("patients", patientService.rechercher(recherche));
        else if (pathologie != null && !pathologie.isBlank())
            model.addAttribute("patients", patientService.rechercherParPathologie(pathologie));
        else
            model.addAttribute("patients", patientService.findAll());

        model.addAttribute("recherche",  recherche);
        model.addAttribute("pathologie", pathologie);
        return "patients/list";
    }

    // ── Création patient standard ─────────────────────────────────────────────
    @GetMapping("/nouveau")
    public String formulaireNouveau(Model model) {
        model.addAttribute("patient", new Patient());
        return "patients/add";
    }

    @PostMapping("/nouveau")
    public String creer(@Valid @ModelAttribute("patient") Patient patient,
                        BindingResult result,
                        RedirectAttributes flash) {
        if (result.hasErrors()) return "patients/add";
        patientService.enregistrer(patient);
        flash.addFlashAttribute("succes", "Patient " + patient.getNomComplet() + " enregistré.");
        return "redirect:/patients";
    }

    // ── Création patient chronique ────────────────────────────────────────────
    @GetMapping("/nouveau-chronique")
    public String formulaireChronique(Model model) {
        model.addAttribute("patient",  new PatientChronique());
        model.addAttribute("medecins", medecinService.findAll());
        return "patients/add-chronique";
    }

    @PostMapping("/nouveau-chronique")
    public String creerChronique(@Valid @ModelAttribute("patient") PatientChronique patient,
                                 BindingResult result,
                                 Model model,
                                 RedirectAttributes flash) {
        if (result.hasErrors()) {
            model.addAttribute("medecins", medecinService.findAll());
            return "patients/add-chronique";
        }
        patientService.enregistrer(patient);
        flash.addFlashAttribute("succes", "Patient chronique " + patient.getNomComplet() + " enregistré.");
        return "redirect:/patients";
    }

    // ── Édition ───────────────────────────────────────────────────────────────
    @GetMapping("/{id}/edit")
    public String formulaireEdit(@PathVariable String id, Model model) {
        model.addAttribute("patient", patientService.findById(id));
        return "patients/edit";
    }

    @PostMapping("/{id}/edit")
    public String modifier(@PathVariable String id,
                            @Valid @ModelAttribute("patient") Patient patient,
                            BindingResult result,
                            RedirectAttributes flash) {
        if (result.hasErrors()) return "patients/edit";
        Patient existant = patientService.findById(id);
        patient.setId(id);
        if (existant instanceof PatientChronique && !(patient instanceof PatientChronique)) {
        flash.addFlashAttribute("erreur", "Utilisez le formulaire dédié aux patients chroniques.");
        return "redirect:/patients/" + id;
        }
        patientService.mettreAJour(patient);
        flash.addFlashAttribute("succes", "Patient mis à jour.");
        return "redirect:/patients/" + id;
    }

    // ── Suppression ───────────────────────────────────────────────────────────
    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable String id, RedirectAttributes flash) {
        patientService.supprimer(id);
        flash.addFlashAttribute("succes", "Patient supprimé.");
        return "redirect:/patients";
    }

    // ── Dossier médical ───────────────────────────────────────────────────────
    @GetMapping("/{id}/dossier")
    public String dossier(@PathVariable String id, Model model) {
        Patient p = patientService.findById(id);
        DossierMedical d = patientService.getDossier(id);
        model.addAttribute("patient", p);
        model.addAttribute("dossier", d);
        model.addAttribute("consultations", consultationService.getHistoriquePatient(p));
        return "patients/dossier";
    }

    @PostMapping("/{id}/dossier")
    public String mettreAJourDossier(@PathVariable String id,
                                     @ModelAttribute DossierMedical dossier,
                                     @RequestParam(required = false) String nouvelleAllergie,
                                     @RequestParam(required = false) String nouvelAntecedent,
                                     RedirectAttributes flash) {
        DossierMedical existant = patientService.getDossier(id);
        existant.setPathologie(dossier.getPathologie());
        existant.setGroupeSanguin(dossier.getGroupeSanguin());
        if (nouvelleAllergie != null && !nouvelleAllergie.isBlank())
            existant.ajouterAllergie(nouvelleAllergie);
        if (nouvelAntecedent != null && !nouvelAntecedent.isBlank())
            existant.ajouterAntecedent(nouvelAntecedent);
        patientService.mettreAJourDossier(existant);
        flash.addFlashAttribute("succes", "Dossier mis à jour.");
        return "redirect:/patients/" + id + "/dossier";
    }

    // ── Vue détail patient ────────────────────────────────────────────────────
    @GetMapping("/{id}")
    public String detail(@PathVariable String id, Model model) {
        Patient p = patientService.findById(id);
        model.addAttribute("patient",      p);
        model.addAttribute("dossier",      patientService.getDossier(id));
        model.addAttribute("consultations",consultationService.getHistoriquePatient(p));
        model.addAttribute("ordonnances",  consultationService.getOrdonnancesPatient(p));
        return "patients/detail";
    }
}
