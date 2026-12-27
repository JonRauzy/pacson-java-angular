package com.pacsonmusicschool.backend.catalog.room;
import com.pacsonmusicschool.backend.catalog.subject.DTOs.SubjectResponseDTO;
import com.pacsonmusicschool.backend.catalog.subject.Subject;
import com.pacsonmusicschool.backend.common.exception.NotFoundException;
import com.pacsonmusicschool.backend.common.exception.builder.ErrorCode;
import com.pacsonmusicschool.backend.utilities.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RoomService {

    private final RoomRepository repo;

    public RoomService(RoomRepository repo){
        this.repo = repo;
    }
    // GET
    public List<Room> findAllRooms(){
        return repo.findAll();
    }

    // GET
    public Room findRoomById(Long id){
        return repo.findById(id).orElseThrow(() -> new NotFoundException(ErrorCode.ENTITY_NOT_FOUND, "Room not found: " + id));
    }

    // CREATE
    public Room createRoom(String name) {
        Room room = new Room( StringUtils.capitalize(name));
        return repo.save(room);
    }
    // ACTIVE / INACTIVE
    public Room switchRoomActive(Long id, Boolean active){
        Room room = repo.findById(id).orElseThrow(() -> new NotFoundException(ErrorCode.ENTITY_NOT_FOUND, "Room not found: " + id));
        room.setActive(active);
        repo.save(room);
        return room;
    }
}
