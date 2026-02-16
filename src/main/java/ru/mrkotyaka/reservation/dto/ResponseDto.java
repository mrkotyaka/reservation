package ru.mrkotyaka.reservation.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;
import ru.mrkotyaka.reservation.entity.ReservationStatus;

import java.time.LocalDate;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ResponseDto {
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