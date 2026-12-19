package com.pacsonmusicschool.backend.user.student;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pacsonmusicschool.backend.common.exception.NotFoundException;
import com.pacsonmusicschool.backend.user.account.AccountRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;
    private final AccountRepository accountRepository;

    @Transactional(readOnly = true)
    public List<StudentResponseDTO> getStudentsByAccountId(Integer accountId) {
        return studentRepository.findByAccountId(accountId).stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public StudentResponseDTO getStudentById(Integer accountId, Integer studentId) {
        Student student = findOwnedStudent(accountId, studentId);
        return toDTO(student);
    }

    @Transactional
    public StudentResponseDTO createStudent(Integer accountId, StudentRequestDTO request) {
        validateCombination(request.relationship(), request.ageGroup());

        //it will work when account is written by Julie
        
        if (request.relationship() == Relationship.SELF && studentRepository.existsByAccountIdAndRelationship(accountId, Relationship.SELF)) {
            throw new IllegalArgumentException("An account can only have one student with relationship SELF");
        }


        Student student = new Student();
        student.accountRepository.setaccountId(accountId);
        student.setFirstName(request.firstName());
        student.setLastName(request.lastName());
        student.setRelationship(request.relationship());
        student.setAgeGroup(request.ageGroup());
        student.setActive(true);
        return toDTO(studentRepository.save(student));
    }

    @Transactional
    public StudentResponseDTO updateStudent(Integer accountId, Integer studentId, StudentRequestDTO request) {
        Student student = findOwnedStudent(accountId, studentId);
        student.setFirstName(request.firstName());
        student.setLastName(request.lastName());
        student.setAgeGroup(request.ageGroup());
        validateCombination(student.getRelationship(), student.getAgeGroup());
        return toDTO(student);
    }

    // Deactivating a student is started from enrolment, not from user. 
    // EnrolmentService cancels the student's enrolments, triggers refunds where eligible, then calls StudentService.deactivate. 
    // user never depends on enrolment or payment. 
    // The frontend shows a warning first, using a preview call that returns how many enrolments would be canceled.
    // Keeps all all cancel-and-refund logic in one place
    // the endpoint for "deactivate student" lives in the enrolment package 
    // or Flag only: deactivate(Lea) flips active to false. Her two enrolments are still there. A separate step, called by the frontend or a scheduled job, must find them and cancel and refund them. 
    // If that second step fails, Lea is inactive but still booked and still paid. That inconsistent state is the risk.
    @Transactional
    public void deactivateStudent(Integer accountId, Integer studentId) {
        Student student = findOwnedStudent(accountId, studentId);
        student.setActive(false);
        toDTO(studentRepository.save(student));
    }


    private Student findOwnedStudent(Integer accountId, Integer studentId) {
        return studentRepository.findByIdAndAccountId(studentId, accountId)
        .orElseThrow(() -> new NotFoundException("Student not found"));
    }

    private StudentResponseDTO toDTO(Student student) {
        return new StudentResponseDTO(
                student.getId(),
                student.getFirstName(),
                student.getLastName(),
                student.getRelationship(),
                student.getAgeGroup(),
                student.isActive()
        );
    }

    private void validateCombination(Relationship relationship, AgeGroup ageGroup) {
        if (relationship == Relationship.SELF && ageGroup != AgeGroup.ADULT) {
            throw new IllegalArgumentException("Self relationship must have age group ADULT");
        }
        if (relationship == Relationship.DEPENDENT && ageGroup == AgeGroup.ADULT) {
            throw new IllegalArgumentException("Dependent relationship cannot have age group ADULT");
        }
    }

}

