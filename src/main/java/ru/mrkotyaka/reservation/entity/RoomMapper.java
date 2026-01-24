package ru.mrkotyaka.reservation.entity;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.mrkotyaka.reservation.dto.ResponseDTO;
import ru.mrkotyaka.reservation.dto.RoomDTO;

@Mapper(componentModel = "spring")
public interface RoomMapper {

//    @Mapping(source = "status", target = "reservationStatus")
    RoomDTO toRoomDTO(RoomEntity entity);
}
