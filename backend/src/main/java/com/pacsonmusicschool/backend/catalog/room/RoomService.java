package com.pacsonmusicschool.backend.catalog.room;
<<<<<<< HEAD
import com.pacsonmusicschool.backend.catalog.subject.DTOs.SubjectResponseDTO;
import com.pacsonmusicschool.backend.catalog.subject.Subject;
=======
>>>>>>> 82e8b30 (Subject & Room features #1.)
import com.pacsonmusicschool.backend.common.exception.NotFoundException;
import com.pacsonmusicschool.backend.common.exception.builder.ErrorCode;
import com.pacsonmusicschool.backend.utilities.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

<<<<<<< HEAD
import java.util.List;

=======
>>>>>>> 82e8b30 (Subject & Room features #1.)
@Service
public class RoomService {

    private final RoomRepository repo;

    public RoomService(RoomRepository repo){
        this.repo = repo;
    }
<<<<<<< HEAD
    // GET
    public List<Room> findAllRooms(){
        return repo.findAll();
    }
=======
>>>>>>> 82e8b30 (Subject & Room features #1.)

    // GET
    public Room findRoomById(Long id){
        return repo.findById(id).orElseThrow(() -> new NotFoundException(ErrorCode.ENTITY_NOT_FOUND, "Room not found: " + id));
    }

    // CREATE
    public Room createRoom(String name) {
        Room room = new Room( StringUtils.capitalize(name));
        return repo.save(room);
    }
<<<<<<< HEAD
    // ACTIVE / INACTIVE
    public Room switchRoomActive(Long id, Boolean active){
        Room room = repo.findById(id).orElseThrow(() -> new NotFoundException(ErrorCode.ENTITY_NOT_FOUND, "Room not found: " + id));
        room.setActive(active);
        repo.save(room);
        return room;
    }
=======

>>>>>>> 82e8b30 (Subject & Room features #1.)
}
