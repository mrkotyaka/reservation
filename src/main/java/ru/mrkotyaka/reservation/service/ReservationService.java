package ru.mrkotyaka.reservation.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import ru.mrkotyaka.reservation.entity.ReservationStatus;
import ru.mrkotyaka.reservation.dto.RequestDto;
import ru.mrkotyaka.reservation.dto.ResponseDto;
import ru.mrkotyaka.reservation.dto.RoomDto;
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
    private final JavaMailSender mailSender;

    public List<ResponseDto> findAll() {
        return reservationRepository.findAll()
                .stream()
                .map(reservationMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    //    public Optional<ResponseDTO> findById(Long id) {
    public ResponseDto findById(Long id) {
        return reservationRepository.findById(id)
                .map(reservationMapper::toResponseDTO)
                .orElseThrow(() -> new EntityNotFoundException("Reservation not found with id: " + id));
    }

    public List<ResponseDto> findByCustomerId(Long customerId) {
        return reservationRepository.findByCustomerId(customerId)
                .stream()
                .map(reservationMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    public List<ResponseDto> findByCustomerNickname(String nickname) {
        return reservationRepository.findByCustomerNickname(nickname)
                .stream()
                .map(reservationMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    public ResponseDto save(RequestDto reservationToCreate) {

        if (!reservationToCreate.reservationEndDate().isAfter(reservationToCreate.reservationStartDate())) {
            throw new IllegalArgumentException("End date of reservation must be after start date");
        }

        // 1. Ищем клиента в БД // исправить на поиск и добавление нового клиента
        CustomerEntity customer = customerRepository.findByIdAndNickname(reservationToCreate.userId(), reservationToCreate.customerNickname())
//                .orElseThrow(() -> new EntityNotFoundException("Customer not found"));
                .orElseGet(() -> {
                    // Если клиента нет, создаем нового
                    log.info("Customer not exist with id {} and nickname {}", reservationToCreate.userId(),  reservationToCreate.customerNickname());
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
            throw new IllegalStateException("The room " + reservationToCreate.roomNumber() + " already booked for these dates!");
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
                .orElseThrow(() -> new EntityNotFoundException("Room not found"));
        // 3. обогощаем reservationEntity
        reservationEntity.setRoom(room);

        enrichEntity(reservationEntity, customer);

        reservationRepository.save(reservationEntity);
        return reservationMapper.toResponseDTO(reservationEntity);
    }

    private void enrichEntity(ReservationEntity reservationEntity, CustomerEntity customer) {
//        reservationEntity.setRoomId(1);
        reservationEntity.setCustomer(customer);
        reservationEntity.setStatus(ReservationStatus.PENDING);
    }

    public List<RoomDto> getFreeRooms(LocalDate startDate, LocalDate endDate) {
        List<RoomEntity> rooms = reservationRepository.findAvailableRoomIds(startDate, endDate);
        return rooms.stream()
                .map(roomMapper::toRoomDTO) // Маппим в DTO без вложенных списков
                .toList();
    }

    public ResponseDto updateReservationById(Long id, RequestDto reservationToUpdate) {

        if (!reservationToUpdate.reservationEndDate().isAfter(reservationToUpdate.reservationStartDate())) {
            throw new IllegalArgumentException("End date of reservation must be after start date");
        }

        ReservationEntity reservationEntity = reservationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Reservation not found with id: " + id));

        roomRepository.findById(reservationToUpdate.roomNumber()).ifPresent(reservationEntity::setRoom);
        reservationEntity.setReservationStartDate(reservationToUpdate.reservationStartDate());
        reservationEntity.setReservationEndDate(reservationToUpdate.reservationEndDate());

        return reservationMapper.toResponseDTO(reservationRepository.save(reservationEntity));
    }

    public void deleteReservationById(Long id) {
        //переделать на смену статуса и внесение даты удаления, а не тупое удаление записи
        reservationRepository.deleteReservationById(id);
    }

    public ResponseDto approveReservationById(Long id) {
        ReservationEntity reservationEntity = reservationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Reservation not found with id: " + id));

        log.info("customer nickName is " + reservationEntity.getCustomer().getNickname()
                + ". id " + reservationEntity.getId()
                + ". Status " + reservationEntity.getStatus());

        if (!reservationEntity.getStatus().equals(ReservationStatus.PENDING)) {
            throw new IllegalStateException("Reservation " + id + " not in PENDING status");
        }

//        Long roomId  = reservationEntity.getRoom().getId();
//
//        boolean isConflict = isReservationConflict(
//                roomId,
//                reservationEntity.getReservationStartDate(),
//                reservationEntity.getReservationEndDate()
//        );
//
//        if (isConflict) {
//            throw new IllegalStateException("Reservation " + id + " has date conflict");
//        }

        boolean isBusy = reservationRepository.hasOverlappingReservations(
                reservationEntity.getRoom().getId(),
                reservationEntity.getReservationStartDate(),
                reservationEntity.getReservationStartDate()
        );

        if (isBusy) {
            throw new IllegalStateException("Reservation " + id + " has date conflict");
        }

        CustomerEntity customer = reservationEntity.getCustomer();

        reservationEntity.setStatus(ReservationStatus.APPROVED);

        String to = customer.getEmail();
        String subject = "Reservation " + reservationEntity.getId();
        String body = "Reservation " + id + " was approved. \nHave a nice day :)";
        try {
            sendEmail(to, subject, body);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        log.info("Email was sending");

        return reservationMapper.toResponseDTO(reservationRepository.save(reservationEntity));
    }

    public void sendEmail(String to, String subject, String body) {
        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setTo(to);
        mailMessage.setSubject(subject);
        mailMessage.setText(body);
        mailMessage.setFrom("mrkotyaka@gmail.com");

        mailSender.send(mailMessage);
    }

    public void cancelReservationById(Long id) {

        ReservationEntity reservationEntity = reservationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Reservation not found with id: " + id));

        if (reservationEntity.getStatus().equals(ReservationStatus.APPROVED)) {
            throw new IllegalStateException("Reservation " + id + " is already approved. Please contact with manager.");
        }
        if (reservationEntity.getStatus().equals(ReservationStatus.CANCELLED)) {
            throw new IllegalStateException("Reservation " + id + " is already cancelled.");
        }

        reservationEntity.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservationEntity);
    }
}