package com.pacsonmusicschool.backend.user.student;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pacsonmusicschool.backend.common.exception.BusinessRuleException;
import com.pacsonmusicschool.backend.common.exception.ConflictException;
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

    // First check validation, then if an adult is already trying to add another adult student. 
    @Transactional
    public StudentResponseDTO createStudent(Integer accountId, StudentRequestDTO request) {
        validateCombination(request.relationship(), request.ageGroup());
        
        if (request.relationship() == Relationship.SELF && studentRepository.existsByAccountIdAndRelationship(accountId, Relationship.SELF)) {
            throw new ConflictException("This account already has a student with relationship SELF");
        }

        //findById will work after Julie writes the accountRepository. For now, we can assume the account exists and is valid.
        Student student = new Student();
        student.setAccount(accountRepository.findById(accountId).orElseThrow(() -> new NotFoundException("Account not found")));
        student.setFirstName(request.firstName());
        student.setLastName(request.lastName());
        student.setRelationship(request.relationship());
        student.setAgeGroup(request.ageGroup());
        return toDTO(studentRepository.save(student));
    }

    //Order here is find(404 if not yours), validate(422 if invalid), update
    @Transactional
    public StudentResponseDTO updateStudent(Integer accountId, Integer studentId, StudentUpdateRequestDTO request) {
        Student student = findOwnedStudent(accountId, studentId);
        validateCombination(student.getRelationship(), request.ageGroup());
        student.setFirstName(request.firstName());
        student.setLastName(request.lastName());
        student.setAgeGroup(request.ageGroup());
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
        findOwnedStudent(accountId, studentId).setActive(false);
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
            throw new BusinessRuleException("Self relationship must have age group ADULT");
        }
        if (relationship == Relationship.DEPENDENT && ageGroup == AgeGroup.ADULT) {
            throw new BusinessRuleException("Dependent relationship cannot have age group ADULT");
        }
    }

}

