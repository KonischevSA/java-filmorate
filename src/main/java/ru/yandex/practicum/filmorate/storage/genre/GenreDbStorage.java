package ru.yandex.practicum.filmorate.storage.genre;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.filmorate.model.Genre;

import java.util.Collection;
import java.util.Optional;

@Repository("dbGenreStorage")
@Slf4j
@Getter
public class GenreDbStorage implements GenreStorage {

    protected final JdbcTemplate jdbc;
    protected final RowMapper<Genre> genreMapper;

    public GenreDbStorage(JdbcTemplate jdbc, RowMapper<Genre> genreMapper) {
        this.jdbc = jdbc;
        this.genreMapper = genreMapper;
    }

    @Override
    public Collection<Genre> findAllGenres() {
        String find_genres_query = "select " +
                "* " +
                "from genres g";

        return jdbc.query(find_genres_query, genreMapper);
    }

    @Override
    public Optional<Genre> findGenreById(Long id) {

        String find_genre_by_id_query = "select " +
                "* " +
                "from genres g " +
                "where g.id = ?";

        try {
            Genre genre = jdbc.queryForObject(find_genre_by_id_query, genreMapper, id);
            return Optional.ofNullable(genre);
        } catch (EmptyResultDataAccessException ignored) {
            return Optional.empty();
        }
    }
}
