package ru.mrkotyaka.reservation.entity;

import org.mapstruct.Mapper;
import ru.mrkotyaka.reservation.dto.RoomDto;

@Mapper(componentModel = "spring")
public interface RoomMapper {

//    @Mapping(source = "status", target = "reservationStatus")
    RoomDto toRoomDTO(RoomEntity entity);
}
