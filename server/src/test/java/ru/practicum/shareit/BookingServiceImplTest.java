package ru.practicum.shareit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.booking.BookingRepository;
import ru.practicum.shareit.booking.BookingService;
import ru.practicum.shareit.booking.dto.BookingCreateDto;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.booking.model.BookingStatus;
import ru.practicum.shareit.item.ItemRepository;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.UserRepository;
import ru.practicum.shareit.user.model.User;

import java.time.LocalDateTime;
import java.util.List;

import static org.hibernate.validator.internal.util.Contracts.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Transactional
public class BookingServiceImplTest {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Test
    void create_SavesBookingAndReturnsBookingDto() {
        User owner = createUser("Owner", "owner@example.com");
        User booker = createUser("Booker", "booker@example.com");
        Item item = createItem(owner, "Drill");

        LocalDateTime start = LocalDateTime.now().plusDays(2);
        LocalDateTime end = LocalDateTime.now().plusDays(3);

        BookingCreateDto dto = new BookingCreateDto();
        dto.setItemId(item.getId());
        dto.setStart(start);
        dto.setEnd(end);

        BookingDto created = bookingService.create(dto, booker.getId());

        assertNotNull(created);
        assertNotNull(created.getId());
        assertEquals(item.getId(), created.getItem().getId());
        assertEquals(booker.getId(), created.getBooker().getId());
        assertEquals(start, created.getStart());
        assertEquals(end, created.getEnd());

        Booking saved = bookingRepository.findById(created.getId()).orElseThrow();
        assertEquals(item.getId(), saved.getItem().getId());
        assertEquals(booker.getId(), saved.getBooker().getId());
    }

    @Test
    void approveBooking_ChangesBookingStatus() {
        User owner = createUser("Owner", "owner2@example.com");
        User booker = createUser("Booker", "booker2@example.com");
        Item item = createItem(owner, "Hammer");
        Booking booking = createBooking(item, booker);

        BookingDto approved = bookingService.approveBooking(
                booking.getId(), owner.getId(), true);

        assertNotNull(approved);
        assertEquals(BookingStatus.APPROVED, approved.getStatus());

        Booking saved = bookingRepository.findById(booking.getId()).orElseThrow();
        assertEquals(BookingStatus.APPROVED, saved.getStatus());
    }

    @Test
    void getBookingById_ReturnsBookingDto() {
        User owner = createUser("Owner", "owner3@example.com");
        User booker = createUser("Booker", "booker3@example.com");
        Item item = createItem(owner, "Saw");
        Booking booking = createBooking(item, booker);

        BookingDto result = bookingService.getBookingById(
                booking.getId(), booker.getId());

        assertNotNull(result);
        assertEquals(booking.getId(), result.getId());
        assertEquals(item.getId(), result.getItem().getId());
        assertEquals(booker.getId(), result.getBooker().getId());
        assertEquals(BookingStatus.WAITING, result.getStatus());
    }

    @Test
    void getAllBookingsByUserId_ReturnsBookerBookings() {
        User owner = createUser("Owner", "owner4@example.com");
        User booker = createUser("Booker", "booker4@example.com");
        User anotherBooker = createUser("Another", "another4@example.com");

        Item item = createItem(owner, "Drill");
        Item anotherItem = createItem(owner, "Saw");

        createBooking(item, booker);
        createBooking(anotherItem, anotherBooker);

        List<BookingDto> bookings =
                bookingService.getAllBookingsByUserId(booker.getId(), "ALL");

        assertEquals(1, bookings.size());
        assertEquals(booker.getId(), bookings.get(0).getBooker().getId());
        assertEquals(item.getId(), bookings.get(0).getItem().getId());
    }

    @Test
    void getAllBookingsByOwnerId_ReturnsBookingsForOwnedItems() {
        User owner = createUser("Owner", "owner5@example.com");
        User anotherOwner = createUser("Another", "another5@example.com");
        User booker = createUser("Booker", "booker5@example.com");

        Item item = createItem(owner, "Drill");
        Item anotherItem = createItem(anotherOwner, "Saw");

        createBooking(item, booker);
        createBooking(anotherItem, booker);

        List<BookingDto> bookings =
                bookingService.getAllBookingsByOwnerId(owner.getId(), "ALL");

        assertEquals(1, bookings.size());
        assertEquals(item.getId(), bookings.get(0).getItem().getId());
        assertEquals(booker.getId(), bookings.get(0).getBooker().getId());
    }

    private User createUser(String name, String email) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        return userRepository.save(user);
    }

    private Item createItem(User owner, String name) {
        Item item = new Item();
        item.setName(name);
        item.setDescription("Test description");
        item.setAvailable(true);
        item.setOwner(owner);
        return itemRepository.save(item);
    }

    private Booking createBooking(Item item, User booker) {
        Booking booking = new Booking();
        booking.setItem(item);
        booking.setBooker(booker);
        booking.setStart(LocalDateTime.now().plusDays(2));
        booking.setEnd(LocalDateTime.now().plusDays(3));
        booking.setStatus(BookingStatus.WAITING);
        return bookingRepository.save(booking);
    }
}
