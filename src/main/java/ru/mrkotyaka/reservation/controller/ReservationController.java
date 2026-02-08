package ru.mrkotyaka.reservation.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.mrkotyaka.reservation.dto.RequestDTO;
import ru.mrkotyaka.reservation.dto.ResponseDTO;
import ru.mrkotyaka.reservation.dto.RoomDTO;
import ru.mrkotyaka.reservation.entity.ReservationEntity;
import ru.mrkotyaka.reservation.entity.RoomEntity;
import ru.mrkotyaka.reservation.service.ReservationService;

import java.time.LocalDate;
import java.util.List;


@RestController
@RequestMapping("/api/v1/reservation")
public class ReservationController {

    private static final Logger log = LoggerFactory.getLogger(ReservationController.class);
    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping
    public List<ResponseDTO> getAllReservations() {
        return reservationService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseDTO> getReservationById(@PathVariable("id") Long id) {
//        return reservationService.findById(id)
//                .map(ResponseEntity::ok)
//                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build()); //.notFound().build());

        // Сервис либо вернет объект, либо выбросит EntityNotFoundException
        ResponseDTO response = reservationService.findById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ResponseDTO>> getReservationByUserId(@PathVariable("userId") Long сustomerId) {
        return ResponseEntity.status(HttpStatus.OK)
                .header("Access-Control-Allow-Origin", "*")
                .body(reservationService.findByCustomerId(сustomerId));
//        return reservationService.getReservationByUserId(userId);
    }

    @GetMapping("/nick/{nickname}")
    public ResponseEntity<List<ResponseDTO>> getReservationByNickname(@PathVariable("nickname") String nickname) {
        return ResponseEntity.status(HttpStatus.OK)
                .header("Access-Control-Allow-Origin", "*")
                .body(reservationService.findByCustomerNickname(nickname));
    }

    @GetMapping("/freerooms")
    public List<RoomDTO> getFreeRooms(@RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                                      @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return reservationService.getFreeRooms(startDate, endDate);
    }

    @PostMapping
    public ResponseEntity<ResponseDTO> createReservation(@RequestBody RequestDTO reservationToCreate) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reservationService.save(reservationToCreate));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseDTO> updateReservationById(@PathVariable Long id, @RequestBody RequestDTO reservationToUpdate) {
        log.info("Update reservation with id {}, reservationToUpdate = {}", id, reservationToUpdate);
        var updated = reservationService.updateReservationById(id, reservationToUpdate);
//        return ResponseEntity.status(HttpStatus.OK).body(updated);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReservation(@PathVariable Long id) {
        log.info("Delete reservation with id {}", id);
        reservationService.deleteReservationById(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<ResponseDTO> approveReservation(@PathVariable Long id) {
        log.info("Approve reservation with id {}", id);
        return ResponseEntity.ok(reservationService.approveReservationById(id));
    }
}
