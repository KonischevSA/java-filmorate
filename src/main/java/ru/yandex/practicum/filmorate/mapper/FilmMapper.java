package ru.yandex.practicum.filmorate.mapper;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import ru.yandex.practicum.filmorate.dto.FilmDto;
import ru.yandex.practicum.filmorate.dto.FilmInsertDto;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.model.Rating;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class FilmMapper {

    public static Film mapToFilm(FilmInsertDto newFilm) {
        Film film = new Film();
        film.setName(newFilm.getName());
        film.setDescription(newFilm.getDescription());
        film.setReleaseDate(newFilm.getReleaseDate());
        film.setDuration(newFilm.getDuration());

        return film;
    }

    public static FilmDto mapFilmToFilmDto(Film newFilm, Rating rating) {
        FilmDto filmDto = new FilmDto();
        filmDto.setId(newFilm.getId());
        filmDto.setName(newFilm.getName());
        filmDto.setDescription(newFilm.getDescription());
        filmDto.setReleaseDate(newFilm.getReleaseDate());
        filmDto.setDuration(newFilm.getDuration());
        filmDto.setMpa(rating);

        return filmDto;
    }


}
