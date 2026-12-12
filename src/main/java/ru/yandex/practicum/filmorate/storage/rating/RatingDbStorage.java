package ru.yandex.practicum.filmorate.storage.rating;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.filmorate.model.Rating;

import java.util.Collection;
import java.util.Optional;

@Repository("dbRatingStorage")
@Slf4j
@Getter
public class RatingDbStorage implements RatingStorage {
    protected final JdbcTemplate jdbc;
    protected final RowMapper<Rating> ratingMapper;

    public RatingDbStorage(JdbcTemplate jdbc, RowMapper<Rating> ratingMapper) {
        this.jdbc = jdbc;
        this.ratingMapper = ratingMapper;
    }

    @Override
    public Collection<Rating> findAllRatings() {

        String findRatingsQuery = "select " +
                "r.id, r.name " +
                "from ratings r";

        return jdbc.query(findRatingsQuery, ratingMapper);
    }

    @Override
    public Optional<Rating> findRatingById(Long ratingId) {

        String findRatingByIdQuery = "select " +
                "r.id, r.name " +
                "from ratings r " +
                "where r.id = ?";

        try {
            Rating rating = jdbc.queryForObject(findRatingByIdQuery, ratingMapper, ratingId);
            return Optional.ofNullable(rating);
        } catch (EmptyResultDataAccessException ignored) {
            return Optional.empty();
        }
    }
}
