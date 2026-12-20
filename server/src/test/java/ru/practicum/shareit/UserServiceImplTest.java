package ru.practicum.shareit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.user.UserRepository;
import ru.practicum.shareit.user.UserService;
import ru.practicum.shareit.user.dto.UserDto;
import ru.practicum.shareit.user.model.User;

import java.util.List;

import static org.hibernate.validator.internal.util.Contracts.assertNotNull;
import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest
@Transactional
public class UserServiceImplTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Test
    void addUser_SavesUserAndReturnsUserDto() {
        UserDto dto = new UserDto();
        dto.setName("John Doe");
        dto.setEmail("john@example.com");

        UserDto created = userService.addUser(dto);

        assertNotNull(created);
        assertNotNull(created.getId());
        assertEquals("John Doe", created.getName());
        assertEquals("john@example.com", created.getEmail());

        User saved = userRepository.findById(created.getId()).orElseThrow();
        assertEquals("John Doe", saved.getName());
        assertEquals("john@example.com", saved.getEmail());
    }

    @Test
    void getUser_ReturnsUserDto() {
        User user = createUser("Jane Doe", "jane@example.com");

        UserDto result = userService.getUser(user.getId());

        assertNotNull(result);
        assertEquals(user.getId(), result.getId());
        assertEquals("Jane Doe", result.getName());
        assertEquals("jane@example.com", result.getEmail());
    }

    @Test
    void getAllUsers_ReturnsAllUsers() {
        createUser("Alice", "alice@example.com");
        createUser("Bob", "bob@example.com");

        List<UserDto> users = userService.getAllUsers();

        assertEquals(2, users.size());
        assertTrue(users.stream().anyMatch(
                user -> user.getEmail().equals("alice@example.com")));
        assertTrue(users.stream().anyMatch(
                user -> user.getEmail().equals("bob@example.com")));
    }

    @Test
    void updateUser_UpdatesUserFields() {
        User user = createUser("Charlie", "charlie@example.com");

        UserDto updateDto = new UserDto();
        updateDto.setName("Charles");
        updateDto.setEmail("charles@example.com");

        UserDto updated = userService.updateUser(updateDto, user.getId());

        assertNotNull(updated);
        assertEquals(user.getId(), updated.getId());
        assertEquals("Charles", updated.getName());
        assertEquals("charles@example.com", updated.getEmail());

        User saved = userRepository.findById(user.getId()).orElseThrow();
        assertEquals("Charles", saved.getName());
        assertEquals("charles@example.com", saved.getEmail());
    }

    @Test
    void deleteUser_RemovesUserFromDatabase() {
        User user = createUser("David", "david@example.com");

        userService.deleteUser(user.getId());

        assertFalse(userRepository.existsById(user.getId()));
    }

    private User createUser(String name, String email) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        return userRepository.save(user);
    }
}
