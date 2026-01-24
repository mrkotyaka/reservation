package ru.mrkotyaka.reservation.entity;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.mrkotyaka.reservation.dto.RequestDTO;
import ru.mrkotyaka.reservation.dto.ResponseDTO;

@Mapper(componentModel = "spring")
public interface ReservationMapper {

    @Mapping(source = "roomId", target = "roomNumber")
    @Mapping(source = "status", target = "reservationStatus")
    ResponseDTO toResponseDTO(ReservationEntity entity);

    @Mapping(target = "id", ignore = true) // При создании ID обычно не передается
    ReservationEntity toEntity(RequestDTO dto);
}
