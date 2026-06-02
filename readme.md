# Project reservation rooms at hotels

## Implements next api
- `GET http://localhost:9090/api/v1/reservation` - find all reservations without password
- `GET http://localhost:9090/api/v1/reservation/{id}` - get reservation by id
- `GET http://localhost:9090/api/v1/reservation/customer-id/{id}` - get reservation by id of customer
- `GET http://localhost:9090/api/v1/reservation/customer-nickname/{nickname}` - get reservation by nickname of customer
- `GET http://localhost:9090/api/v1/reservation/freerooms?startDate=2026-01-24&endDate=2026-01-30` - get reservation by startDate and endDate
- `GET http://localhost:9090/crypting/{password}` - string password encryption by BCryptPasswordEncoder
- `POST http://localhost:9090/api/v1/reservation` - create new reservation
- `POST http://localhost:9090/api/v1/reservation/{id}/approve` - approve reservation in PENDING status by id 
- `POST http://localhost:9090/change-password?username=kilianrow&newPassword=kilianrow` - change password
- `PUT http://localhost:9090/api/v1/reservation/{id}` - update reservation by id
- `PATCH http://localhost:9090/api/v1/reservation/{id}/cancel` - cancel reservation in PENDING status by id 
- `DELETE http://localhost:9090/api/v1/reservation/{id}` - delete reservation by id
  | Блюдо | ГИ | ГН | Примечание |
  | :--- | :--- | :--- | :--- |
  | Картошка отварная | 70 | 30 | Целая картошка лучше пюре |
  | Картошка пюре | 85 | 34 | Максимально быстрый сахар |
  | Картошка жареная с фаршем| 65 | 26 | Жир немного замедляет ГИ, но калорийность зашкаливает |
  | Картошка фри | 95 | 40 | Самый вредный вариант для сахара |