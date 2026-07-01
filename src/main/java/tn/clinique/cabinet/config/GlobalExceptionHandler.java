package tn.clinique.cabinet.config;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import tn.clinique.cabinet.exceptions.CabinetException;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CabinetException.class)
    public String handleCabinetException(CabinetException ex, Model model) {
        model.addAttribute("erreur", ex.getMessage());
        return "error";
    }

    @ExceptionHandler(Exception.class)
    public String handleGenericException(Exception ex, Model model) {
        model.addAttribute("erreur", "Erreur inattendue : " + ex.getMessage());
        return "error";
    }
}
