package com.pacsonmusicschool.backend.user.student;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pacsonmusicschool.backend.common.exception.NotFoundException;
import com.pacsonmusicschool.backend.user.student.StudentResponseDTO;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;

    @Transactional(readOnly = true)
    public List<StudentResponseDTO> getStudentsByAccountId(Integer accountId) {
        List<Student> students = studentRepository.findByAccountId(accountId);
        return students.stream()
                .map(student -> new StudentResponseDTO(
                        student.getId(),
                        student.getFirstName(),
                        student.getLastName(),
                        student.getRelationship(),
                        student.getAgeGroup(),
                        student.isActive()
                ))
                .toList();
    }

    private Student findOwnedStudent(Integer accountId, Integer studentId) {
        return studentRepository.findByIdAndAccountId(studentId, accountId)
        .orElseThrow(() -> new NotFoundException("Student not found"));
    }

}

//Deactivating a student is started from enrolment, not from user. 
// EnrolmentService cancels the student's enrolments, triggers refunds where eligible, then calls StudentService.deactivate. 
// user never depends on enrolment or payment. 
// The frontend shows a warning first, using a preview call that returns how many enrolments would be canceled.
//Keeps all all cancel-and-refund logic in one place
// the endpoint for "deactivate student" lives in the enrolment package 
// or Flag only: deactivate(student) flips active to false. Her two enrolments are still there. A separate step, called by the frontend or a scheduled job, must find them and cancel and refund them. 
// If that second step fails, Lea is inactive but still booked and still paid. That inconsistent state is the risk.