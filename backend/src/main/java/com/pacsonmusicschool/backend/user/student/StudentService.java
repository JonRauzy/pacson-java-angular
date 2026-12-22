package com.pacsonmusicschool.backend.user.student;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pacsonmusicschool.backend.common.exception.BusinessRuleException;
import com.pacsonmusicschool.backend.common.exception.ConflictException;
import com.pacsonmusicschool.backend.common.exception.ErrorCode;
import com.pacsonmusicschool.backend.common.exception.NotFoundException;
import com.pacsonmusicschool.backend.user.account.Account;
import com.pacsonmusicschool.backend.user.account.AccountRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;
    private final AccountRepository accountRepository;

    @Transactional(readOnly = true)
    public List<StudentResponseDTO> findStudentsByAccountId(Long accountId) {
        return studentRepository.findByAccountId(accountId).stream()
                .map(this::toDTO)
                .toList();
    }
    
    @Transactional(readOnly = true)
    public StudentResponseDTO findStudentById(Long accountId, Long studentId) {
        Student student = findOwnedStudent(accountId, studentId);
        return toDTO(student);
    }

    // First validate, then check if account exists,  then if an adult is already trying to add another adult student. 

    @Transactional
    public StudentResponseDTO createStudent(Long accountId, StudentRequestDTO request) {
        Account account = accountRepository.findById(accountId).orElseThrow(() -> new NotFoundException(ErrorCode.ACCOUNT_NOT_FOUND, "Account not found"));

        if (request.studentType() == StudentType.ADULT && studentRepository.existsByAccountIdAndStudentType(accountId, StudentType.ADULT)) {
            throw new ConflictException(ErrorCode.STUDENT_ALREADY_EXISTS, "An adult student already exists for this account");
        }

        
        Student student = new Student();
        student.setAccount(account);
        if (request.studentType() == StudentType.ADULT) {
            student.setFirstName(account.getFirstName());
            student.setLastName(account.getLastName());
        } else {
            student.setFirstName(request.firstName());
            student.setLastName(request.lastName());
        }
        student.setStudentType(request.studentType());
        return toDTO(studentRepository.save(student));
    }

    // Order: find (404 if not yours), then update.
    // Names of an ADULT come from the account (see syncAdultNames), so only a CHILD is changed here.
    @Transactional
    public StudentResponseDTO updateStudent(Long accountId, Long studentId, StudentUpdateRequestDTO request) {
        Student student = findOwnedStudent(accountId, studentId);
        if (student.getStudentType() == StudentType.CHILD) {
            student.setFirstName(request.firstName());
            student.setLastName(request.lastName());
        }
        return toDTO(student);
    }

    /**
     * Copies the account names to the ADULT student of that account.
     *
     * Called by AccountService, inside the same transaction, right after an account name
     * changes. An account without an ADULT student (a parent who does not attend) has
     * nothing to update.
     */
    @Transactional
    public void syncAdultNames(Account account) {
        Optional<Student> adult = studentRepository.findByAccountIdAndStudentType(account.getId(), StudentType.ADULT);
        if (adult.isPresent()) {
            Student student = adult.get();
            student.setFirstName(account.getFirstName());
            student.setLastName(account.getLastName());
        }
    }


    /**
     * Marks a student as inactive. The row is kept (soft delete), because enrolments
     * and payments still refer to it.
     *
     * This method only flips the flag. Controllers do not call it directly. Flow:
     * 1. The frontend asks enrolment for a preview ("2 enrolments will be canceled")
     *    and shows a warning.
     * 2. The user confirms. EnrolmentService cancels the student's enrolments and
     *    triggers refunds where eligible.
     * 3. EnrolmentService then calls this method, inside the same transaction, so
     *    we never end with a student who is inactive but still booked and paid.
     *
     * Why not call enrolment from here: user must not depend on enrolment or payment
     * (flow: payment -> enrolment -> scheduling -> catalog).
     *
     * Safe to call twice (second call changes nothing).
     * Throws NotFoundException if the student does not exist or belongs to another account.
     */
    @Transactional
    public void deactivateStudent(Long accountId, Long studentId) {
        findOwnedStudent(accountId, studentId).setActive(false);
    }


    private Student findOwnedStudent(Long accountId, Long studentId) {
        return studentRepository.findByIdAndAccountId(studentId, accountId)
        .orElseThrow(() -> new NotFoundException(ErrorCode.STUDENT_NOT_FOUND, "Student not found or does not belong to this account"));
    }

    private StudentResponseDTO toDTO(Student student) {
        return new StudentResponseDTO(
                student.getId(),
                student.getFirstName(),
                student.getLastName(),
                student.getStudentType(),
                student.isActive()
        );
    }


}

