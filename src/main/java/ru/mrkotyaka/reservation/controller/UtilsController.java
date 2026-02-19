package ru.mrkotyaka.reservation.controller;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import ru.mrkotyaka.reservation.dto.TxtResponseDto;
import ru.mrkotyaka.reservation.service.UtilsService;

@RestController
@RequiredArgsConstructor
public class UtilsController {

    private final static Logger log = LoggerFactory.getLogger(UtilsController.class);

    private final UtilsService utilsService;

    @GetMapping("/crypting/{password}")
    public String bcCryptingPassword(@PathVariable String password) {

        log.info("In UtilsController. Password before encoding {}", password);

        return utilsService.bcCryptingPassword(password);
    }

    @PostMapping("/change-password")
    public ResponseEntity<TxtResponseDto> changePassword(@RequestParam String username, @RequestParam String newPassword) {
        utilsService.changePW(username, newPassword);
        return ResponseEntity.ok(new TxtResponseDto("Пароль успешно обновлен для пользователя: " + username));
    }
}
