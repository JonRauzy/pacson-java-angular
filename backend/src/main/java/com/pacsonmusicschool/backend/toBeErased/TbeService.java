package com.pacsonmusicschool.backend.toBeErased;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Getter
@RequiredArgsConstructor
public class TbeService {

    private final TbeRepository tbeRepository;

    public List<Tbe> findAll() {
        return tbeRepository.findAll();
    }

    public void save(Tbe tbe) {
        tbeRepository.save(tbe);
    }
}
