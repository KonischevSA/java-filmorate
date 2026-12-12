package ru.yandex.practicum.filmorate.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.dto.FilmDto;
import ru.yandex.practicum.filmorate.exceptions.DuplicatedDataException;
import ru.yandex.practicum.filmorate.exceptions.NotFoundException;
import ru.yandex.practicum.filmorate.mapper.FilmMapper;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.dto.FilmInsertDto;
import ru.yandex.practicum.filmorate.dto.FilmUpdateDto;
import ru.yandex.practicum.filmorate.model.Genre;
import ru.yandex.practicum.filmorate.model.Rating;
import ru.yandex.practicum.filmorate.storage.film.FilmStorage;

import java.time.LocalDate;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
public class FilmService {
    private final FilmStorage filmStorage;
    private final UserService userService;
    private final GenreService genreService;
    private final RatingService ratingService;

    public FilmService(@Qualifier("dbFilmStorage") FilmStorage filmStorage, UserService userService, GenreService genreService, RatingService ratingService) {

        this.filmStorage = filmStorage;
        this.userService = userService;
        this.genreService = genreService;
        this.ratingService = ratingService;
    }

    public Collection<FilmDto> findAllFilms() {
        Collection<FilmDto> filmsDto = new HashSet<>();

        for (Film film : filmStorage.findALlFilms()) {
            Rating rating = filmStorage.findFilmRating(film.getId());

            FilmDto filmDto = FilmMapper.mapFilmToFilmDto(film, rating);
            Collection<Genre> genres = filmStorage.findFilmGenres(film.getId());
            log.info("filmId: {}, genres: {}", film.getId(), genres.size());
            filmDto.setGenres(genres);
            filmDto.setLikes(filmStorage.findFilmLikes(film.getId()));

            filmsDto.add(filmDto);
        }

        return filmsDto.stream().sorted((o1, o2) -> Math.toIntExact(o1.getId() - o2.getId())).collect(Collectors.toCollection(LinkedHashSet::new));
    }

    public FilmDto findFilmById(Long filmId) {
        Optional<Film> film = filmStorage.findFilmById(filmId);

        if (film.isEmpty()) {
            log.warn("Фильм с id = {} не найден.", filmId);
            throw new NotFoundException("Фильм с id = " + filmId + " не найден.");
        }

        Rating rating = filmStorage.findFilmRating(filmId);

        FilmDto filmDto = FilmMapper.mapFilmToFilmDto(film.get(), rating);
        filmDto.setGenres(filmStorage.findFilmGenres(filmId));
        filmDto.setLikes(filmStorage.findFilmLikes(filmId));

        return filmDto;
    }

    public FilmDto create(FilmInsertDto filmInsertDto) {
        Film film = FilmMapper.mapToFilm(filmInsertDto);

        log.info("Получен запрос на добавление фильма:\n{}", film);

        /*Вызываем для проверки наличия рейтинга с заданным id*/
        ratingService.findRatingById(filmInsertDto.getMpa().getId());

        /*Аналогично проверяем все жанры*/
        for (Genre genre : filmInsertDto.getGenres()) {
            genreService.findGenreById(genre.getId());
        }

        Optional<Film> newFilm = filmStorage.addFilm(filmInsertDto);

        if (newFilm.isPresent()) {

            Rating rating = filmStorage.findFilmRating(newFilm.get().getId());
            FilmDto filmDto = FilmMapper.mapFilmToFilmDto(newFilm.get(), rating);
            filmDto.setGenres(filmStorage.findFilmGenres(newFilm.get().getId()));
            filmDto.setLikes(filmStorage.findFilmLikes(newFilm.get().getId()));

            return filmDto;
        }

        return null;
    }

    public FilmDto update(FilmUpdateDto filmUpdateDto) {
        log.info("Получен запрос на обновление информации о фильме:\n{}", filmUpdateDto);

        Optional<Film> film = filmStorage.findFilmById(filmUpdateDto.getId());

        if (film.isPresent()) {

            Film oldFilm = film.get();
            log.info("Найден фильм с id = {}\n{}", oldFilm.getId(), oldFilm);

            Optional<Film> tmpFilm = filmStorage.findFilmByFields(filmUpdateDto.getName() == null ? oldFilm.getName() : filmUpdateDto.getName(),
                    filmUpdateDto.getDescription() == null ? oldFilm.getDescription() : filmUpdateDto.getDescription(),
                    filmUpdateDto.getReleaseDate() == null ? oldFilm.getReleaseDate() : filmUpdateDto.getReleaseDate(),
                    filmUpdateDto.getDuration() == null ? oldFilm.getDuration() : filmUpdateDto.getDuration());

            if (tmpFilm.isPresent()
                    && ((filmUpdateDto.getName() != null && !filmUpdateDto.getName().isBlank())
                    || (filmUpdateDto.getDescription() != null && !filmUpdateDto.getDescription().isBlank())
                    || filmUpdateDto.getReleaseDate() != null
                    || filmUpdateDto.getDuration() != null)) {
                log.warn("Данный фильм уже добавлен ранее:\n{}", oldFilm);
                throw new DuplicatedDataException("Данный фильм уже добавлен ранее.");
            }

            String newName = null;
            String newDescription = null;
            LocalDate newReleaseDate = null;
            Integer newDuration = null;
            Rating rating = null;

            if (filmUpdateDto.getName() != null && !filmUpdateDto.getName().isBlank() && !oldFilm.getName().equals(filmUpdateDto.getName())) {
                newName = filmUpdateDto.getName();
            }
            if (filmUpdateDto.getDescription() != null && !filmUpdateDto.getDescription().isBlank() &&
                    !oldFilm.getDescription().equals(filmUpdateDto.getDescription())) {
                newDescription = filmUpdateDto.getDescription();
            }
            if (filmUpdateDto.getReleaseDate() != null && !oldFilm.getReleaseDate().equals(filmUpdateDto.getReleaseDate())) {
                newReleaseDate = filmUpdateDto.getReleaseDate();
            }
            if (filmUpdateDto.getDuration() != null && !oldFilm.getDuration().equals(filmUpdateDto.getDuration())) {
                newDuration = filmUpdateDto.getDuration();
            }
            if (filmUpdateDto.getMpa() != null && !filmStorage.findFilmRating(oldFilm.getId()).equals(filmUpdateDto.getMpa().getId())) {
                rating = ratingService.findRatingById(filmUpdateDto.getMpa().getId());
            }

            Optional<Film> updatedFilm = filmStorage.updateFilm(oldFilm.getId(), newName, newDescription, newReleaseDate, newDuration, rating.getId());

            log.info("Обновленный фильм: \n{}", updatedFilm);

            /*Можно взять из filmUpdateDto, но чтобы точно был обновленный рейтинг - идем в базу*/
            rating = filmStorage.findFilmRating(updatedFilm.get().getId());

            FilmDto filmDto = FilmMapper.mapFilmToFilmDto(updatedFilm.get(), rating);
            filmDto.setGenres(filmStorage.findFilmGenres(updatedFilm.get().getId()));
            filmDto.setLikes(filmStorage.findFilmLikes(updatedFilm.get().getId()));

            return filmDto;
        }

        log.warn("Фильм с id = {} не найден.", filmUpdateDto.getId());
        throw new NotFoundException("Фильм с id = " + filmUpdateDto.getId() + " не найден.");
    }

    public FilmDto addLike(Long filmId, Long userId) {
        Optional<Film> film = filmStorage.findFilmById(filmId);

        if (film.isPresent()) {
            //вызов findUserById чисто для проверки наличия пользователя, дабы не плодить чекалки в сервисах
            userService.findUserById(userId);

            filmStorage.saveFilmLikes(filmId, userId);
        } else {
            log.warn("Фильм с id = {} не найден.", filmId);
            throw new NotFoundException("Фильм с id = " + filmId + " не найден.");
        }

        Rating rating = (filmStorage.findFilmRating(filmId));
        FilmDto filmDto = FilmMapper.mapFilmToFilmDto(film.get(), rating);
        filmDto.setGenres(filmStorage.findFilmGenres(filmId));
        filmDto.setLikes(filmStorage.findFilmLikes(filmId));

        return filmDto;
    }

    public FilmDto removeLike(Long filmId, Long userId) {
        Optional<Film> film = filmStorage.findFilmById(filmId);

        if (film.isPresent()) {
            userService.findUserById(userId);
            filmStorage.removeFilmLikes(filmId, userId);
        } else {
            log.warn("Фильм с id = {} не найден.", filmId);
            throw new NotFoundException("Фильм с id = " + filmId + " не найден.");
        }

        Rating rating = filmStorage.findFilmRating(filmId);
        FilmDto filmDto = FilmMapper.mapFilmToFilmDto(film.get(), rating);
        filmDto.setGenres(filmStorage.findFilmGenres(filmId));
        filmDto.setLikes(filmStorage.findFilmLikes(filmId));

        return filmDto;
    }

    public Collection<FilmDto> getPopularFilms(int count) {
        Collection<FilmDto> filmsDto = new LinkedHashSet<>();

        for (Film film : filmStorage.findPopularFilms(count)) {
            Rating rating = filmStorage.findFilmRating(film.getId());
            FilmDto filmDto = FilmMapper.mapFilmToFilmDto(film, rating);
            filmDto.setGenres(filmStorage.findFilmGenres(film.getId()));
            filmDto.setLikes(filmStorage.findFilmLikes(film.getId()));

            filmsDto.add(filmDto);
        }

        return filmsDto.stream().sorted((o1, o2) -> Math.toIntExact(o1.getLikes().size() - o2.getLikes().size())).toList().reversed();
    }

    public void removeFilm(Long id) {
        Optional<Film> film = filmStorage.findFilmById(id);

        if (film.isPresent()) {
            log.info("Удаление фильма: \n{}", film.get());
            filmStorage.removeFilm(id);
        } else {
            log.warn("Фильм с id = {} не найден.", id);
            throw new NotFoundException("Фильм с id = " + id + " не найден.");
        }
    }
}
