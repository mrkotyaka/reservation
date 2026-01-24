package ru.mrkotyaka.reservation.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.mrkotyaka.reservation.dto.RequestDTO;
import ru.mrkotyaka.reservation.dto.ResponseDTO;
import ru.mrkotyaka.reservation.service.ReservationService;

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
    public ResponseDTO getReservationById(@PathVariable("id") Long id) {
        return reservationService.findById(id);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ResponseDTO>> getReservationByUserId(@PathVariable("userId") Long userId) {
        return ResponseEntity.status(HttpStatus.OK)
                .header("Access-Control-Allow-Origin", "*")
                .body(reservationService.findByUserId(userId));
//        return reservationService.getReservationByUserId(userId);
    }

    @PostMapping
    public ResponseEntity<ResponseDTO> createReservation(@RequestBody RequestDTO reservationToCreate) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reservationService.save(reservationToCreate));
    }
}
