package ru.yandex.practicum.filmorate.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.dto.UserDto;
import ru.yandex.practicum.filmorate.dto.UserInsertDto;
import ru.yandex.practicum.filmorate.exceptions.DuplicatedDataException;
import ru.yandex.practicum.filmorate.exceptions.NotFoundException;
import ru.yandex.practicum.filmorate.mapper.UserMapper;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.dto.UserUpdateDto;
import ru.yandex.practicum.filmorate.storage.user.UserStorage;

import java.time.LocalDate;
import java.util.*;

@Service
@Slf4j
public class UserService {
    private final UserStorage userStorage;

    public UserService(@Qualifier("dbUserStorage") UserStorage userStorage) {
        this.userStorage = userStorage;
    }

    public Collection<UserDto> findAllUsers() {
        Collection<UserDto> usersDto = new HashSet<>();

        for (User user : userStorage.findAllUsers()) {
            UserDto userDto = UserMapper.mapUserToUserDto(user);
            userDto.setFriends(new HashSet<>(userStorage.findUserFriends(user.getId())));
            usersDto.add(userDto);
        }

        return usersDto.stream().sorted((o1, o2) -> Math.toIntExact(o1.getId() - o2.getId())).toList();
    }

    public UserDto findUserById(Long userId) {
        Optional<User> user = userStorage.findUserById(userId);

        if (user.isEmpty()) {
            log.warn("Пользователь с id = {} не найден.", userId);
            throw new NotFoundException("Пользователь с id = " + userId + " не найден.");
        }

        UserDto userDto = UserMapper.mapUserToUserDto(user.get());
        userDto.setFriends(new HashSet<>(userStorage.findUserFriends(userId)));

        return userDto;
    }

    public UserDto create(UserInsertDto newUser) {

        log.info("Получен запрос на создание пользователя:\n{}", newUser);

        if (userStorage.findUserByEmail(newUser.getEmail()).isPresent()) {
            log.warn("Значение поля email \"{}\" уже используется.", newUser.getEmail());
            throw new DuplicatedDataException("Значение поля email " + newUser.getEmail() + " уже используется.");
        }

        if (userStorage.findUserByLogin(newUser.getLogin()).isPresent()) {
            log.warn("Значение поля login \"{}\" уже используется.", newUser.getLogin());
            throw new DuplicatedDataException("Значение поля login " + newUser.getLogin() + " уже используется.");
        }

        if (newUser.getName() == null || newUser.getName().isBlank()) {
            newUser.setName(newUser.getLogin());
            log.warn("Отсутствует значение поля name. Вместо него использовано значение поля login.");
        }

        Optional<User> user = userStorage.addUser(newUser);
        UserDto userDto = UserMapper.mapUserToUserDto(user.get());
        userDto.setFriends(new HashSet<>(userStorage.findUserFriends(user.get().getId())));

        log.info("Добавлен новый пользователь:\n{}", newUser);

        return userDto;
    }

    public UserDto update(UserUpdateDto userUpdateDto) {

        log.info("Получен запрос на обновление информации о пользователе:\n{}", userUpdateDto);

        Optional<User> user = userStorage.findUserById(userUpdateDto.getId());

        if (user.isPresent()) {

            User oldUser = user.get();
            log.info("Найден пользователь с id = {}\n{}", oldUser.getId(), oldUser);

            Optional<User> tmpUser;
            String newEmail = null;
            String newLogin = null;
            String newName = null;
            LocalDate newBirthDay = null;

            if (userUpdateDto.getEmail() != null && !userUpdateDto.getEmail().isBlank() && !oldUser.getEmail().equals(userUpdateDto.getEmail())) {

                tmpUser = userStorage.findUserByEmail(userUpdateDto.getEmail());

                if (tmpUser.isPresent() && !tmpUser.get().getId().equals(userUpdateDto.getId())) {
                    log.warn("Значение поля email \"{}\" уже используется.", userUpdateDto.getEmail());
                    throw new DuplicatedDataException("Значение поля email " + userUpdateDto.getEmail() + " уже используется.");
                } else {
                    newEmail = userUpdateDto.getEmail();
                }
            }
            if (userUpdateDto.getLogin() != null && !userUpdateDto.getLogin().isBlank() && !oldUser.getLogin().equals(userUpdateDto.getLogin())) {

                tmpUser = userStorage.findUserByLogin(userUpdateDto.getLogin());

                if (tmpUser.isPresent() && !tmpUser.get().getId().equals(userUpdateDto.getId())) {
                    log.warn("Значение поля login \"{}\" уже используется.", userUpdateDto.getLogin());
                    throw new DuplicatedDataException("Значение поля login " + userUpdateDto.getLogin() + " уже используется.");
                }

                if (userUpdateDto.getName() == null && oldUser.getName().equals(oldUser.getLogin())) {
                    log.info("Отсутствует информация по обновлению поля name. Текущее значение совпадает с полем login. Поле name будет обновлено из поля login.");
                    newName = userUpdateDto.getLogin();
                }

                newLogin = userUpdateDto.getLogin();
            }
            if (userUpdateDto.getName() != null && !userUpdateDto.getName().isBlank() && !oldUser.getName().equals(userUpdateDto.getName())) {
                newName = userUpdateDto.getName();
            }
            if (userUpdateDto.getBirthday() != null && !oldUser.getBirthday().equals(userUpdateDto.getBirthday())) {
                newBirthDay = userUpdateDto.getBirthday();
            }

            Optional<User> updatedUser = userStorage.updateUser(oldUser.getId(), newEmail, newLogin, newName, newBirthDay);
            log.info("Обновленный пользователь \n{}", updatedUser);

            UserDto userDto = UserMapper.mapUserToUserDto(updatedUser.get());
            userDto.setFriends(new HashSet<>(userStorage.findUserFriends(updatedUser.get().getId())));


            return userDto;
        }

        log.warn("Пользователь с id = {} не найден.", userUpdateDto.getId());
        throw new NotFoundException("Пользователь с id = " + userUpdateDto.getId() + " не найден.");
    }

    public UserDto addFriend(Long userId, Long friendId) {

        if (Objects.equals(userId, friendId)) {
            log.warn("id пользователя не должно совпадать с id добавляемого друга");
            throw new DuplicatedDataException("id пользователя не должно совпадать с id добавляемого друга");
        }

        Optional<User> user = userStorage.findUserById(userId);
        Optional<User> friend = userStorage.findUserById(friendId);

        if (user.isEmpty()) {
            log.warn("Пользователь с id = {} не найден.", userId);
            throw new NotFoundException("Пользователь с id = " + userId + " не найден.");
        }

        if (friend.isEmpty()) {
            log.warn("Пользователь с id = {} не найден.", friendId);
            throw new NotFoundException("Пользователь с id = " + friendId + " не найден.");
        }

        userStorage.addFriend(userId, friendId);
        user = userStorage.findUserById(userId);

        UserDto userDto = UserMapper.mapUserToUserDto(user.get());
        userDto.setFriends(new HashSet<>(userStorage.findUserFriends(userId)));

        return userDto;
    }

    public UserDto removeFriend(Long userId, Long friendId) {

        if (Objects.equals(userId, friendId)) {
            log.warn("id пользователя не должно совпадать с id удаляемого друга");
            throw new DuplicatedDataException("id пользователя не должно совпадать с id удаляемого друга");
        }

        Optional<User> user = userStorage.findUserById(userId);
        Optional<User> friend = userStorage.findUserById(friendId);

        if (user.isEmpty()) {
            log.warn("Пользователь с id = {} не найден.", userId);
            throw new NotFoundException("Пользователь с id = " + userId + " не найден.");
        }

        if (friend.isEmpty()) {
            log.warn("Пользователь с id = {} не найден.", friendId);
            throw new NotFoundException("Пользователь с id = " + friendId + " не найден.");
        }

        userStorage.removeFriend(userId, friendId);
        user = userStorage.findUserById(userId);

        UserDto userDto = UserMapper.mapUserToUserDto(user.get());
        userDto.setFriends(new HashSet<>(userStorage.findUserFriends(userId)));

        return userDto;
    }

    public Collection<UserDto> findUserFriends(Long userId) {
        Optional<User> user = userStorage.findUserById(userId);
        Collection<UserDto> userFriends = new HashSet<>();

        if (user.isPresent()) {

            for (Long friendId : userStorage.findUserFriends(userId)) {
                Optional<User> friend = userStorage.findUserById(friendId);
                if (friend.isPresent()) {
                    UserDto userDtoFriend = UserMapper.mapUserToUserDto(friend.get());
                    userDtoFriend.setFriends(new HashSet<>(userStorage.findUserFriends(userId)));
                    userFriends.add(userDtoFriend);
                }
            }
            return userFriends;

        } else {
            log.warn("Пользователь с id = {} не найден.", userId);
            throw new NotFoundException("Пользователь с id = " + userId + " не найден.");
        }
    }

    public Collection<UserDto> findUsersCommonFriends(Long userId, Long otherUserId) {
        if (Objects.equals(userId, otherUserId)) {
            log.warn("id пользователя не должно совпадать с id другого пользователя");
            throw new DuplicatedDataException("id пользователя не должно совпадать с id другого пользователя");
        }

        Optional<User> user = userStorage.findUserById(userId);
        Optional<User> otherUser = userStorage.findUserById(otherUserId);

        if (user.isEmpty()) {
            log.warn("Пользователь с id = {} не найден.", userId);
            throw new NotFoundException("Пользователь с id = " + userId + " не найден.");
        }

        if (otherUser.isEmpty()) {
            log.warn("Пользователь с id = {} не найден.", otherUserId);
            throw new NotFoundException("Пользователь с id = " + otherUserId + " не найден.");
        }

        Collection<UserDto> commonFriends = new HashSet<>();
        for (Long friendId : userStorage.findUsersCommonFriends(userId, otherUserId)) {
            Optional<User> friend = userStorage.findUserById(friendId);
            if (friend.isPresent()) {
                UserDto userDtoFriend = UserMapper.mapUserToUserDto(friend.get());
                userDtoFriend.setFriends(new HashSet<>(userStorage.findUserFriends(friendId)));
                commonFriends.add(userDtoFriend);
            }
        }

        return commonFriends;
    }

    public void removeUser(Long id) {
        Optional<User> user = userStorage.findUserById(id);

        if (user.isPresent()) {
            log.info("Удаление пользователя: \n{}", user.get());

            userStorage.removeUser(id);
        } else {
            log.warn("Пользователь с id = {} не найден.", id);
            throw new NotFoundException("Пользователь с id = " + id + " не найден.");
        }
    }
}
