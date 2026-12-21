// package com.pacsonmusicschool.backend.user.student;

// import java.util.List;
// import java.util.Optional;

// import org.springframework.data.jpa.repository.JpaRepository;

// public interface StudentRepository extends JpaRepository<Student, Integer> {

//     Optional<Student> findByIdAndAccountId(Integer id, Integer accountId); //return 404 if student not found or does not belong to account

//     List<Student> findByAccountId(Integer accountId);

//     boolean existsByAccountIdAndRelationship(Integer accountId, Relationship relationship);

// }
