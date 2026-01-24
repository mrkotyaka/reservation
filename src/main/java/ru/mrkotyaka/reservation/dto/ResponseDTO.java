package ru.mrkotyaka.reservation.dto;

import lombok.*;
import ru.mrkotyaka.reservation.domain.ReservationStatus;

import java.time.LocalDate;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ResponseDTO {
    private Long reservationId;
    private Long roomNumber;
    private String customerNickname;
    private LocalDate reservationStartDate;
    private LocalDate reservationEndDate;
    private ReservationStatus reservationStatus;
}

//public record ResponseDTO(
//        Long reservationId,
//        Long roomNumber,
//        String customerNickname,
//        LocalDate reservationStartDate,
//        LocalDate reservationEndDate,
//        ReservationStatus reservationStatus
//) {}