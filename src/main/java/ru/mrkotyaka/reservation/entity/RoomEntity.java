package ru.mrkotyaka.reservation.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@ToString(exclude = "reservations")
//@AllArgsConstructor
@NoArgsConstructor
@Table(name = "rooms")
public class RoomEntity {
    @Id
    private Long id;
    private Integer flat;
    private String roomCategory;

    // Связь: Один клиент может иметь много бронирований
    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ReservationEntity> reservations = new ArrayList<>();

    public void addReservation(ReservationEntity reservation) {
        reservations.add(reservation);
        reservation.setRoom(this); // Устанавливаем обратную связь
    }
}
