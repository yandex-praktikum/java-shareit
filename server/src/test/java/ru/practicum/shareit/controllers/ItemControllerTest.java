package ru.practicum.shareit.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.item.ItemController;
import ru.practicum.shareit.item.ItemService;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.dto.ItemExtraInfoDto;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ItemController.class)
public class ItemControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ItemService itemService;

    @Test
    void addNewItem_CreatesItem() throws Exception {
        ItemDto request = new ItemDto(null, "Drill", "Power drill", true, null);
        ItemDto response = new ItemDto(1L, "Drill", "Power drill", true, null);

        when(itemService.addNewItem(eq(1L), any(ItemDto.class))).thenReturn(response);

        mockMvc.perform(post("/items")
                        .header("X-Sharer-User-Id", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Drill"))
                .andExpect(jsonPath("$.description").value("Power drill"))
                .andExpect(jsonPath("$.available").value(true));

        verify(itemService).addNewItem(eq(1L), any(ItemDto.class));
    }

    @Test
    void getAllItems_ReturnsItemList() throws Exception {
        ItemExtraInfoDto item = ItemExtraInfoDto.builder()
                .id(1L)
                .name("Drill")
                .description("Power drill")
                .available(true)
                .comments(List.of())
                .build();

        when(itemService.getAllItemsByUserId(1L)).thenReturn(List.of(item));

        mockMvc.perform(get("/items")
                        .header("X-Sharer-User-Id", 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Drill"));

        verify(itemService).getAllItemsByUserId(1L);
    }

    @Test
    void getItemById_ReturnsItemDetails() throws Exception {
        ItemExtraInfoDto item = ItemExtraInfoDto.builder()
                .id(1L)
                .name("Drill")
                .description("Power drill")
                .available(true)
                .comments(List.of())
                .build();

        when(itemService.getItemById(1L, 2L)).thenReturn(item);

        mockMvc.perform(get("/items/1")
                        .header("X-Sharer-User-Id", 2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Drill"))
                .andExpect(jsonPath("$.description").value("Power drill"));

        verify(itemService).getItemById(1L, 2L);
    }

    @Test
    void updateItem_UpdatesItem() throws Exception {
        ItemDto request = new ItemDto(null, "Updated drill", "Updated description", false, null);
        ItemDto response = new ItemDto(1L, "Updated drill", "Updated description", false, null);

        when(itemService.updateItem(eq(1L), eq(2L), any(ItemDto.class)))
                .thenReturn(response);

        mockMvc.perform(patch("/items/1")
                        .header("X-Sharer-User-Id", 2)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Updated drill"))
                .andExpect(jsonPath("$.description").value("Updated description"))
                .andExpect(jsonPath("$.available").value(false));

        verify(itemService).updateItem(eq(1L), eq(2L), any(ItemDto.class));
    }

    @Test
    void searchItem_ReturnsMatchingItems() throws Exception {
        ItemDto item = new ItemDto(1L, "Drill", "Power drill", true, null);

        when(itemService.searchForItems("drill")).thenReturn(List.of(item));

        mockMvc.perform(get("/items/search")
                        .param("text", "drill"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Drill"));

        verify(itemService).searchForItems("drill");
    }

    @Test
    void addComment_AddsCommentToItem() throws Exception {
        CommentDto request = new CommentDto(null, "Great drill", null, null);
        CommentDto response = new CommentDto(
                1L, "Great drill", "John", null);

        when(itemService.addComment(eq(1L), eq(2L), any(CommentDto.class)))
                .thenReturn(response);

        mockMvc.perform(post("/items/1/comment")
                        .header("X-Sharer-User-Id", 2)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.text").value("Great drill"))
                .andExpect(jsonPath("$.authorName").value("John"));

        verify(itemService).addComment(eq(1L), eq(2L), any(CommentDto.class));
    }

    @Test
    void addNewItem_WithBlankName_ReturnsBadRequest() throws Exception {
        String json = """
            {
                "name": "",
                "description": "Test description",
                "available": true
            }
            """;

        mockMvc.perform(post("/items")
                        .header("X-Sharer-User-Id", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void addNewItem_WithBlankDescription_ReturnsBadRequest() throws Exception {
        String json = """
            {
                "name": "Test item",
                "description": "",
                "available": true
            }
            """;

        mockMvc.perform(post("/items")
                        .header("X-Sharer-User-Id", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void addComment_WithBlankText_ReturnsBadRequest() throws Exception {
        String json = """
            {
                "text": ""
            }
            """;

        mockMvc.perform(post("/items/1/comment")
                        .header("X-Sharer-User-Id", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }
}
