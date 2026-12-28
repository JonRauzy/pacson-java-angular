package com.pacsonmusicschool.backend.user.teacher;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;

import com.pacsonmusicschool.backend.user.teacher.DTOs.CreateTeacherRequestDTO;
import com.pacsonmusicschool.backend.user.teacher.DTOs.TeacherResponseDTO;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/teachers")
@RequiredArgsConstructor
public class TeacherController {

    private final TeacherService teacherService;

    //GET /api/v1/teachers list all teachers
    @GetMapping
    public List<TeacherResponseDTO> findAllTeachers() {
        return teacherService.findAllTeachers();
    }

    //GET /api/v1/teacherId
    @GetMapping("/{teacherId}")
    public TeacherResponseDTO findTeacherById(@PathVariable Long teacherId) {
        return teacherService.findTeacherById(teacherId);
    }

    //POST /api/v1/?
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TeacherResponseDTO createTeacher (@Valid @RequestBody CreateTeacherRequestDTO request) {
        return teacherService.createTeacher(request);
    }

}
