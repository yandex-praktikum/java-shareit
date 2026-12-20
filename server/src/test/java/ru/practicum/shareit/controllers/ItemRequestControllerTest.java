package ru.practicum.shareit.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.request.ItemRequestController;
import ru.practicum.shareit.request.ItemRequestService;
import ru.practicum.shareit.request.dto.ItemRequestDto;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ItemRequestController.class)
public class ItemRequestControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ItemRequestService itemRequestService;

    @Test
    void createRequest_CreatesRequest() throws Exception {
        ItemRequestDto request = new ItemRequestDto();
        request.setDescription("Need a drill");

        ItemRequestDto response = ItemRequestDto.builder()
                .id(1L)
                .description("Need a drill")
                .created(LocalDateTime.now())
                .items(List.of())
                .build();

        when(itemRequestService.createRequest(eq(1L), any(ItemRequestDto.class)))
                .thenReturn(response);

        mockMvc.perform(post("/requests")
                        .header("X-Sharer-User-Id", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.description").value("Need a drill"))
                .andExpect(jsonPath("$.items.length()").value(0));

        verify(itemRequestService).createRequest(eq(1L), any(ItemRequestDto.class));
    }

    @Test
    void getUserRequests_ReturnsUserRequests() throws Exception {
        ItemRequestDto request = ItemRequestDto.builder()
                .id(1L)
                .description("Need a hammer")
                .created(LocalDateTime.now())
                .items(List.of())
                .build();

        when(itemRequestService.getUserRequests(1L)).thenReturn(List.of(request));

        mockMvc.perform(get("/requests")
                        .header("X-Sharer-User-Id", 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].description").value("Need a hammer"));

        verify(itemRequestService).getUserRequests(1L);
    }

    @Test
    void getAllRequests_ReturnsRequestsFromOtherUsers() throws Exception {
        ItemRequestDto request = ItemRequestDto.builder()
                .id(2L)
                .description("Need a saw")
                .created(LocalDateTime.now())
                .items(List.of())
                .build();

        when(itemRequestService.getAllRequests(1L)).thenReturn(List.of(request));

        mockMvc.perform(get("/requests/all")
                        .header("X-Sharer-User-Id", 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(2))
                .andExpect(jsonPath("$[0].description").value("Need a saw"));

        verify(itemRequestService).getAllRequests(1L);
    }

    @Test
    void getRequestById_ReturnsRequest() throws Exception {
        ItemRequestDto request = ItemRequestDto.builder()
                .id(3L)
                .description("Need a screwdriver")
                .created(LocalDateTime.now())
                .items(List.of())
                .build();

        when(itemRequestService.getRequestById(3L)).thenReturn(request);

        mockMvc.perform(get("/requests/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.description").value("Need a screwdriver"))
                .andExpect(jsonPath("$.items.length()").value(0));

        verify(itemRequestService).getRequestById(3L);
    }

    @Test
    void createRequest_WithBlankDescription_ReturnsBadRequest() throws Exception {
        String json = """
            {
                "description": ""
            }
            """;

        mockMvc.perform(post("/requests")
                        .header("X-Sharer-User-Id", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }
}
