package ru.mrkotyaka.reservation.entity;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.mrkotyaka.reservation.dto.RequestDto;
import ru.mrkotyaka.reservation.dto.ResponseDto;

@Mapper(componentModel = "spring")
public interface ReservationMapper {

    // Маппинг из Entity в ResponseDTO
//    @Mapping(source = "customer.name", target = "customerName")
//    @Mapping(source = "customer.lastname", target = "customerLastname")
    @Mapping(source = "id", target = "reservationId")
    @Mapping(source = "customer.nickname", target = "customerNickname")
//    @Mapping(source = "room.room_number", target = "roomNumber")
    @Mapping(source = "room.id", target = "roomNumber") // flat — это номер комнаты из RoomEntity
//    @Mapping(source = "roomId", target = "roomNumber")
    @Mapping(source = "status", target = "reservationStatus")
    ResponseDto toResponseDTO(ReservationEntity entity);

    // Маппинг из RequestDTO в Entity
    // Поле customer мы не мапим автоматически, так как у нас только userId.
    // Мы установим его в сервисе после поиска в БД.
    @Mapping(target = "id", ignore = true) // При создании ID обычно не передается
//    @Mapping(target = "room", ignore = true) // Игнорируем, так как сеттим в сервисе
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    ReservationEntity toEntity(RequestDto dto);
}
