package ru.yandex.practicum.filmorate.storage.film;

import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.dto.FilmInsertDto;
import ru.yandex.practicum.filmorate.model.Genre;
import ru.yandex.practicum.filmorate.model.Rating;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Optional;

public interface FilmStorage {

    Collection<Film> findALlFilms();

    Optional<Film> findFilmById(Long id);

    Optional<Film> findFilmByFields(String name, String description, LocalDate releaseDate, Integer duration);

    Optional<Film> addFilm(FilmInsertDto film);

    Optional<Film> updateFilm(Long filmId, String newName, String newDescription, LocalDate newReleaseDate, Integer newDuration, Long ratingId);

    void removeFilm(Long filmId);

    Collection<Film> findPopularFilms(int count);

    Collection<Genre> findFilmGenres(Long filmId);

    Rating findFilmRating(Long filmId);

    Collection<Long> findFilmLikes(Long filmId);

    void saveFilmLikes(Long filmId, Long userId);

    void removeFilmLikes(Long filmId, Long userId);
}
