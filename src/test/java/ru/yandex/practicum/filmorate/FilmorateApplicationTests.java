package ru.yandex.practicum.filmorate;

import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;
import ru.yandex.practicum.filmorate.dto.FilmInsertDto;
import ru.yandex.practicum.filmorate.dto.UserInsertDto;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.model.Genre;
import ru.yandex.practicum.filmorate.model.Rating;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.film.FilmDbStorage;
import ru.yandex.practicum.filmorate.storage.genre.GenreDbStorage;
import ru.yandex.practicum.filmorate.storage.mappers.FilmRowMapper;
import ru.yandex.practicum.filmorate.storage.mappers.GenreRowMapper;
import ru.yandex.practicum.filmorate.storage.mappers.RatingRowMapper;
import ru.yandex.practicum.filmorate.storage.mappers.UserRowMapper;
import ru.yandex.practicum.filmorate.storage.rating.RatingDbStorage;
import ru.yandex.practicum.filmorate.storage.user.UserDbStorage;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@JdbcTest
@AutoConfigureTestDatabase
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Import({UserDbStorage.class, UserRowMapper.class, FilmDbStorage.class, FilmRowMapper.class, RatingDbStorage.class,
        RatingRowMapper.class, GenreDbStorage.class, GenreRowMapper.class})
public class FilmorateApplicationTests {

    /*Не стал добавлять тесты на все случаи жизни, т.к. большая часть проверяется скриптом на гитхабе*/

    private final UserDbStorage userStorage;
    private final FilmDbStorage filmStorage;
    private final RatingDbStorage ratingStorage;
    private final GenreDbStorage genreStorage;

    @Test
    public void testFindUserById() {

        UserInsertDto userInsertDto = new UserInsertDto();
        userInsertDto.setEmail("test1@mail.ru");
        userInsertDto.setLogin("login1");
        userInsertDto.setName("name1");
        userInsertDto.setBirthday(LocalDate.now().minusDays(1));

        Optional<User> createdUser = userStorage.addUser(userInsertDto);

        Optional<User> userOptional = userStorage.findUserById(createdUser.get().getId());

        assertThat(userOptional)
                .isPresent()
                .hasValueSatisfying(user -> {
                    assertThat(user).hasFieldOrPropertyWithValue("id", createdUser.get().getId());
                    assertThat(user).hasFieldOrPropertyWithValue("email", "test1@mail.ru");
                    assertThat(user).hasFieldOrPropertyWithValue("login", "login1");
                });
    }

    @Test
    public void testFindUserById_wrongId() {

        UserInsertDto userInsertDto = new UserInsertDto();
        userInsertDto.setEmail("test1@mail.ru");
        userInsertDto.setLogin("login1");
        userInsertDto.setName("name1");
        userInsertDto.setBirthday(LocalDate.now().minusDays(1));

        Optional<User> createdUser = userStorage.addUser(userInsertDto);

        Optional<User> userOptional = userStorage.findUserById(createdUser.get().getId() + 1);

        assertThat(userOptional).isEmpty();
    }

    @Test
    public void testFindAllUsers() {

        UserInsertDto userInsertDto = new UserInsertDto();
        userInsertDto.setEmail("test1@mail.ru");
        userInsertDto.setLogin("login1");
        userInsertDto.setName("name1");
        userInsertDto.setBirthday(LocalDate.now().minusDays(1));

        Optional<User> createdUser_1 = userStorage.addUser(userInsertDto);

        userInsertDto.setEmail("test2@mail.ru");
        userInsertDto.setLogin("login2");
        userInsertDto.setName("name2");
        userInsertDto.setBirthday(LocalDate.now().minusDays(1));

        Optional<User> createdUser_2 = userStorage.addUser(userInsertDto);

        Collection<User> users = userStorage.findAllUsers();

        assertThat(users)
                .isNotEmpty()
                .hasSize(2)
                .extracting(User::getId)
                .containsExactlyInAnyOrder(createdUser_1.get().getId(), createdUser_2.get().getId());
    }

    @Test
    public void testUpdateUser() {

        UserInsertDto userInsertDto = new UserInsertDto();
        userInsertDto.setEmail("test1@mail.ru");
        userInsertDto.setLogin("login1");
        userInsertDto.setName("name1");
        userInsertDto.setBirthday(LocalDate.now().minusDays(1));

        Optional<User> createdUser = userStorage.addUser(userInsertDto);

        Optional<User> updatedUser = userStorage.updateUser(createdUser.get().getId(), "update@email.ru", null, null, null);

        assertThat(updatedUser)
                .isPresent()
                .hasValueSatisfying(user -> {
                    assertThat(user).hasFieldOrPropertyWithValue("id", createdUser.get().getId());
                    assertThat(user).hasFieldOrPropertyWithValue("email", "update@email.ru");
                    assertThat(user).hasFieldOrPropertyWithValue("login", "login1");
                });
    }

    @Test
    public void testDeleteUser() {

        UserInsertDto userInsertDto = new UserInsertDto();
        userInsertDto.setEmail("test1@mail.ru");
        userInsertDto.setLogin("login1");
        userInsertDto.setName("name1");
        userInsertDto.setBirthday(LocalDate.now().minusDays(1));

        Optional<User> createdUser = userStorage.addUser(userInsertDto);

        userStorage.removeUser(createdUser.get().getId());

        Optional<User> user = userStorage.findUserById(createdUser.get().getId());

        assertThat(user).isEmpty();
    }

    @Test
    public void testFindUserFriends() {

        UserInsertDto userInsertDto = new UserInsertDto();
        userInsertDto.setEmail("test1@mail.ru");
        userInsertDto.setLogin("login1");
        userInsertDto.setName("name1");
        userInsertDto.setBirthday(LocalDate.now().minusDays(1));

        Optional<User> createdUser_1 = userStorage.addUser(userInsertDto);

        userInsertDto.setEmail("test2@mail.ru");
        userInsertDto.setLogin("login2");
        userInsertDto.setName("name2");
        userInsertDto.setBirthday(LocalDate.now().minusDays(1));

        Optional<User> createdUser_2 = userStorage.addUser(userInsertDto);

        userStorage.addFriend(createdUser_1.get().getId(), createdUser_2.get().getId());

        Collection<Long> friends = userStorage.findUserFriends(createdUser_1.get().getId());

        assertThat(friends)
                .isNotEmpty()
                .hasSize(1)
                .containsExactlyInAnyOrder(createdUser_2.get().getId());
    }

    @Test
    public void testFindUsersCommonFriends() {

        UserInsertDto userInsertDto = new UserInsertDto();
        userInsertDto.setEmail("test1@mail.ru");
        userInsertDto.setLogin("login1");
        userInsertDto.setName("name1");
        userInsertDto.setBirthday(LocalDate.now().minusDays(1));

        Optional<User> createdUser_1 = userStorage.addUser(userInsertDto);

        userInsertDto.setEmail("test2@mail.ru");
        userInsertDto.setLogin("login2");
        userInsertDto.setName("name2");
        userInsertDto.setBirthday(LocalDate.now().minusDays(1));

        Optional<User> createdUser_2 = userStorage.addUser(userInsertDto);

        userInsertDto.setEmail("test3@mail.ru");
        userInsertDto.setLogin("login3");
        userInsertDto.setName("name3");
        userInsertDto.setBirthday(LocalDate.now().minusDays(1));

        Optional<User> createdUser_3 = userStorage.addUser(userInsertDto);

        userStorage.addFriend(createdUser_1.get().getId(), createdUser_2.get().getId());
        userStorage.addFriend(createdUser_3.get().getId(), createdUser_2.get().getId());

        Collection<Long> friends = userStorage.findUsersCommonFriends(createdUser_1.get().getId(), createdUser_3.get().getId());

        assertThat(friends)
                .isNotEmpty()
                .hasSize(1)
                .containsExactlyInAnyOrder(createdUser_2.get().getId());
    }

    @Test
    public void testRemoveFriend() {

        UserInsertDto userInsertDto = new UserInsertDto();
        userInsertDto.setEmail("test1@mail.ru");
        userInsertDto.setLogin("login1");
        userInsertDto.setName("name1");
        userInsertDto.setBirthday(LocalDate.now().minusDays(1));

        Optional<User> createdUser_1 = userStorage.addUser(userInsertDto);

        userInsertDto.setEmail("test2@mail.ru");
        userInsertDto.setLogin("login2");
        userInsertDto.setName("name2");
        userInsertDto.setBirthday(LocalDate.now().minusDays(1));

        Optional<User> createdUser_2 = userStorage.addUser(userInsertDto);

        userInsertDto.setEmail("test3@mail.ru");
        userInsertDto.setLogin("login3");
        userInsertDto.setName("name3");
        userInsertDto.setBirthday(LocalDate.now().minusDays(1));

        Optional<User> createdUser_3 = userStorage.addUser(userInsertDto);

        userStorage.addFriend(createdUser_1.get().getId(), createdUser_2.get().getId());
        userStorage.addFriend(createdUser_1.get().getId(), createdUser_3.get().getId());
        userStorage.removeFriend(createdUser_1.get().getId(), createdUser_3.get().getId());

        Collection<Long> friends = userStorage.findUserFriends(createdUser_1.get().getId());

        assertThat(friends)
                .isNotEmpty()
                .hasSize(1)
                .containsExactlyInAnyOrder(createdUser_2.get().getId());
    }

    @Test
    public void testFindFilmById() {

        FilmInsertDto filmInsertDto = new FilmInsertDto();
        filmInsertDto.setName("film1");
        filmInsertDto.setDescription("description1");
        filmInsertDto.setReleaseDate(LocalDate.now().minusYears(1));
        filmInsertDto.setDuration(1);
        filmInsertDto.setMpa(ratingStorage.findRatingById(1L).get());
        filmInsertDto.setGenres(Set.of(genreStorage.findGenreById(1L).get(), genreStorage.findGenreById(3L).get()));

        Optional<Film> createdFilm = filmStorage.addFilm(filmInsertDto);

        Optional<Film> optionalFilm = filmStorage.findFilmById(createdFilm.get().getId());

        Collection<Genre> genres = filmStorage.findFilmGenres(optionalFilm.get().getId());

        Rating rating = filmStorage.findFilmRating(optionalFilm.get().getId());

        assertThat(optionalFilm)
                .isPresent()
                .hasValueSatisfying(film -> {
                    assertThat(film).hasFieldOrPropertyWithValue("id", optionalFilm.get().getId());
                    assertThat(film).hasFieldOrPropertyWithValue("name", "film1");
                    assertThat(film).hasFieldOrPropertyWithValue("description", "description1");
                });

        assertThat(rating)
                .hasFieldOrPropertyWithValue("id", 1L);

        assertThat(genres)
                .isNotEmpty()
                .hasSize(2)
                .extracting(Genre::getId)
                .containsExactlyInAnyOrder(1L, 3L);
    }

    @Test
    public void testFindFilmById_wrongId() {

        FilmInsertDto filmInsertDto = new FilmInsertDto();
        filmInsertDto.setName("film1");
        filmInsertDto.setDescription("description1");
        filmInsertDto.setReleaseDate(LocalDate.now().minusYears(1));
        filmInsertDto.setDuration(1);
        filmInsertDto.setMpa(ratingStorage.findRatingById(1L).get());

        Optional<Film> createdFilm = filmStorage.addFilm(filmInsertDto);

        Optional<Film> optionalFilm = filmStorage.findFilmById(createdFilm.get().getId() + 1);

        assertThat(optionalFilm)
                .isEmpty();
    }

    @Test
    public void testFindALlFilms() {

        FilmInsertDto filmInsertDto = new FilmInsertDto();
        filmInsertDto.setName("film1");
        filmInsertDto.setDescription("description1");
        filmInsertDto.setReleaseDate(LocalDate.now().minusYears(1));
        filmInsertDto.setDuration(1);
        filmInsertDto.setMpa(ratingStorage.findRatingById(1L).get());

        Optional<Film> createdFilm_1 = filmStorage.addFilm(filmInsertDto);

        filmInsertDto = new FilmInsertDto();
        filmInsertDto.setName("film2");
        filmInsertDto.setDescription("description2");
        filmInsertDto.setReleaseDate(LocalDate.now().minusYears(2));
        filmInsertDto.setDuration(2);
        filmInsertDto.setMpa(ratingStorage.findRatingById(2L).get());

        Optional<Film> createdFilm_2 = filmStorage.addFilm(filmInsertDto);

        Collection<Film> films = filmStorage.findALlFilms();

        assertThat(films)
                .isNotEmpty()
                .hasSize(2)
                .extracting(Film::getId)
                .containsExactlyInAnyOrder(createdFilm_1.get().getId(), createdFilm_2.get().getId());
    }

    @Test
    public void testSaveFilmLikes() {

        FilmInsertDto filmInsertDto = new FilmInsertDto();
        filmInsertDto.setName("film1");
        filmInsertDto.setDescription("description1");
        filmInsertDto.setReleaseDate(LocalDate.now().minusYears(1));
        filmInsertDto.setDuration(1);
        filmInsertDto.setMpa(ratingStorage.findRatingById(1L).get());

        Optional<Film> createdFilm = filmStorage.addFilm(filmInsertDto);

        UserInsertDto userInsertDto = new UserInsertDto();
        userInsertDto.setEmail("test1@mail.ru");
        userInsertDto.setLogin("login1");
        userInsertDto.setName("name1");
        userInsertDto.setBirthday(LocalDate.now().minusDays(1));

        Optional<User> createdUser = userStorage.addUser(userInsertDto);

        filmStorage.saveFilmLikes(createdFilm.get().getId(), createdUser.get().getId());

        Optional<Film> optionalFilm = filmStorage.findFilmById(createdFilm.get().getId());

        Collection<Long> likes = filmStorage.findFilmLikes(optionalFilm.get().getId());

        assertThat(optionalFilm)
                .isPresent()
                .hasValueSatisfying(film -> {
                    assertThat(film).hasFieldOrPropertyWithValue("id", optionalFilm.get().getId());
                    assertThat(film).hasFieldOrPropertyWithValue("name", "film1");
                    assertThat(film).hasFieldOrPropertyWithValue("description", "description1");
                });

        assertThat(likes)
                .isNotEmpty()
                .hasSize(1)
                .containsExactlyInAnyOrder(createdUser.get().getId());

    }

    @Test
    public void testRemoveFilmLikes() {

        FilmInsertDto filmInsertDto = new FilmInsertDto();
        filmInsertDto.setName("film1");
        filmInsertDto.setDescription("description1");
        filmInsertDto.setReleaseDate(LocalDate.now().minusYears(1));
        filmInsertDto.setDuration(1);
        filmInsertDto.setMpa(ratingStorage.findRatingById(1L).get());

        Optional<Film> createdFilm = filmStorage.addFilm(filmInsertDto);

        UserInsertDto userInsertDto = new UserInsertDto();
        userInsertDto.setEmail("test1@mail.ru");
        userInsertDto.setLogin("login1");
        userInsertDto.setName("name1");
        userInsertDto.setBirthday(LocalDate.now().minusDays(1));

        Optional<User> createdUser_1 = userStorage.addUser(userInsertDto);

        userInsertDto = new UserInsertDto();
        userInsertDto.setEmail("test2@mail.ru");
        userInsertDto.setLogin("login2");
        userInsertDto.setName("name2");
        userInsertDto.setBirthday(LocalDate.now().minusDays(1));

        Optional<User> createdUser_2 = userStorage.addUser(userInsertDto);

        filmStorage.saveFilmLikes(createdFilm.get().getId(), createdUser_1.get().getId());
        filmStorage.saveFilmLikes(createdFilm.get().getId(), createdUser_2.get().getId());
        filmStorage.removeFilmLikes(createdFilm.get().getId(), createdUser_2.get().getId());

        Optional<Film> optionalFilm = filmStorage.findFilmById(createdFilm.get().getId());

        Collection<Long> likes = filmStorage.findFilmLikes(optionalFilm.get().getId());

        assertThat(optionalFilm)
                .isPresent()
                .hasValueSatisfying(film -> {
                    assertThat(film).hasFieldOrPropertyWithValue("id", optionalFilm.get().getId());
                    assertThat(film).hasFieldOrPropertyWithValue("name", "film1");
                    assertThat(film).hasFieldOrPropertyWithValue("description", "description1");
                });

        assertThat(likes)
                .isNotEmpty()
                .hasSize(1)
                .containsExactlyInAnyOrder(createdUser_1.get().getId());

    }

    @Test
    public void testUpdateFilm() {

        FilmInsertDto filmInsertDto = new FilmInsertDto();
        filmInsertDto.setName("film1");
        filmInsertDto.setDescription("description1");
        filmInsertDto.setReleaseDate(LocalDate.now().minusYears(1));
        filmInsertDto.setDuration(1);
        filmInsertDto.setMpa(ratingStorage.findRatingById(1L).get());
        filmInsertDto.setGenres(Set.of(genreStorage.findGenreById(1L).get(), genreStorage.findGenreById(3L).get()));

        Optional<Film> createdFilm = filmStorage.addFilm(filmInsertDto);

        Optional<Film> updatedlFilm = filmStorage.updateFilm(createdFilm.get().getId(), "new name", null, null, null, null);

        assertThat(updatedlFilm)
                .isPresent()
                .hasValueSatisfying(film -> {
                    assertThat(film).hasFieldOrPropertyWithValue("id", createdFilm.get().getId());
                    assertThat(film).hasFieldOrPropertyWithValue("name", "new name");
                    assertThat(film).hasFieldOrPropertyWithValue("description", "description1");
                });
    }

    @Test
    public void testRemoveFilm() {

        FilmInsertDto filmInsertDto = new FilmInsertDto();
        filmInsertDto.setName("film1");
        filmInsertDto.setDescription("description1");
        filmInsertDto.setReleaseDate(LocalDate.now().minusYears(1));
        filmInsertDto.setDuration(1);
        filmInsertDto.setMpa(ratingStorage.findRatingById(1L).get());

        Optional<Film> createdFilm_1 = filmStorage.addFilm(filmInsertDto);

        filmInsertDto = new FilmInsertDto();
        filmInsertDto.setName("film2");
        filmInsertDto.setDescription("description2");
        filmInsertDto.setReleaseDate(LocalDate.now().minusYears(2));
        filmInsertDto.setDuration(2);
        filmInsertDto.setMpa(ratingStorage.findRatingById(2L).get());

        Optional<Film> createdFilm_2 = filmStorage.addFilm(filmInsertDto);

        filmStorage.removeFilm(createdFilm_2.get().getId());

        Collection<Film> films = filmStorage.findALlFilms();

        assertThat(films)
                .isNotEmpty()
                .hasSize(1)
                .extracting(Film::getId)
                .containsExactlyInAnyOrder(createdFilm_1.get().getId());
    }

    @Test
    public void testFindPopularFilms() {

        FilmInsertDto filmInsertDto = new FilmInsertDto();
        filmInsertDto.setName("film1");
        filmInsertDto.setDescription("description1");
        filmInsertDto.setReleaseDate(LocalDate.now().minusYears(1));
        filmInsertDto.setDuration(1);
        filmInsertDto.setMpa(ratingStorage.findRatingById(1L).get());

        Optional<Film> createdFilm_1 = filmStorage.addFilm(filmInsertDto);

        filmInsertDto = new FilmInsertDto();
        filmInsertDto.setName("film2");
        filmInsertDto.setDescription("description2");
        filmInsertDto.setReleaseDate(LocalDate.now().minusYears(2));
        filmInsertDto.setDuration(2);
        filmInsertDto.setMpa(ratingStorage.findRatingById(2L).get());

        Optional<Film> createdFilm_2 = filmStorage.addFilm(filmInsertDto);

        filmInsertDto = new FilmInsertDto();
        filmInsertDto.setName("film3");
        filmInsertDto.setDescription("description3");
        filmInsertDto.setReleaseDate(LocalDate.now().minusYears(3));
        filmInsertDto.setDuration(3);
        filmInsertDto.setMpa(ratingStorage.findRatingById(3L).get());

        Optional<Film> createdFilm_3 = filmStorage.addFilm(filmInsertDto);

        UserInsertDto userInsertDto = new UserInsertDto();
        userInsertDto.setEmail("test1@mail.ru");
        userInsertDto.setLogin("login1");
        userInsertDto.setName("name1");
        userInsertDto.setBirthday(LocalDate.now().minusDays(1));

        Optional<User> createdUser_1 = userStorage.addUser(userInsertDto);

        userInsertDto = new UserInsertDto();
        userInsertDto.setEmail("test2@mail.ru");
        userInsertDto.setLogin("login2");
        userInsertDto.setName("name2");
        userInsertDto.setBirthday(LocalDate.now().minusDays(2));

        Optional<User> createdUser_2 = userStorage.addUser(userInsertDto);

        filmStorage.saveFilmLikes(createdFilm_1.get().getId(), createdUser_1.get().getId());
        filmStorage.saveFilmLikes(createdFilm_1.get().getId(), createdUser_2.get().getId());

        filmStorage.saveFilmLikes(createdFilm_2.get().getId(), createdUser_1.get().getId());
        filmStorage.saveFilmLikes(createdFilm_2.get().getId(), createdUser_2.get().getId());

        filmStorage.saveFilmLikes(createdFilm_3.get().getId(), createdUser_2.get().getId());

        Collection<Film> films = filmStorage.findPopularFilms(2);

        assertThat(films)
                .isNotEmpty()
                .hasSize(2)
                .extracting(Film::getId)
                .containsExactlyInAnyOrder(createdFilm_1.get().getId(), createdFilm_2.get().getId());

    }

    @Test
    public void testFindAllRatings() {

        Collection<Rating> rating = ratingStorage.findAllRatings();

        assertThat(rating)
                .isNotEmpty()
                .hasSize(5)
                .extracting(Rating::getId)
                .containsExactlyInAnyOrder(1L, 2L, 3L, 4L, 5L);

        assertThat(rating)
                .isNotEmpty()
                .hasSize(5)
                .extracting(Rating::getName)
                .containsExactlyInAnyOrder("G", "PG", "PG-13", "R", "NC-17");
    }

    @Test
    public void testFindAllGenres() {

        Collection<Genre> genres = genreStorage.findAllGenres();

        assertThat(genres)
                .isNotEmpty()
                .hasSize(6)
                .extracting(Genre::getId)
                .containsExactlyInAnyOrder(1L, 2L, 3L, 4L, 5L, 6L);

        assertThat(genres)
                .isNotEmpty()
                .hasSize(6)
                .extracting(Genre::getName)
                .containsExactlyInAnyOrder("Комедия", "Драма", "Мультфильм", "Триллер", "Документальный", "Боевик");
    }
}
