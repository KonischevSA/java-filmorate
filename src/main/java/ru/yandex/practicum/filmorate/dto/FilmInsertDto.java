package ru.yandex.practicum.filmorate.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;
import ru.yandex.practicum.filmorate.customAnnotations.MatchDate;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.model.Genre;
import ru.yandex.practicum.filmorate.model.Rating;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Data
public class FilmInsertDto {

    @NotBlank(message = "Поле name не может быть пустым.")
    private String name;
    @Size(max = Film.MAX_FILM_DESCRIPTION_LENGTH, message = "Поле description не должно быть больше " + Film.MAX_FILM_DESCRIPTION_LENGTH + " символов.")
    @NotBlank
    private String description;
    @MatchDate("1895-12-28")
    @NotNull
    private LocalDate releaseDate;
    @NotNull
    @Positive(message = "Поле duration должно быть положительным целым числом.")
    private Integer duration;
    private Rating mpa;

    private Set<Genre> genres = new HashSet<>();
}
