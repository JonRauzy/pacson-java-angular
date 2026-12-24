package com.pacsonmusicschool.backend.catalog.room;

<<<<<<< HEAD
import com.pacsonmusicschool.backend.catalog.subject.DTOs.SubjectResponseDTO;
import com.pacsonmusicschool.backend.common.exception.builder.ErrorCode;
import org.mapstruct.Mapping;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

=======
import org.mapstruct.Mapping;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

>>>>>>> 82e8b30 (Subject & Room features #1.)

@RestController
@RequestMapping("/api/v1/room")
public class RoomController {
    private final RoomService service;

    public RoomController(RoomService service) {
        this.service = service;
    }

<<<<<<< HEAD
    // GET
    @GetMapping()
    public List<Room> findAllRooms() {
        return service.findAllRooms();
    }

    // GET ROOM BY ID
    @GetMapping("/{id}")
    public ResponseEntity<Room> findRoomById(@PathVariable Long id) {
        Room room = service.findRoomById(id);
        return ResponseEntity.ok().body(room);
    }

    // CREATE
=======

// CREATE
>>>>>>> 82e8b30 (Subject & Room features #1.)
    @PostMapping()
    public ResponseEntity<Room> createRoom(@RequestParam String name) {
        Room newRoom = service.createRoom(name);
        return ResponseEntity.ok().body(newRoom);
    }
<<<<<<< HEAD

    // ACTIVE / INACTIVE
    @PatchMapping()
    ResponseEntity<Room> switchSubjectActive(@RequestParam Long id, @RequestParam Boolean active) {
        Room room = service.switchRoomActive(id, active);
        return ResponseEntity.ok().body(room);
    }
=======
>>>>>>> 82e8b30 (Subject & Room features #1.)
}
