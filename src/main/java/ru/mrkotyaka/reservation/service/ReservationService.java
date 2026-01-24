package ru.mrkotyaka.reservation.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.mrkotyaka.reservation.domain.ReservationStatus;
import ru.mrkotyaka.reservation.dto.RequestDTO;
import ru.mrkotyaka.reservation.dto.ResponseDTO;
import ru.mrkotyaka.reservation.dto.RoomDTO;
import ru.mrkotyaka.reservation.entity.*;
import ru.mrkotyaka.reservation.repository.CustomerRepository;
import ru.mrkotyaka.reservation.repository.ReservationRepository;
import ru.mrkotyaka.reservation.repository.RoomRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReservationService {
    private final Logger log = LoggerFactory.getLogger(ReservationService.class);

    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final RoomRepository roomRepository;
    private final ReservationMapper reservationMapper;
    private final RoomMapper roomMapper;

    public List<ResponseDTO> findAll() {
        return reservationRepository.findAll()
                .stream()
                .map(reservationMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    //    public Optional<ResponseDTO> findById(Long id) {
    public ResponseDTO findById(Long id) {
        return reservationRepository.findById(id)
                .map(reservationMapper::toResponseDTO)
                .orElseThrow(() -> new EntityNotFoundException("Reservation_not_found_with_id: " + id));
    }

    public List<ResponseDTO> findByCustomerId(Long customerId) {
        return reservationRepository.findByCustomerId(customerId)
                .stream()
                .map(reservationMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    public List<ResponseDTO> findByCustomerNickname(String nickname) {
        return reservationRepository.findByCustomerNickname(nickname)
                .stream()
                .map(reservationMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    public ResponseDTO save(RequestDTO reservationToCreate) {
        // 1. Ищем клиента в БД // исправить на поиск и добавление нового клиента
        CustomerEntity customer = customerRepository.findByIdAndNickname(reservationToCreate.userId(), reservationToCreate.customerNickname())
//                .orElseThrow(() -> new EntityNotFoundException("Customer not found"));
                .orElseGet(() -> {
                    // Если клиента нет, создаем нового
                    CustomerEntity newCustomer = new CustomerEntity();
                    // Здесь нужно заполнить поля (например, из DTO, если там есть данные клиента)
                    newCustomer.setName(reservationToCreate.customerName());
                    newCustomer.setLastname(reservationToCreate.customerLastname());
                    newCustomer.setNickname(reservationToCreate.customerNickname());
                    newCustomer.setPhone_number(reservationToCreate.phone());
                    newCustomer.setEmail(reservationToCreate.email());
                    return customerRepository.save(newCustomer); // Сохраняем и возвращаем сущность
                });

        boolean isBusy = reservationRepository.hasOverlappingReservations(
                reservationToCreate.roomNumber(),
                reservationToCreate.reservationStartDate(),
                reservationToCreate.reservationEndDate()
        );

        if (isBusy) {
            throw new IllegalStateException("Комната " +reservationToCreate.roomNumber()+ " уже занята на эти даты!");
        }


//        RoomEntity room = roomRepository.findById(reservationToCreate.getRoomNumber())
//                .orElseThrow(() -> new EntityNotFoundException("RoomNumber " +reservationToCreate.getRoomNumber()+ " does not exist"));
//
//        reservationRepository.hasOverlappingReservations(
//                reservationToCreate.getRoomNumber(),
//                );

        // 2. Превращаем DTO в Entity
        ReservationEntity reservationEntity = reservationMapper.toEntity(reservationToCreate);
        RoomEntity room = roomRepository.findById(reservationToCreate.roomNumber())
                .orElseThrow(() -> new EntityNotFoundException("Комната не найдена"));
        // 3. обогощаем reservationEntity
        reservationEntity.setRoom(room);

        enrichEntity(reservationEntity, customer);

        reservationRepository.save(reservationEntity);
        return reservationMapper.toResponseDTO(reservationEntity);
    }

    private void enrichEntity(ReservationEntity reservationEntity, CustomerEntity customer) {
//        reservationEntity.setRoomId(1);
        reservationEntity.setCustomer(customer);
        reservationEntity.setStatus(ReservationStatus.APPROVED);
    }



    public List<RoomDTO> getFreeRooms(LocalDate startDate, LocalDate endDate) {
        List<RoomEntity> rooms = reservationRepository.findAvailableRoomIds(startDate, endDate);
        return rooms.stream()
                .map(roomMapper::toRoomDTO) // Маппим в DTO без вложенных списков
                .toList();
    }
}
