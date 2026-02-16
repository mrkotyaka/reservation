package ru.mrkotyaka.reservation.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.mrkotyaka.reservation.entity.ReservationEntity;
import ru.mrkotyaka.reservation.entity.ReservationStatus;
import ru.mrkotyaka.reservation.entity.RoomEntity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<ReservationEntity, Long> {
    List<ReservationEntity> findByCustomerId(Long userId);

    @Query("""
                SELECT COUNT(r) > 0 FROM ReservationEntity r 
                WHERE r.room.id = :roomId 
                AND r.reservationStartDate < :newEnd 
                AND r.reservationEndDate > :newStart
            """)
    boolean hasOverlappingReservations(
            @Param("roomId") Long roomId,
            @Param("newStart") LocalDate newStart,
            @Param("newEnd") LocalDate newEnd
    );

    @Query("""
                SELECT DISTINCT r.room FROM ReservationEntity r 
                WHERE r.room NOT IN (
                    SELECT res.room FROM ReservationEntity res
                    WHERE res.reservationStartDate < :endDate 
                    AND res.reservationEndDate > :startDate
                    AND res.deletedAt IS NULL
                )
            """)
    List<RoomEntity> findAvailableRoomIds(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    List<ReservationEntity> findByCustomerNickname(String nickname);

    void deleteReservationById(Long id);
}
