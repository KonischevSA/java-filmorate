package ru.yandex.practicum.filmorate.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.filmorate.dto.FilmDto;
import ru.yandex.practicum.filmorate.dto.FilmInsertDto;
import ru.yandex.practicum.filmorate.dto.FilmUpdateDto;
import ru.yandex.practicum.filmorate.service.FilmService;

import java.util.*;

@RestController
@Slf4j
@RequestMapping("/films")
public class FilmController {

    private final FilmService filmService;

    public FilmController(FilmService filmService) {
        this.filmService = filmService;
    }

    @GetMapping
    public Collection<FilmDto> findAllFilms() {
        return filmService.findAllFilms();
    }

    @GetMapping("/{id}")
    public FilmDto findFilmById(@Valid @PathVariable Long id) {
        return filmService.findFilmById(id);
    }

    @GetMapping("/popular")
    public Collection<FilmDto> findPopularFilms(@Valid @RequestParam(value = "count", defaultValue = "10", required = false) int count) {
        return filmService.getPopularFilms(count);
    }

    @PostMapping
    public FilmDto create(@Valid @RequestBody FilmInsertDto film) {
        return filmService.create(film);
    }

    @PutMapping
    public FilmDto update(@Valid @RequestBody FilmUpdateDto filmUpdateDto) {
        return filmService.update(filmUpdateDto);
    }

    @PutMapping("/{id}/like/{userId}")
    public FilmDto addLike(@Valid @PathVariable Long id, @Valid @PathVariable Long userId) {
        return filmService.addLike(id, userId);
    }

    @DeleteMapping("/{id}/like/{userId}")
    public FilmDto removeLike(@Valid @PathVariable Long id, @Valid @PathVariable Long userId) {
        return filmService.removeLike(id, userId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeFilm(@Valid @PathVariable Long id) {
        filmService.removeFilm(id);
    }
}
