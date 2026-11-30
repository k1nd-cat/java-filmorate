package ru.yandex.practicum.filmorate.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ru.yandex.practicum.filmorate.model.Film;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/films")
@Slf4j
public class FilmController {

    private final Map<Long, Film> films = new HashMap<>();

    @PostMapping
    public Film createFilm(@RequestBody @Valid Film film) {
        Long lastId = films.keySet().stream().max(Long::compareTo).orElse(0L);
        Long id = lastId + 1;
        film.setId(id);
        films.put(id, film);

        log.info("Создан фильм с ID: {}", id);
        return film;
    }

    @PutMapping
    public Film updateFilm(@RequestBody @Valid Film film) {
        Film old = films.get(film.getId());
        if (old == null) {
            log.warn("Не удалось обновить фильм: фильм с id={} не найден", film.getId());
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Фильма по заданному id не существует");
        }

        films.put(film.getId(), film);

        log.info("Обновлен фильм с id: {}", film.getId());
        return film;
    }

    @GetMapping
    public Collection<Film> getAllFilms() {
        return films.values();
    }
}
