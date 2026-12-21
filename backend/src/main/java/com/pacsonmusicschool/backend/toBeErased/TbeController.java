package com.pacsonmusicschool.backend.toBeErased;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/v1/tbe")
@RequiredArgsConstructor
@Getter
public class TbeController {
    private final TbeService tbeService;

    @GetMapping
    public List<Tbe> tbe() {        
        return tbeService.findAll();
    }

    @GetMapping("/insert") 
    public List<Tbe> insert() {
        Tbe tbe = new Tbe();
        String date = DateTimeFormatter.ISO_LOCAL_DATE.format(LocalDate.of(2018, 3, 9));  
        tbe.setName("tbe_" + date);
        tbeService.save(tbe);
  
        tbe.setName("tbe_insert");
        tbeService.save(tbe);
        
        return tbeService.findAll();
    }
}
