package ru.practicum.shareit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.exceptions.NotFoundException;
import ru.practicum.shareit.item.ItemRepository;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.request.ItemRequestRepository;
import ru.practicum.shareit.request.ItemRequestService;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.request.model.ItemRequest;
import ru.practicum.shareit.user.UserRepository;
import ru.practicum.shareit.user.model.User;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class ItemRequestServiceImplTest {

    @Autowired
    private ItemRequestService itemRequestService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ItemRequestRepository itemRequestRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Test
    public void createRequestSaveRequestAndReturnRequestDto() {
        User user = new User();
        user.setName("John Doe");
        user.setEmail("john@example.com");
        User savedUser = userRepository.save(user);

        ItemRequestDto requestDto = new ItemRequestDto();
        requestDto.setDescription("Need a drill");
        ItemRequestDto createdRequestDto = itemRequestService.createRequest(savedUser.getId(), requestDto);
        assertNotNull(createdRequestDto);
        assertNotNull(createdRequestDto.getId());
        assertEquals("Need a drill", createdRequestDto.getDescription());
        assertNotNull(createdRequestDto.getCreated());

        ItemRequest savedRequest = itemRequestRepository.findById(createdRequestDto.getId())
                .orElseThrow();
        assertEquals(requestDto.getDescription(), savedRequest.getDescription());
        assertNotNull(createdRequestDto.getItems());
        assertEquals(0, createdRequestDto.getItems().size());
        assertEquals(savedUser.getId(), savedRequest.getRequestor().getId());
    }

    @Test
    void getRequestById_ReturnsRequestDto() {
        User user = new User();
        user.setName("Jane Doe");
        user.setEmail("jane@example.com");
        User savedUser = userRepository.save(user);

        ItemRequestDto requestDto = new ItemRequestDto();
        requestDto.setDescription("Need a hammer");
        ItemRequestDto createdRequestDto = itemRequestService.createRequest(savedUser.getId(), requestDto);
        assertNotNull(createdRequestDto);

        ItemRequestDto retrievedRequestDto = itemRequestService.getRequestById(createdRequestDto.getId());
        assertNotNull(retrievedRequestDto);
        assertEquals(createdRequestDto.getId(), retrievedRequestDto.getId());
        assertEquals("Need a hammer", retrievedRequestDto.getDescription());
        assertNotNull(retrievedRequestDto.getCreated());
        assertNotNull(retrievedRequestDto.getItems());
        assertEquals(0, retrievedRequestDto.getItems().size());
    }

    @Test
    void getUserRequests_ReturnsOwnRequests() {
        User user = new User();
        user.setName("Alice");
        user.setEmail("alice@example.com");
        User savedUser = userRepository.save(user);

        ItemRequestDto requestDto1 = new ItemRequestDto();
        requestDto1.setDescription("Need a hammer");
        itemRequestService.createRequest(savedUser.getId(), requestDto1);

        ItemRequestDto requestDto2 = new ItemRequestDto();
        requestDto2.setDescription("Need a drill");
        itemRequestService.createRequest(savedUser.getId(), requestDto2);

        List<ItemRequestDto> requests = itemRequestService.getUserRequests(savedUser.getId());
        assertEquals(2, requests.size());

        List<String> descriptions = requests.stream()
                .map(ItemRequestDto::getDescription)
                .toList();

        assertTrue(descriptions.contains("Need a hammer"));
        assertTrue(descriptions.contains("Need a drill"));
    }

    @Test
    void getAllRequestsFromAllUsers() {
        User user1 = new User();
        user1.setName("Bob");
        user1.setEmail("bob@example.com");
        User savedUser1 = userRepository.save(user1);

        User user2 = new User();
        user2.setName("Charlie");
        user2.setEmail("charlie@example.com");
        User savedUser2 = userRepository.save(user2);

        ItemRequestDto requestDto1 = new ItemRequestDto();
        requestDto1.setDescription("Need a hammer");
        ItemRequestDto createdRequestDto1 = itemRequestService.createRequest(savedUser1.getId(), requestDto1);
        assertNotNull(createdRequestDto1);

        ItemRequestDto requestDto2 = new ItemRequestDto();
        requestDto2.setDescription("Need a drill");
        ItemRequestDto createdRequestDto2 = itemRequestService.createRequest(savedUser2.getId(), requestDto2);
        assertNotNull(createdRequestDto2);

        List<ItemRequestDto> requests =
                itemRequestService.getAllRequests(savedUser1.getId());

        assertEquals(1, requests.size());
        assertEquals("Need a drill", requests.get(0).getDescription());

        List<ItemRequestDto> requestsForUser2 =
                itemRequestService.getAllRequests(savedUser2.getId());

        assertEquals(1, requestsForUser2.size());
        assertEquals("Need a hammer", requestsForUser2.get(0).getDescription());
    }

    @Test
    void getUserRequests_ReturnsRequestsSortedByCreatedDateDesc() {
        User user = new User();
        user.setName("David");
        user.setEmail("david@example.com");
        User savedUser = userRepository.save(user);

        ItemRequest oldRequest = new ItemRequest();
        oldRequest.setDescription("Need a hammer");
        oldRequest.setRequestor(savedUser);
        oldRequest.setCreated(LocalDateTime.of(2026, 1, 10, 10, 0));

        ItemRequest newRequest = new ItemRequest();
        newRequest.setDescription("Need a drill");
        newRequest.setRequestor(savedUser);
        newRequest.setCreated(LocalDateTime.of(2026, 1, 15, 10, 0));

        itemRequestRepository.save(oldRequest);
        itemRequestRepository.save(newRequest);

        List<ItemRequestDto> requests =
                itemRequestService.getUserRequests(savedUser.getId());

        assertEquals(2, requests.size());
        assertEquals("Need a drill", requests.get(0).getDescription());
        assertEquals("Need a hammer", requests.get(1).getDescription());
    }

    @Test
    void createRequest_ThrowsNotFoundExceptionWhenUserDoesNotExist() {
        ItemRequestDto requestDto = new ItemRequestDto();
        requestDto.setDescription("Need a drill");

        assertThrows(NotFoundException.class,
                () -> itemRequestService.createRequest(Long.MAX_VALUE, requestDto));
    }

    @Test
    void getRequestById_ThrowsNotFoundExceptionWhenRequestDoesNotExist() {
        assertThrows(NotFoundException.class,
                () -> itemRequestService.getRequestById(Long.MAX_VALUE));
    }

    @Test
    void getRequestById_ReturnsItemsAddedToRequest() {
        User requestor = new User();
        requestor.setName("Alice");
        requestor.setEmail("alice@example.com");
        User savedRequestor = userRepository.save(requestor);

        User owner = new User();
        owner.setName("Bob");
        owner.setEmail("bob@example.com");
        User savedOwner = userRepository.save(owner);

        ItemRequestDto requestDto = new ItemRequestDto();
        requestDto.setDescription("Need a drill");

        ItemRequestDto createdRequest = itemRequestService.createRequest(
                savedRequestor.getId(), requestDto);

        Item item = new Item();
        item.setName("Professional drill");
        item.setDescription("Powerful drill");
        item.setAvailable(true);
        item.setOwner(savedOwner);

        ItemRequest itemRequest = itemRequestRepository.findById(createdRequest.getId())
                .orElseThrow();

        item.setRequest(itemRequest);
        Item savedItem = itemRepository.save(item);

        ItemRequestDto retrievedRequest =
                itemRequestService.getRequestById(createdRequest.getId());

        assertEquals(1, retrievedRequest.getItems().size());
        assertEquals(savedItem.getId(), retrievedRequest.getItems().get(0).getId());
        assertEquals("Professional drill", retrievedRequest.getItems().get(0).getName());
        assertEquals(savedOwner.getId(), retrievedRequest.getItems().get(0).getOwnerId());
    }
}