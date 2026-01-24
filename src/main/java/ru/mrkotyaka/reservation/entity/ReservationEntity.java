package ru.mrkotyaka.reservation.entity;

import jakarta.persistence.*;
import lombok.*;
import ru.mrkotyaka.reservation.domain.ReservationStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "reservations")
public class ReservationEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    Long userId;

    @Column(name = "room_id")
    int roomId;

    @Column(name = "reservation_start_date")
    LocalDate reservationStartDate;

    @Column(name = "reservation_end_date")
    LocalDate reservationEndDate;

    @Column(name = "status")
    ReservationStatus status;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
}
