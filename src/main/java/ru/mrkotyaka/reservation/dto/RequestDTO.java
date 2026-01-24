package ru.mrkotyaka.reservation.dto;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class RequestDTO {
    Long userId;
    LocalDate reservationStartDate;
    LocalDate reservationEndDate;
}
//public record ReservationRequestDTO(Long userId, LocalDate reservationStartDate, LocalDate reservationEndDate) {}