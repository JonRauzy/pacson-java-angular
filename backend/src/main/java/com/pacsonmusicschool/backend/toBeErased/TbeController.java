package com.pacsonmusicschool.backend.toBeErased;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/v1/tbe")
@RequiredArgsConstructor
@Getter
public class TbeController {
    private final TbeService tbeService;

    @GetMapping
    public List<Tbe> tbe() {

        // TEST //
        // List<Tbe> tbeList = new ArrayList<>();
        // for (int i = 0; i < 10; i++) {
        //     Tbe tbe = new Tbe();
        //     tbe.setId((long) (i + 1));
        //     tbe.setName("tbe_" + i);
        //     tbeList.add(tbe);
        // }
        // return tbeList;
        // TEST //
        
        return tbeService.findAll();
    }

    @GetMapping("/insert") 
    public List<Tbe> insert() {
        Tbe tbe = new Tbe();
  
        tbe.setName("tbe_insert");
        tbeService.save(tbe);
        
        return tbeService.findAll();
    }
}
