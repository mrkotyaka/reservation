package ru.mrkotyaka.reservation.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.springframework.format.annotation.DateTimeFormat;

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

public record RequestDto(

        @NotNull
        Long userId,

        @NotNull
        Long roomNumber,

        @NotNull
        String customerName,

        @NotNull
        String customerLastname,

        @NotNull
        String customerNickname,

        @Pattern(
                regexp = "^[0-9]{6,10}$",
                message = "Phone number must be 6–10 digits"
        )
        @NotNull
        String phone,

        @Email
        @NotNull
        String email,

        @NotNull
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        @FutureOrPresent
        LocalDate reservationStartDate,

        @NotNull
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        @FutureOrPresent
        LocalDate reservationEndDate
) {}