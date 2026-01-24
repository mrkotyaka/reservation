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
    Long id;
    Long userId;
    int roomNumber;
    LocalDate reservationStartDate;
    LocalDate reservationEndDate;
    ReservationStatus reservationStatus;
}
//public record ReservationResponseDTO(Long id, Long userId, int roomId, LocalDate reservationStartDate, LocalDate reservationEndDate, ReservationStatus status) {}