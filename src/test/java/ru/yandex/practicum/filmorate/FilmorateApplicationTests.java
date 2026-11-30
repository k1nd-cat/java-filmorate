package ru.yandex.practicum.filmorate;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.model.User;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class FilmorateApplicationTests {

    private static ValidatorFactory factory;
    private static Validator validator;

    private Film film;
    private User user;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void contextLoads() {
    }

    @BeforeAll
    static void setupValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        factory.close();
    }

    @BeforeEach
    void setUpModels() {
        film = Film.builder()
                .name("Звездные войны")
                .description("Фильм о космосе")
                .releaseDate(LocalDate.of(1977, 5, 25))
                .duration(121)
                .build();

        user = User.builder()
                .email("user@example.com")
                .login("user")
                .name("Иван")
                .birthday(LocalDate.of(2003, 2, 10))
                .build();
    }

    @Test
    void acceptValidFilm() {
        assertTrue(validator.validate(film).isEmpty());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void rejectBlankFilmName(String name) {
        film.setName(name);
        assertInvalidField(film, "name");
    }

    @Test
    void acceptDescriptionWith200Characters() {
        film.setDescription("a".repeat(200));

        assertTrue(validator.validate(film).isEmpty());
    }

    @Test
    void rejectDescriptionWith201Characters() {
        film.setDescription("a".repeat(201));

        assertInvalidField(film, "description");
    }

    @Test
    void acceptEarliestReleaseDate() {
        film.setReleaseDate(LocalDate.of(1895, 12, 28));

        assertTrue(validator.validate(film).isEmpty());
    }

    @Test
    void rejectReleaseDateBeforeMinimum() {
        film.setReleaseDate(LocalDate.of(1895, 12, 27));

        assertInvalidField(film, "releaseDateValid");
    }

    @Test
    void rejectNullReleaseDate() {
        film.setReleaseDate(null);

        assertInvalidField(film, "releaseDate");
    }



    @ParameterizedTest
    @NullSource
    @ValueSource(ints = {0, -1})
    void rejectInvalidDuration(Integer duration) {
        film.setDuration(duration);

        assertInvalidField(film, "duration");
    }

    @Test
    void acceptDurationOfOneMinute() {
        film.setDuration(1);

        assertTrue(validator.validate(film).isEmpty());
    }

    @Test
    void acceptValidUser() {
        assertTrue(validator.validate(user).isEmpty());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "user.example.com", "user@"})
    void rejectInvalidEmail(String email) {
        user.setEmail(email);

        assertInvalidField(user, "email");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "user name", " user", "user "})
    void rejectInvalidLogin(String login) {
        user.setLogin(login);

        assertInvalidField(user, "login");
    }

    @Test
    void acceptBirthdayToday() {
        user.setBirthday(LocalDate.now());

        assertTrue(validator.validate(user).isEmpty());
    }

    @Test
    void rejectBirthdayTomorrow() {
        user.setBirthday(LocalDate.now().plusDays(1));

        assertInvalidField(user, "birthday");
    }

    @Test
    void rejectNullBirthday() {
        user.setBirthday(null);

        assertInvalidField(user, "birthday");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void acceptBlankDisplayName(String name) {
        user.setName(name);

        assertTrue(validator.validate(user).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/films", "/users"})
    void rejectMissingRequestBody(String path) throws Exception {
        mockMvc.perform(post(path).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/films", "/users"})
    void rejectEmptyRequestObject(String path) throws Exception {
        mockMvc.perform(post(path)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    private <T> void assertInvalidField(T object, String field) {
        var violations = validator.validate(object);

        assertTrue(violations.stream().anyMatch(violation ->
                        violation.getPropertyPath().toString().equals(field)),
                () -> "Ожидалась ошибка поля " + field + ", получены нарушения: " + violations
        );
    }
}
