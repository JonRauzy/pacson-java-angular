package com.pacsonmusicschool.backend.catalog.subject;


import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/subject")
public class SubjectController {

    private final SubjectService service;
    private final SubjectService service;

    public SubjectController(SubjectService service) {
        this.service = service;
    }

    // GET ALL SUBJECTS
    @GetMapping
    public ResponseEntity<List<Subject>> findAllSubjects() {
        List<Subject> subjects = service.findAllSubjects();
        return ResponseEntity.ok().body(subjects);
    }

    // GET BASE SUBJECT BY ID (id)
    @GetMapping("/{id}")
    public ResponseEntity<Subject> findSubjectById(@PathVariable Long id) {
        Subject subject = service.findSubjectById(id);
        return ResponseEntity.ok().body(subject);
    }

    // UPDATE SUBJECT
    @PutMapping("/update")
    public ResponseEntity<Subject> updateSubject(@Valid @RequestBody Subject subject) {
        Subject updatedSubject = service.updateSubject(subject);
        return ResponseEntity.ok(updatedSubject);
    }
}




    // CREATE SUBJECT (object)
    // POST
    /*
    Body to sent.
    {
        "firstName": "Julie",
            "lastName": "Dupont",
            "email": "julie@test.com",
            "telephone": "0612345678",
            "role": "STUDENT",
            "privacyPolicyAcceptedAt": true,
            "privacyPolicyVersion": "1.0"
    }
    */
    @PostMapping("/create")
    public ResponseEntity<Subject> createSubject(@Valid @RequestBody SubjectRequestDTO subjectDTO) {
        Subject newSubject = service.createSubject(subjectDTO);
        // ResponseEntity.created(...)  => HTTP status 201 Created
        // URI.create("/api/v1/subject/" + created.getId()) => E.g. /api/v1/subject/42
        //.body(created) JSON DTO object.
        return ResponseEntity.created(URI.create("/api/v1/subject/" + newSubject.getId())).body(newSubject);
    }

    // UPDATE SUBJECT (object)


}
