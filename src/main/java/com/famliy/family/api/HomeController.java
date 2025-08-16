package com.famliy.family.api;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;



@RestController
public class HomeController { 
    @GetMapping("/")
    public String helloString() {
        return "Family Property API is runnig";
    }
    

}
