package com.pacsonmusicschool.backend.catalog.room;

import com.pacsonmusicschool.backend.catalog.subject.DTOs.SubjectResponseDTO;
import com.pacsonmusicschool.backend.common.exception.builder.ErrorCode;
import org.mapstruct.Mapping;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/v1/room")
public class RoomController {
    private final RoomService service;

    public RoomController(RoomService service) {
        this.service = service;
    }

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
    @PostMapping()
    public ResponseEntity<Room> createRoom(@RequestParam String name) {
        Room newRoom = service.createRoom(name);
        return ResponseEntity.ok().body(newRoom);
    }

    // ACTIVE / INACTIVE
    @PatchMapping()
    ResponseEntity<Room> switchSubjectActive(@RequestParam Long id, @RequestParam Boolean active) {
        Room room = service.switchRoomActive(id, active);
        return ResponseEntity.ok().body(room);
    }
}
