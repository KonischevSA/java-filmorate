package ru.yandex.practicum.filmorate.storage.user;

import ru.yandex.practicum.filmorate.dto.UserInsertDto;
import ru.yandex.practicum.filmorate.model.User;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Optional;

public interface UserStorage {

    Collection<User> findAllUsers();

    Optional<User> findUserById(Long id);

    Optional<User> findUserByEmail(String email);

    Optional<User> findUserByLogin(String login);

    Optional<User> addUser(UserInsertDto user);

    Optional<User> updateUser(Long userId, String newEmail, String newLogin, String newName, LocalDate newBirthDay);

    void removeUser(Long userId);

    Collection<Long> findUserFriends(Long userId);

    Collection<Long> findUsersCommonFriends(Long userId, Long otherUserId);

    void addFriend(Long userId, Long friendId);

    void removeFriend(Long userId, Long friendId);
}
