package ru.mrkotyaka.reservation.dto;

import lombok.*;

import java.time.LocalDate;

//@Getter
//@Setter
//@ToString
//@AllArgsConstructor
//@NoArgsConstructor
//public class RequestDTO {
//    private Long userId;
//    private Long roomNumber;
//    private String customerName;
//    private String customerLastname;
//    private String customerNickname;
//    private String phone;
//    private String email;
//    private LocalDate reservationStartDate;
//    private LocalDate reservationEndDate;
//}

public record RequestDTO(
        Long userId,
        Long roomNumber,
        String customerName,
        String customerLastname,
        String customerNickname,
        String phone,
        String email,
        LocalDate reservationStartDate,
        LocalDate reservationEndDate
) {}