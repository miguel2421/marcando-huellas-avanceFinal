package com.example.huellas.controller;
import com.example.huellas.modelo.Contacto;
import com.example.huellas.service.ContactoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/contacto")
public class ContactoController {

    private final ContactoService contactoService;

    public ContactoController(ContactoService contactoService) {
        this.contactoService = contactoService;
    }

    @GetMapping
    public String formulario(Model model) {
        if (!model.containsAttribute("contacto")) {
            model.addAttribute("contacto", new Contacto());
        }
        return "contacto";
    }

    @PostMapping("/enviar")
    public String enviar(@Valid @ModelAttribute("contacto") Contacto contacto,
                         BindingResult resultado,
                         RedirectAttributes redirect) {

        if (resultado.hasErrors()) {
            return "contacto";
        }

        contactoService.guardar(contacto);

        redirect.addFlashAttribute("enviado", true);
        redirect.addFlashAttribute("nombreEnviado", contacto.getNombre());
        return "redirect:/contacto";
    }
}