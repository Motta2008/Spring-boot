package com.sena.spring.controller;

import java.util.Locale;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@Controller
public class FormularioController {

    @GetMapping({"/", "/formulario"})
    public String mostrarFormulario(
            Model model,
            Locale locale,
            @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage
    ) {
        String localeTag = locale.toLanguageTag();
        String idiomaDetectado = "en".equalsIgnoreCase(locale.getLanguage()) ? "English" : "Español";

        model.addAttribute("apiEndpoint", "/api/productos");
        model.addAttribute("localeTag", localeTag);
        model.addAttribute("idiomaDetectado", idiomaDetectado);
        model.addAttribute(
                "acceptLanguageHeader",
                StringUtils.hasText(acceptLanguage) ? acceptLanguage : localeTag
        );
        return "Formulario";
    }
}
