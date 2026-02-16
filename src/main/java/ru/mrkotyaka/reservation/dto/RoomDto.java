package ru.mrkotyaka.reservation.dto;

//@Getter
//@Setter
//@ToString
//@AllArgsConstructor
//@NoArgsConstructor
//public class RoomDTO {
//    private Long id;
//    private Integer flat;
//    private String roomCategory;
//}
//public record RoomDTO(Long id, Integer flat, String roomCategory) {}
public record RoomDto(
        Long id,
        Integer flat,
        String roomCategory
) {}