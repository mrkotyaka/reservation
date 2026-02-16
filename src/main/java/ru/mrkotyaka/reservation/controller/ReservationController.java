package ru.mrkotyaka.reservation.controller;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.mrkotyaka.reservation.dto.OnlyStringResponseDto;
import ru.mrkotyaka.reservation.dto.RequestDto;
import ru.mrkotyaka.reservation.dto.ResponseDto;
import ru.mrkotyaka.reservation.dto.RoomDto;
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
    public List<ResponseDto> getAllReservations() {
        return reservationService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseDto> getReservationById(@PathVariable("id") Long id) {
//        return reservationService.findById(id)
//                .map(ResponseEntity::ok)
//                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build()); //.notFound().build());

        // Сервис либо вернет объект, либо выбросит EntityNotFoundException
        ResponseDto response = reservationService.findById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ResponseDto>> getReservationByUserId(@PathVariable("userId") Long customerId) {
        return ResponseEntity.status(HttpStatus.OK)
                .header("Access-Control-Allow-Origin", "*")
                .body(reservationService.findByCustomerId(customerId));
//        return reservationService.getReservationByUserId(userId);
    }

    @GetMapping("/nick/{nickname}")
    public ResponseEntity<List<ResponseDto>> getReservationByNickname(@PathVariable("nickname") String nickname) {
        return ResponseEntity.status(HttpStatus.OK)
                .header("Access-Control-Allow-Origin", "*")
                .body(reservationService.findByCustomerNickname(nickname));
    }

    @GetMapping("/freerooms")
    public List<RoomDto> getFreeRooms(@RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                                      @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return reservationService.getFreeRooms(startDate, endDate);
    }

    @PostMapping
    public ResponseEntity<ResponseDto> createReservation(@RequestBody @Valid RequestDto reservationToCreate) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reservationService.save(reservationToCreate));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseDto> updateReservationById(@PathVariable Long id, @RequestBody @Valid RequestDto reservationToUpdate) {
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
    public ResponseEntity<ResponseDto> approveReservation(@PathVariable Long id) {
        log.info("Approve reservation with id {}", id);
        return ResponseEntity.ok(reservationService.approveReservationById(id));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<OnlyStringResponseDto> cancelReservation(@PathVariable Long id) {
        log.info("Canceling reservation with id {}", id);
        reservationService.cancelReservationById(id);
        var cancelReservation = new OnlyStringResponseDto("Reservation by id "+ id + " was canceled.");
        return ResponseEntity
                .ok(cancelReservation);
    }
}
