package ru.practicum.shareit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.booking.BookingRepository;
import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.booking.model.BookingStatus;
import ru.practicum.shareit.item.CommentRepository;
import ru.practicum.shareit.item.ItemRepository;
import ru.practicum.shareit.item.ItemService;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.dto.ItemExtraInfoDto;
import ru.practicum.shareit.item.model.Comment;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.UserRepository;
import ru.practicum.shareit.user.model.User;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class ItemServiceImplTest {

    @Autowired
    private ItemService itemService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Test
    void addNewItem_SavesItemAndReturnsItemDto() {
        User user = new User();
        user.setName("John");
        user.setEmail("john@example.com");
        User savedUser = userRepository.save(user);

        ItemDto itemDto = new ItemDto();
        itemDto.setName("Drill");
        itemDto.setDescription("Professional drill");
        itemDto.setAvailable(true);

        ItemDto createdItem = itemService.addNewItem(savedUser.getId(), itemDto);

        assertNotNull(createdItem.getId());
        assertEquals("Drill", createdItem.getName());
        assertEquals("Professional drill", createdItem.getDescription());

        Item savedItem = itemRepository.findById(createdItem.getId()).orElseThrow();
        assertEquals(savedUser.getId(), savedItem.getOwner().getId());
        assertNull(savedItem.getRequest());
    }

    // 2. getAllItemsByUserId
    @Test
    void getAllItemsByUserId_ReturnsOnlyUserItems() {
        User user1 = new User();
        user1.setName("John");
        user1.setEmail("john@example.com");
        User savedUser1 = userRepository.save(user1);

        User user2 = new User();
        user2.setName("Jane");
        user2.setEmail("jane@example.com");
        User savedUser2 = userRepository.save(user2);

        ItemDto firstItem = new ItemDto();
        firstItem.setName("Drill");
        firstItem.setDescription("Professional drill");
        firstItem.setAvailable(true);
        itemService.addNewItem(savedUser1.getId(), firstItem);

        ItemDto secondItem = new ItemDto();
        secondItem.setName("Hammer");
        secondItem.setDescription("Heavy hammer");
        secondItem.setAvailable(true);
        itemService.addNewItem(savedUser2.getId(), secondItem);

        List<ItemExtraInfoDto> items =
                itemService.getAllItemsByUserId(savedUser1.getId());

        assertEquals(1, items.size());
        assertEquals("Drill", items.get(0).getName());
    }

    // 3. getItemById
    @Test
    void getItemById_ReturnsItemDetails() {
        User owner = new User();
        owner.setName("John");
        owner.setEmail("john@example.com");
        User savedOwner = userRepository.save(owner);

        ItemDto itemDto = new ItemDto();
        itemDto.setName("Drill");
        itemDto.setDescription("Professional drill");
        itemDto.setAvailable(true);

        ItemDto createdItem = itemService.addNewItem(savedOwner.getId(), itemDto);

        ItemExtraInfoDto result =
                itemService.getItemById(createdItem.getId(), savedOwner.getId());

        assertNotNull(result);
        assertEquals(createdItem.getId(), result.getId());
        assertEquals("Drill", result.getName());
        assertEquals("Professional drill", result.getDescription());
    }

    // 4. updateItem
    @Test
    void updateItem_UpdatesItemFields() {
        User owner = new User();
        owner.setName("John");
        owner.setEmail("john@example.com");
        User savedOwner = userRepository.save(owner);

        ItemDto itemDto = new ItemDto();
        itemDto.setName("Drill");
        itemDto.setDescription("Old description");
        itemDto.setAvailable(true);

        ItemDto createdItem = itemService.addNewItem(savedOwner.getId(), itemDto);

        ItemDto updateDto = new ItemDto();
        updateDto.setName("New drill");
        updateDto.setDescription("New description");
        updateDto.setAvailable(false);

        ItemDto updatedItem = itemService.updateItem(
                createdItem.getId(), savedOwner.getId(), updateDto);

        assertEquals("New drill", updatedItem.getName());
        assertEquals("New description", updatedItem.getDescription());
        assertFalse(updatedItem.getAvailable());
    }

    // 5. searchForItems
    @Test
    void searchForItems_ReturnsMatchingItems() {
        User owner = new User();
        owner.setName("John");
        owner.setEmail("john@example.com");
        User savedOwner = userRepository.save(owner);

        ItemDto itemDto = new ItemDto();
        itemDto.setName("Cordless drill");
        itemDto.setDescription("Professional equipment");
        itemDto.setAvailable(true);
        itemService.addNewItem(savedOwner.getId(), itemDto);

        List<ItemDto> results = itemService.searchForItems("drill");

        assertEquals(1, results.size());
        assertEquals("Cordless drill", results.get(0).getName());
    }

    // 6. addComment
    @Test
    void addComment_SavesCommentAfterCompletedBooking() {
        User owner = new User();
        owner.setName("John");
        owner.setEmail("john@example.com");
        User savedOwner = userRepository.save(owner);

        User booker = new User();
        booker.setName("Jane");
        booker.setEmail("jane@example.com");
        User savedBooker = userRepository.save(booker);

        ItemDto itemDto = new ItemDto();
        itemDto.setName("Drill");
        itemDto.setDescription("Professional drill");
        itemDto.setAvailable(true);
        ItemDto createdItem = itemService.addNewItem(savedOwner.getId(), itemDto);

        Item item = itemRepository.findById(createdItem.getId()).orElseThrow();

        Booking booking = new Booking();
        booking.setBooker(savedBooker);
        booking.setItem(item);
        booking.setStatus(BookingStatus.APPROVED);
        booking.setStart(LocalDateTime.now().minusDays(3));
        booking.setEnd(LocalDateTime.now().minusDays(1));
        bookingRepository.save(booking);

        CommentDto commentDto = new CommentDto();
        commentDto.setText("Good drill");

        CommentDto result = itemService.addComment(
                createdItem.getId(), savedBooker.getId(), commentDto);

        assertNotNull(result);
        assertNotNull(result.getId());

        List<Comment> comments = commentRepository.findByItemId(createdItem.getId());
        assertEquals(1, comments.size());
    }


}