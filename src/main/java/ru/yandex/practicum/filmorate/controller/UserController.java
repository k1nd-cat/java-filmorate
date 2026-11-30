package ru.yandex.practicum.filmorate.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ru.yandex.practicum.filmorate.model.User;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/users")
@Slf4j
public class UserController {

    private final Map<Long, User> users = new HashMap<>();

    @PostMapping
    public User createUser(@RequestBody @Valid User user) {
        long lastId = users.keySet().stream().max(Long::compareTo).orElse(0L);
        long id = lastId + 1;
        user.setId(id);

        if (user.getName() == null || user.getName().isBlank())
            user.setName(user.getLogin());

        users.put(user.getId(), user);

        log.info("Создан пользователь с id={}", id);
        return user;
    }

    @PutMapping
    public User updateUser(@RequestBody @Valid User user) {
        User old = users.get(user.getId());
        if (old == null) {
            log.warn("Не удалось обновить пользователя: пользователь с id={} не найден", user.getId());
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователя по заданному id не существует");
        }

        if (user.getName() == null || user.getName().isBlank())
            user.setName(user.getLogin());

        users.put(user.getId(), user);
        log.info("Обновлен пользователь с id: {}", user.getId());
        return user;
    }

    @GetMapping
    public Collection<User> getUsers() {
        return users.values();
    }
}
