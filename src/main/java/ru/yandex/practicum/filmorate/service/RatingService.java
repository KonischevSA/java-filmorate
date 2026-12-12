package ru.yandex.practicum.filmorate.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.exceptions.NotFoundException;
import ru.yandex.practicum.filmorate.model.Rating;
import ru.yandex.practicum.filmorate.storage.rating.RatingStorage;

import java.util.Collection;
import java.util.Optional;

@Service
@Slf4j
public class RatingService {
    private final RatingStorage ratingStorage;

    public RatingService(RatingStorage ratingStorage) {
        this.ratingStorage = ratingStorage;
    }

    public Collection<Rating> findAllRatings() {
        return ratingStorage.findAllRatings();
    }

    public Rating findRatingById(Long ratingId) {
        Optional<Rating> rating = ratingStorage.findRatingById(ratingId);

        if (rating.isEmpty()) {
            log.warn("Рейтинг с id = {} не найден.", ratingId);
            throw new NotFoundException("Рейтинг с id = " + ratingId + " не найден.");
        }

        return rating.get();
    }
}
