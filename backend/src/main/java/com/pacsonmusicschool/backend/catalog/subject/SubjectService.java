package com.pacsonmusicschool.backend.catalog.subject;

import com.pacsonmusicschool.backend.catalog.room.Room;
import com.pacsonmusicschool.backend.catalog.room.RoomService;
import com.pacsonmusicschool.backend.catalog.subject.DTOs.SubjectRequestDTO;
import com.pacsonmusicschool.backend.catalog.subject.DTOs.SubjectResponseDTO;
import com.pacsonmusicschool.backend.catalog.subject.DTOs.SubjectUpdateDTO;
<<<<<<< HEAD
import com.pacsonmusicschool.backend.common.exception.BusinessRuleException;
=======
>>>>>>> 82e8b30 (Subject & Room features #1.)
import com.pacsonmusicschool.backend.common.exception.NotFoundException;
import com.pacsonmusicschool.backend.common.exception.builder.ErrorCode;
import com.pacsonmusicschool.backend.utilities.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SubjectService {
    private final SubjectRepository repo;
    private final SubjectMapper mapper;
    private final RoomService roomService;

    public SubjectService(SubjectRepository repo, RoomService roomService, SubjectMapper mapper) {
        this.repo = repo;
        this.mapper = mapper;
        this.roomService = roomService;
    }

    // GET ALL
    public List<SubjectResponseDTO> findAllSubjects() {
        List<Subject> subjects = repo.findAll();
        return subjects.stream().map(mapper::toResponseDTO).collect(Collectors.toList());
    }

    // GET BY ID
    public SubjectResponseDTO findSubjectById(Long id) {
        Subject subject = repo.findById(id).orElseThrow(() -> new NotFoundException(ErrorCode.ENTITY_NOT_FOUND, "Subject not found: " + id));
        return mapper.toResponseDTO(subject);
    }

    // GET BY NAME
   public SubjectResponseDTO findSubjectByName(String name) {
        Subject subject = repo.findByName(name).orElseThrow(() -> new NotFoundException(ErrorCode.ENTITY_NOT_FOUND, "Subject not found: " + name));
       return mapper.toResponseDTO(subject);
    }

    // CREATE
    @Transactional
    public SubjectResponseDTO createSubject(SubjectRequestDTO subjectDTO) {

        Subject subject = new Subject(
                StringUtils.capitalize(subjectDTO.getName()),
                subjectDTO.getDescription()
        );
        if (subjectDTO.getRequiredRoom() != null) {
            Room room = roomService.findRoomById(Long.valueOf(subjectDTO.getRequiredRoom()));
            subject.setRequiredRoom(room);
        }
        Subject createdSubject = repo.save(subject);
        return mapper.toResponseDTO(createdSubject);
    }

    // UPDATE
    public SubjectResponseDTO updateSubject(SubjectUpdateDTO subjectDTO) {
        Long id = subjectDTO.getId();
        Subject subject = repo.findById(id).orElseThrow(() -> new NotFoundException(ErrorCode.ENTITY_NOT_FOUND, "Subject not found: " + id));
        if (subjectDTO.getRequiredRoomId() != null) {
            Room room = roomService.findRoomById(Long.valueOf(subjectDTO.getRequiredRoomId()));
<<<<<<< HEAD
            if(!room.getActive()){
                throw new BusinessRuleException(ErrorCode.ENTITY_INACTIVE, "Room " + room.getName() + "is not active.");
            }
=======
>>>>>>> 82e8b30 (Subject & Room features #1.)
            subject.setRequiredRoom(room);
        }
        subject.setName(StringUtils.capitalize(subjectDTO.getName()));
        subject.setDescription(subjectDTO.getDescription());

        repo.save(subject);
<<<<<<< HEAD
=======

        return mapper.toResponseDTO(subject);
    }
    // SWITCH ACTIVE / INACTIVE
    public SubjectResponseDTO switchSubjectActive(Long id, Boolean active) {
        Subject subject = repo.findById(id).orElseThrow(() -> new NotFoundException(ErrorCode.ENTITY_NOT_FOUND, "Subject not found: " + id));
        subject.setActive(active);
        repo.save(subject);
        return mapper.toResponseDTO(subject);
    }
>>>>>>> 82e8b30 (Subject & Room features #1.)

        return mapper.toResponseDTO(subject);
    }
    // PATCH SWITCH ACTIVE / INACTIVE
    public SubjectResponseDTO switchSubjectActive(Long id, Boolean active) {
        Subject subject = repo.findById(id).orElseThrow(() -> new NotFoundException(ErrorCode.ENTITY_NOT_FOUND, "Subject not found: " + id));
        subject.setActive(active);
        repo.save(subject);
        return mapper.toResponseDTO(subject);
    }
}




