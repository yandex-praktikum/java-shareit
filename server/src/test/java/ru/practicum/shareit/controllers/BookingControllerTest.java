package ru.practicum.shareit.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.booking.BookingController;
import ru.practicum.shareit.booking.BookingService;
import ru.practicum.shareit.booking.dto.BookingCreateDto;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.model.BookingStatus;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.user.dto.UserDto;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookingController.class)
public class BookingControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BookingService bookingService;

    @Test
    void create_CreatesBooking() throws Exception {
        LocalDateTime start = LocalDateTime.now().plusDays(2);
        LocalDateTime end = LocalDateTime.now().plusDays(3);

        BookingCreateDto request = new BookingCreateDto(null, start, end);
        request.setItemId(1L);

        BookingDto response = createBookingDto(1L, start, end);

        when(bookingService.create(any(BookingCreateDto.class), eq(2L)))
                .thenReturn(response);

        mockMvc.perform(post("/bookings")
                        .header("X-Sharer-User-Id", 2)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.item.id").value(1))
                .andExpect(jsonPath("$.booker.id").value(2))
                .andExpect(jsonPath("$.status").value("WAITING"));

        verify(bookingService).create(any(BookingCreateDto.class), eq(2L));
    }

    @Test
    void approveBooking_ApprovesBooking() throws Exception {
        LocalDateTime start = LocalDateTime.now().plusDays(2);
        LocalDateTime end = LocalDateTime.now().plusDays(3);

        BookingDto response = createBookingDto(1L, start, end);
        response.setStatus(BookingStatus.APPROVED);

        when(bookingService.approveBooking(1L, 3L, true)).thenReturn(response);

        mockMvc.perform(patch("/bookings/1")
                        .header("X-Sharer-User-Id", 3)
                        .param("approved", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("APPROVED"));

        verify(bookingService).approveBooking(1L, 3L, true);
    }

    @Test
    void getBookingById_ReturnsBooking() throws Exception {
        LocalDateTime start = LocalDateTime.now().plusDays(2);
        LocalDateTime end = LocalDateTime.now().plusDays(3);

        BookingDto response = createBookingDto(1L, start, end);

        when(bookingService.getBookingById(1L, 2L)).thenReturn(response);

        mockMvc.perform(get("/bookings/1")
                        .header("X-Sharer-User-Id", 2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.item.name").value("Drill"))
                .andExpect(jsonPath("$.booker.name").value("John"));

        verify(bookingService).getBookingById(1L, 2L);
    }

    @Test
    void getAllBookingsByUserId_ReturnsUserBookings() throws Exception {
        LocalDateTime start = LocalDateTime.now().plusDays(2);
        LocalDateTime end = LocalDateTime.now().plusDays(3);

        BookingDto booking = createBookingDto(1L, start, end);

        when(bookingService.getAllBookingsByUserId(2L, "ALL"))
                .thenReturn(List.of(booking));

        mockMvc.perform(get("/bookings")
                        .header("X-Sharer-User-Id", 2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1));

        verify(bookingService).getAllBookingsByUserId(2L, "ALL");
    }

    @Test
    void getAllBookingsByOwnerId_ReturnsOwnerBookings() throws Exception {
        LocalDateTime start = LocalDateTime.now().plusDays(2);
        LocalDateTime end = LocalDateTime.now().plusDays(3);

        BookingDto booking = createBookingDto(1L, start, end);

        when(bookingService.getAllBookingsByOwnerId(3L, "ALL"))
                .thenReturn(List.of(booking));

        mockMvc.perform(get("/bookings/owner")
                        .header("X-Sharer-User-Id", 3))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1));

        verify(bookingService).getAllBookingsByOwnerId(3L, "ALL");
    }

    private BookingDto createBookingDto(Long id, LocalDateTime start, LocalDateTime end) {
        ItemDto item = new ItemDto(1L, "Drill", "Power drill", true, null);
        UserDto booker = new UserDto(2L, "John", "john@example.com");

        return BookingDto.builder()
                .id(id)
                .item(item)
                .booker(booker)
                .start(start)
                .end(end)
                .status(BookingStatus.WAITING)
                .build();
    }

    @Test
    void create_WithNullItemId_ReturnsBadRequest() throws Exception {
        String json = """
            {
                "start": "2027-01-10T10:00:00",
                "end": "2027-01-11T10:00:00"
            }
            """;

        mockMvc.perform(post("/bookings")
                        .header("X-Sharer-User-Id", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void create_WithNullStartDate_ReturnsBadRequest() throws Exception {
        String json = """
            {
                "itemId": 1,
                "end": "2027-01-11T10:00:00"
            }
            """;

        mockMvc.perform(post("/bookings")
                        .header("X-Sharer-User-Id", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void create_WithPastEndDate_ReturnsBadRequest() throws Exception {
        String json = """
            {
                "itemId": 1,
                "start": "2020-01-10T10:00:00",
                "end": "2020-01-11T10:00:00"
            }
            """;

        mockMvc.perform(post("/bookings")
                        .header("X-Sharer-User-Id", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }
}
