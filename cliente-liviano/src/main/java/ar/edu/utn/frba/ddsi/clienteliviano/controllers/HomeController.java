package ar.edu.utn.frba.ddsi.clienteliviano.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    @GetMapping("/")
    public String index(){
        return "publico/index";
    }

}
