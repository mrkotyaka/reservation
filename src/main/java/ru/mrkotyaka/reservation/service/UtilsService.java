package ru.mrkotyaka.reservation.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UtilsService {

    private final static Logger log = LoggerFactory.getLogger(UtilsService.class);
    private final UserDetailsManager userDetailsManager;
    private final PasswordEncoder passwordEncoder;

    public String bcCryptingPassword(String password){
        log.info("In UtilsService. Password before encoding {}", password);
        var encoder = new BCryptPasswordEncoder().encode(password);
        log.info("In UtilsService. Password after encoding {}", encoder);

        return encoder;
    }

    public void changePW(String username, String newPassword) {

        // 1. Проверяем, существует ли пользователь
        if (!userDetailsManager.userExists(username)) {
            throw new EntityNotFoundException("User "+username+" not found");
        }

        // 2. Получаем текущие данные пользователя
        UserDetails user = userDetailsManager.loadUserByUsername(username);

        // 3. Создаем обновленный объект пользователя с новым зашифрованным паролем
        UserDetails updatedUser = User.withUserDetails(user)
                .password(passwordEncoder.encode(newPassword))
                .build();

        // 4. Сохраняем в БД
        userDetailsManager.updateUser(updatedUser);
    }
}
