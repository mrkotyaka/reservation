package ru.mrkotyaka.reservation.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.mrkotyaka.reservation.domain.ReservationStatus;
import ru.mrkotyaka.reservation.dto.RequestDTO;
import ru.mrkotyaka.reservation.dto.ResponseDTO;
import ru.mrkotyaka.reservation.entity.ReservationEntity;
import ru.mrkotyaka.reservation.entity.ReservationMapper;
import ru.mrkotyaka.reservation.repository.ReservationRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReservationService {
    private final Logger log = LoggerFactory.getLogger(ReservationService.class);

    private final ReservationRepository reservationRepository;
    private final ReservationMapper reservationMapper;

    public List<ResponseDTO> findAll() {
        return reservationRepository.findAll()
                .stream()
                .map(reservationMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    public ResponseDTO findById(Long id) {
        return reservationRepository.findById(id)
                .map(reservationMapper::toResponseDTO)
                .orElseThrow(() -> new EntityNotFoundException("Reservation not found with id: " + id));
    }

    public List<ResponseDTO> findByUserId(Long userId) {
        return reservationRepository.findByUserId(userId)
                .stream()
                .map(reservationMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    public ResponseDTO save(RequestDTO reservationToCreate) {
        ReservationEntity reservationEntity = reservationMapper.toEntity(reservationToCreate);
        enrichEntity(reservationEntity);
        reservationRepository.save(reservationEntity);
        return reservationMapper.toResponseDTO(reservationEntity);
    }

    private void enrichEntity(ReservationEntity reservationEntity) {
        reservationEntity.setRoomId(1);
        reservationEntity.setStatus(ReservationStatus.APPROVED);
    }
}
