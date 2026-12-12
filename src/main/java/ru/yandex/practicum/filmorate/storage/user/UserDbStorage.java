package ru.yandex.practicum.filmorate.storage.user;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.filmorate.dto.UserInsertDto;
import ru.yandex.practicum.filmorate.exceptions.InternalServerException;
import ru.yandex.practicum.filmorate.model.User;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.*;

@Repository("dbUserStorage")
@Slf4j
@Getter
public class UserDbStorage implements UserStorage {

    protected final JdbcTemplate jdbc;
    protected final NamedParameterJdbcTemplate namedJdbc;
    protected final RowMapper<User> userMapper;

    public UserDbStorage(JdbcTemplate jdbc, NamedParameterJdbcTemplate namedJdbc, RowMapper<User> userMapper) {
        this.jdbc = jdbc;
        this.namedJdbc = namedJdbc;
        this.userMapper = userMapper;
    }

    @Override
    public Collection<User> findAllUsers() {
        String findAllUsersQuery = "select " +
                "* " +
                "from users ";

        return jdbc.query(findAllUsersQuery, userMapper);
    }

    @Override
    public Optional<User> findUserById(Long userId) {
        String findUserByIdQuery = "select " +
                "* " +
                "from users u " +
                "where u.id = ? ";

        try {
            User user = jdbc.queryForObject(findUserByIdQuery, userMapper, userId);
            return Optional.ofNullable(user);
        } catch (EmptyResultDataAccessException e) {
            log.error("Ошибка при поиске пользователя", e);
            return Optional.empty();
        }
    }

    @Override
    public Optional<User> findUserByEmail(String email) {

        String findUserByEmailQuery = "select " +
                "* " +
                "from users u " +
                "where u.email = ?";

        return jdbc.query(findUserByEmailQuery, userMapper, email).stream().findFirst();
    }

    @Override
    public Optional<User> findUserByLogin(String login) {

        String findUserByLoginQuery = "select " +
                "* " +
                "from users u " +
                "where u.login = ?";

        return jdbc.query(findUserByLoginQuery, userMapper, login).stream().findFirst();
    }

    @Override
    public Optional<User> addUser(UserInsertDto newUser) {
        String addUserQuery = "insert into users (email, login, name, birthday) values (?, ?, ?, ?)";

        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection
                    .prepareStatement(addUserQuery, Statement.RETURN_GENERATED_KEYS);
            ps.setObject(1, newUser.getEmail());
            ps.setObject(2, newUser.getLogin());
            ps.setObject(3, newUser.getName());
            ps.setObject(4, newUser.getBirthday());

            return ps;
        }, keyHolder);

        Long id = keyHolder.getKeyAs(Long.class);

        if (id != null) {

            return findUserById(id);
        } else {
            log.warn("Не удалось сохранить данные");
            throw new InternalServerException("Не удалось сохранить данные");
        }
    }

    @Override
    public Optional<User> updateUser(Long userId, String newEmail, String newLogin, String newName, LocalDate newBirthDay) {
        String updateUserDynamicQuery = "update users u " +
                "set ";

        Map<String, Object> params = new HashMap<>();

        if (newEmail != null && !newEmail.isBlank()) {
            updateUserDynamicQuery += "u.email = :newEmail, ";
            params.put("newEmail", newEmail);
        }
        if (newLogin != null && !newLogin.isBlank()) {
            updateUserDynamicQuery += "u.login = :newLogin, ";
            params.put("newLogin", newLogin);
        }
        if (newName != null && !newName.isBlank()) {
            updateUserDynamicQuery += "u.name = :newName, ";
            params.put("newName", newName);
        }
        if (newBirthDay != null) {
            updateUserDynamicQuery += "u.birthday = :newBirthDay, ";
            params.put("newBirthDay", newBirthDay);
        }

        updateUserDynamicQuery += "u.id = :userId " + /*строка нужна, чтобы блок set не заканчивался запятой и все заапдейтить за раз*/
                "where u.id = :userId";
        params.put("userId", userId);
        namedJdbc.update(updateUserDynamicQuery, params);

        return findUserById(userId);
    }

    @Override
    public void removeUser(Long userId) {
        String removeUserQuery = "delete from users u where u.id = ?";

        jdbc.update(removeUserQuery, userId);
    }

    @Override
    public Collection<Long> findUserFriends(Long userId) {
        String findUserFriendsQuery = "select " +
                "u1.id " +
                "from users u1 " +
                "where u1.id in " +
                "(" +
                "select " +
                "f.friend_id " +
                "from users u " +
                "join users_friends f on u.id = f.user_id " +
                "where u.id = ? " +
                ")";

        return jdbc.queryForList(findUserFriendsQuery, Long.class, userId);
    }

    @Override
    public Collection<Long> findUsersCommonFriends(Long userId, Long otherUserId) {
        String commonFriendsQuery = "select " +
                "u1.friend_id " +
                "from users_friends u1 " +
                "join users_friends u2 on u1.friend_id = u2.friend_id " +
                "and u1.user_id = ? " +
                "and u2.user_id = ? ";

        return jdbc.queryForList(commonFriendsQuery, Long.class, userId, otherUserId);
    }

    public void addFriend(Long userId, Long friendId) {
        String addFriendQuery = "insert into users_friends values(?, ?)";

        jdbc.update(addFriendQuery, userId, friendId);
    }

    public void removeFriend(Long userId, Long friendId) {
        String removeFriendQuery = "delete from users_friends u " +
                "where u.user_id = ? " +
                "and u.friend_id = ? ";

        jdbc.update(removeFriendQuery, userId, friendId);
    }
}
