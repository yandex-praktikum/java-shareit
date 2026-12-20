package ru.practicum.shareit.request;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.exceptions.NotFoundException;
import ru.practicum.shareit.item.ItemRepository;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.request.mapper.ItemRequestMapper;
import ru.practicum.shareit.request.model.ItemRequest;
import ru.practicum.shareit.user.UserRepository;
import ru.practicum.shareit.user.model.User;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ItemRequestServiceImpl implements ItemRequestService {
    private final UserRepository userRepository;
    private final ItemRepository itemRepository;
    private final ItemRequestRepository itemRequestRepository;

    @Override
    @Transactional
    public ItemRequestDto createRequest(Long userId, ItemRequestDto itemRequestDto) {
        if (itemRequestDto == null) {
            throw new IllegalArgumentException("Введены некорректные данные");
        }

        User requestor = getUserOrThrow(userId);
        ItemRequest itemRequest = new ItemRequest();
        itemRequest.setDescription(itemRequestDto.getDescription());
        itemRequest.setRequestor(requestor);
        itemRequest.setCreated(LocalDateTime.now());
        ItemRequest savedRequest = itemRequestRepository.save(itemRequest);
        log.info("Создан новый запрос с id {} пользователем с id {}", savedRequest.getId(), userId);
        return ItemRequestMapper.toItemRequestDto(savedRequest, List.of());

    }

    @Override
    public List<ItemRequestDto> getUserRequests(Long userId) {
        User requestor = getUserOrThrow(userId);
        List<ItemRequest> userRequests = itemRequestRepository.findAllByRequestorIdOrderByCreatedDesc(requestor.getId());
        return userRequests.stream()
                .map(request -> ItemRequestMapper.toItemRequestDto(request, itemRepository.findByRequest_Id(request.getId())))
                .collect(Collectors.toList());
    }

    @Override
    public List<ItemRequestDto> getAllRequests(Long userId) {
        User requestor = getUserOrThrow(userId);
        List<ItemRequest> allRequests = itemRequestRepository.findAllByRequestorIdNotOrderByCreatedDesc(requestor.getId());
        return allRequests.stream()
                .map(request -> ItemRequestMapper.toItemRequestDto(request, itemRepository.findByRequest_Id(request.getId())))
                .collect(Collectors.toList());
    }

    @Override
    public ItemRequestDto getRequestById(Long requestId) {
        ItemRequest itemRequest = itemRequestRepository.findById(requestId)
                .orElseThrow(() -> new NotFoundException("Запрос с id " + requestId + " не найден"));
        List<Item> itemsForRequest = itemRepository.findByRequest_Id(itemRequest.getId());
        return ItemRequestMapper.toItemRequestDto(itemRequest, itemsForRequest);
    }

    private User getUserOrThrow(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь с id " + userId + " не найден"));
    }
}
