package ru.yandex.practicum.filmorate.storage.film;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.filmorate.dto.FilmInsertDto;
import ru.yandex.practicum.filmorate.exceptions.InternalServerException;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.model.Genre;
import ru.yandex.practicum.filmorate.model.Rating;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.*;

@Repository("dbFilmStorage")
@Slf4j
@Getter
public class FilmDbStorage implements FilmStorage {

    /*Не стал выносить query в константы, т.к. есть динамические варианты, и получится часть тут, часть там.*/

    protected final JdbcTemplate jdbc;
    protected final NamedParameterJdbcTemplate namedJdbc;
    protected final RowMapper<Film> filmMapper;
    protected final RowMapper<Genre> genreMapper;
    protected final RowMapper<Rating> ratingMapper;


    public FilmDbStorage(JdbcTemplate jdbc, NamedParameterJdbcTemplate namedJdbc, RowMapper<Film> filmMapper, RowMapper<Genre> genreMapper, RowMapper<Rating> ratingMapper) {
        this.jdbc = jdbc;
        this.namedJdbc = namedJdbc;
        this.filmMapper = filmMapper;
        this.genreMapper = genreMapper;
        this.ratingMapper = ratingMapper;
    }

    @Override
    public Collection<Film> findALlFilms() {
        String findAllFilmsQuery = "select " +
                "* " +
                "from films f ";
        Collection<Film> films = jdbc.query(findAllFilmsQuery, filmMapper);

        log.info("findALlFilms -> count: {}", (long) films.size());

        return films;
    }

    @Override
    public Optional<Film> findFilmById(Long filmId) {
        String findFilmByIdQuery = "select " +
                "* " +
                "from films f " +
                "where f.id = ?";

        List<Film> resultFilm = jdbc.query(findFilmByIdQuery, filmMapper, filmId);
        return resultFilm.stream().findFirst();
    }

    @Override
    public Collection<Genre> findFilmGenres(Long filmId) {
        String findFilmGenresQuery = "select " +
                "g.* " +
                "from films_genres fg " +
                "join genres g on fg.genre_id = g.id " +
                "where fg.film_id = ?";

        log.info("filmId: {}", filmId);
        Collection<Genre> genres = jdbc.query(findFilmGenresQuery, genreMapper, filmId);
        log.info("filmId: {}, genres: {}", filmId, genres);

        return genres;
    }

    @Override
    public Rating findFilmRating(Long filmId) {
        String findFilmGenresQuery = "select " +
                "r.* " +
                "from films_ratings fr " +
                "join ratings r on r.id = fr.rating_id " +
                "where fr.film_id = ?";
        Optional<Rating> rating = jdbc.query(findFilmGenresQuery, ratingMapper, filmId).stream().findFirst();

        return rating.orElse(null);

    }

    @Override
    public Collection<Long> findFilmLikes(Long filmId) {
        String findFilmLikesQuery = "select " +
                "f.user_id " +
                "from films_likes f " +
                "where f.film_id = ?";

        return jdbc.queryForList(findFilmLikesQuery, Long.class, filmId);
    }

    @Override
    public Optional<Film> findFilmByFields(String name, String description, LocalDate releaseDate, Integer duration) {
        log.info("Ищем фильм по полям name = {}, description = {}, releaseDate = {}, duration = {}",
                name, description, releaseDate, duration);

        Map<String, Object> params = new HashMap<>();
        String findFilmWithDynamicQuery = "select " +
                "f.id, f.name, f.description, f.release_date, f.duration " +
                "from films f " +
                "where 1 = 1 ";

        if (name != null && !name.isBlank()) {
            findFilmWithDynamicQuery += "and f.name = :name ";
            params.put("name", name);
        }
        if (description != null && !description.isBlank()) {
            findFilmWithDynamicQuery += "and f.description = :description ";
            params.put("description", description);
        }
        if (releaseDate != null) {
            findFilmWithDynamicQuery += "and f.release_date = :releaseDate ";
            params.put("releaseDate", releaseDate);
        }
        if (duration != null) {
            findFilmWithDynamicQuery += "and f.duration = :duration ";
            params.put("duration", duration);
        }

        List<Film> films = namedJdbc.query(findFilmWithDynamicQuery, params, filmMapper);

        return films.stream().findFirst();
    }

    @Override
    public Optional<Film> addFilm(FilmInsertDto newFilm) {
        String addFilmQuery = "insert into films(name, description, release_date, duration) " +
                "values (?, ?, ?, ?)";

        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection
                    .prepareStatement(addFilmQuery, Statement.RETURN_GENERATED_KEYS);
            ps.setObject(1, newFilm.getName());
            ps.setObject(2, newFilm.getDescription());
            ps.setObject(3, newFilm.getReleaseDate());
            ps.setObject(4, newFilm.getDuration());

            return ps;
        }, keyHolder);

        Long id = keyHolder.getKeyAs(Long.class);

        if (id != null) {

            for (Genre genre : newFilm.getGenres()) {
                saveFilmGenres(id, genre.getId());
            }

            saveFilmRating(id, newFilm.getMpa().getId());

            return findFilmById(id);
        } else {
            log.warn("Не удалось сохранить данные");
            throw new InternalServerException("Не удалось сохранить данные");
        }
    }

    private void saveFilmGenres(Long filmId, Long genreId) {
        String addFilmsGenresQuery = "insert into films_genres values (?, ?)";

        jdbc.update(addFilmsGenresQuery, filmId, genreId);
    }

    private void saveFilmRating(Long filmId, Long ratingId) {
        String addFilmsRatingsQuery = "insert into films_ratings values(?, ?)";

        jdbc.update(addFilmsRatingsQuery, filmId, ratingId);
    }

    @Override
    public void saveFilmLikes(Long filmId, Long userId) {
        String addFilmsLikesQuery = "insert into films_likes values (?, ?)";

        jdbc.update(addFilmsLikesQuery, filmId, userId);
    }

    @Override
    public void removeFilmLikes(Long filmId, Long userId) {
        String addFilmsLikesQuery = "delete from films_likes f " +
                "where f.film_id = ? " +
                "and f.user_id = ? ";

        jdbc.update(addFilmsLikesQuery, filmId, userId);
    }

    @Override
    public Optional<Film> updateFilm(Long filmId, String newName, String newDescription, LocalDate newReleaseDate, Integer newDuration, Long ratingId) {
        String updateFilmDynamicQuery = "update films f " +
                "set ";

        String updateFilmRatingQuery = "update films_ratings f " +
                "set ";

        Map<String, Object> filmParams = new HashMap<>();
        Map<String, Object> filmRatingParams = new HashMap<>();

        if (newName != null && !newName.isBlank()) {
            updateFilmDynamicQuery += "f.name = :newName, ";
            filmParams.put("newName", newName);
        }
        if (newDescription != null && !newDescription.isBlank()) {
            updateFilmDynamicQuery += "f.description = :newDescription, ";
            filmParams.put("newDescription", newDescription);
        }
        if (newReleaseDate != null) {
            updateFilmDynamicQuery += "f.release_date = :newReleaseDate, ";
            filmParams.put("newReleaseDate", newReleaseDate);
        }
        if (newDuration != null) {
            updateFilmDynamicQuery += "f.duration = :newDuration, ";
            filmParams.put("newDuration", newDuration);
        }
        if (ratingId != null) {
            updateFilmRatingQuery += "f.rating_id = :ratingId ";
            filmRatingParams.put("ratingId", ratingId);
        }

        updateFilmDynamicQuery += "f.id = :filmId " + /*строка нужна, чтобы блок set не заканчивался запятой и все заапдейтить за раз*/
                "where f.id = :filmId ";
        filmParams.put("filmId", filmId);

        if (!filmParams.isEmpty()) {
            namedJdbc.update(updateFilmDynamicQuery, filmParams);
        }

        updateFilmRatingQuery += "where f.film_id = :filmId ";
        filmRatingParams.put("filmId", filmId);

        if (ratingId != null) {
            namedJdbc.update(updateFilmRatingQuery, filmRatingParams);
        }

        return findFilmById(filmId);
    }

    @Override
    public void removeFilm(Long filmId) {
        String removeFilmQuery = "delete from films f where f.id = ?";

        jdbc.update(removeFilmQuery, filmId);
    }

    @Override
    public Collection<Film> findPopularFilms(int count) {
        Collection<Film> films;
        String findPopularFilmsQuery = "select " +
                "ff.* " +
                "from films ff " +
                "join " +
                "(select " +
                "f.id, count(fl.user_id) AS likes_cnt " +
                "from films f " +
                "left join films_likes fl on f.id = fl.film_id " +
                "group by f.id " +
                "order by count(fl.user_id) desc " +
                "limit ? " +
                ") as lk on ff.id = lk.id " +
                "order by lk.likes_cnt desc";

        films = jdbc.query(findPopularFilmsQuery, filmMapper, count);

        return films;
    }
}
