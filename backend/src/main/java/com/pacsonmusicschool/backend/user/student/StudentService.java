// package com.pacsonmusicschool.backend.user.student;

// import java.util.List;

// import org.springframework.stereotype.Service;
// import org.springframework.transaction.annotation.Transactional;

// import com.pacsonmusicschool.backend.common.exception.BusinessRuleException;
// import com.pacsonmusicschool.backend.common.exception.ConflictException;
// import com.pacsonmusicschool.backend.common.exception.ErrorCode;
// import com.pacsonmusicschool.backend.common.exception.NotFoundException;
// import com.pacsonmusicschool.backend.user.account.Account;
// import com.pacsonmusicschool.backend.user.account.AccountRepository;

// import lombok.RequiredArgsConstructor;

// @Service
// @RequiredArgsConstructor
// public class StudentService {

//     private final StudentRepository studentRepository;
//     private final AccountRepository accountRepository;

//     @Transactional(readOnly = true)
//     public List<StudentResponseDTO> getStudentsByAccountId(Integer accountId) {
//         return studentRepository.findByAccountId(accountId).stream()
//                 .map(this::toDTO)
//                 .toList();
//     }

//     @Transactional(readOnly = true)
//     public StudentResponseDTO getStudentById(Integer accountId, Integer studentId) {
//         Student student = findOwnedStudent(accountId, studentId);
//         return toDTO(student);
//     }

//     // First validate, then check if account exists,  then if an adult is already trying to add another adult student. 

//     @Transactional
//     public StudentResponseDTO createStudent(Integer accountId, StudentRequestDTO request) {
//         validateCombination(request.relationship(), request.ageGroup());
//         //TODO: needs AccountRepository (Julie)
//         // Account account = accountRepository.findById(accountId).orElseThrow(() -> new NotFoundException(ErrorCode.ACCOUNT_NOT_FOUND, "Account not found"));

//         if (request.relationship() == Relationship.SELF && studentRepository.existsByAccountIdAndRelationship(accountId, Relationship.SELF)) {
//             throw new ConflictException(ErrorCode.STUDENT_SELF_ALREADY_EXISTS, "An adult student with SELF relationship already exists for this account");
//         }

        
//         Student student = new Student();
//         //student.setAccount(account);
//         student.setFirstName(request.firstName());
//         student.setLastName(request.lastName());
//         student.setRelationship(request.relationship());
//         student.setAgeGroup(request.ageGroup());
//         return toDTO(studentRepository.save(student));
//     }

//     //Order here is find(404 if not yours), validate(422 if invalid), update
//     @Transactional
//     public StudentResponseDTO updateStudent(Integer accountId, Integer studentId, StudentUpdateRequestDTO request) {
//         Student student = findOwnedStudent(accountId, studentId);
//         validateCombination(student.getRelationship(), request.ageGroup());
//         student.setFirstName(request.firstName());
//         student.setLastName(request.lastName());
//         student.setAgeGroup(request.ageGroup());
//         return toDTO(student);
//     }

//     /**
//      * Marks a student as inactive. The row is kept (soft delete), because enrolments
//      * and payments still refer to it.
//      *
//      * This method only flips the flag. Controllers do not call it directly. Flow:
//      * 1. The frontend asks enrolment for a preview ("2 enrolments will be canceled")
//      *    and shows a warning.
//      * 2. The user confirms. EnrolmentService cancels the student's enrolments and
//      *    triggers refunds where eligible.
//      * 3. EnrolmentService then calls this method, inside the same transaction, so
//      *    we never end with a student who is inactive but still booked and paid.
//      *
//      * Why not call enrolment from here: user must not depend on enrolment or payment
//      * (flow: payment -> enrolment -> scheduling -> catalog).
//      *
//      * Safe to call twice (second call changes nothing).
//      * Throws NotFoundException if the student does not exist or belongs to another account.
//      */
//     @Transactional
//     public void deactivateStudent(Integer accountId, Integer studentId) {
//         findOwnedStudent(accountId, studentId).setActive(false);
//     }


//     private Student findOwnedStudent(Integer accountId, Integer studentId) {
//         return studentRepository.findByIdAndAccountId(studentId, accountId)
//         .orElseThrow(() -> new NotFoundException(ErrorCode.STUDENT_NOT_FOUND, "Student not found or does not belong to this account"));
//     }

//     private StudentResponseDTO toDTO(Student student) {
//         return new StudentResponseDTO(
//                 student.getId(),
//                 student.getFirstName(),
//                 student.getLastName(),
//                 student.getRelationship(),
//                 student.getAgeGroup(),
//                 student.isActive()
//         );
//     }

//     private void validateCombination(Relationship relationship, AgeGroup ageGroup) {
//         if (relationship == Relationship.SELF && ageGroup != AgeGroup.ADULT) {
//             throw new BusinessRuleException(ErrorCode.STUDENT_SELF_MUST_BE_ADULT, "Self relationship must have age group ADULT");
//         }
//         if (relationship == Relationship.DEPENDENT && ageGroup == AgeGroup.ADULT) {
//             throw new BusinessRuleException(ErrorCode.STUDENT_DEPENDENT_CANNOT_BE_ADULT, "Dependent relationship cannot have age group ADULT");
//         }
//     }

// }

