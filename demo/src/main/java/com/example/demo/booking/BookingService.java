package com.example.demo.booking;

import com.example.demo.student.Student;
import com.example.demo.student.StudentDirectory;
import com.example.demo.student.StudentNotFoundException;
import com.example.demo.student.StudentServiceUnavailableException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Барлық API нұсқалары үшін жалғыз бизнес-логика көзі.
 *
 * <p>Брондаулар жадында сақталады, сондықтан қосымша қайта қосылғанда деректер жоғалады.
 * Сыртқы жүйемен жұмыс {@link StudentDirectory} порты арқылы жүреді.
 */
@Service
public class BookingService {

    private final Map<Long, Booking> bookings = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(100);
    private final StudentDirectory studentDirectory;

    public BookingService(StudentDirectory studentDirectory) {
        this.studentDirectory = studentDirectory;
        bookings.put(1L, new Booking(1L, "Айгерім", "Сәрсен", "A-101",
                BookingStatus.CONFIRMED, LocalDate.of(2026, 9, 1)));
        bookings.put(2L, new Booking(2L, "Данияр", "Қасымов", "B-204",
                BookingStatus.PENDING, LocalDate.of(2026, 9, 5)));
    }

    /**
     * Брондауды идентификаторы бойынша қайтарады.
     *
     * @param id брондау идентификаторы
     * @return табылған брондау
     * @throws BookingNotFoundException егер осы идентификатормен брондау болмаса
     */
    public Booking getById(Long id) {
        Booking booking = bookings.get(id);
        if (booking == null) {
            throw new BookingNotFoundException(id);
        }
        return booking;
    }

    /**
     * Студентті сыртқы базадан тексергеннен кейін жаңа брондау жасайды.
     *
     * <p>Студенттің болмауы - қалыпты нәтиже (404), ал базаның қолжетімсіздігі -
     * инфрақұрылым қатесі (503), оны адаптер көтереді.
     *
     * @param studentId сыртқы базадағы студент идентификаторы
     * @param room бөлме нөмірі, бас әріпке келтіріледі
     * @param checkInDate кіру күні
     * @return жасалған брондау
     * @throws StudentNotFoundException студент сыртқы базада болмаса
     * @throws StudentServiceUnavailableException сыртқы база қолжетімсіз болса
     * @throws RoomAlreadyTakenException бөлме сол күнге бос болмаса
     */
    public Booking create(String studentId, String room, LocalDate checkInDate) {
        Student student = studentDirectory.findById(studentId)
                .orElseThrow(() -> new StudentNotFoundException(studentId));

        String normalizedRoom = room.trim().toUpperCase();
        boolean taken = bookings.values().stream()
                .anyMatch(b -> b.room().equalsIgnoreCase(normalizedRoom)
                        && b.checkInDate().equals(checkInDate)
                        && b.status() != BookingStatus.CANCELLED);
        if (taken) {
            throw new RoomAlreadyTakenException(normalizedRoom);
        }

        Booking booking = new Booking(sequence.incrementAndGet(), student.firstName(),
                student.lastName(), normalizedRoom, BookingStatus.CONFIRMED, checkInDate);
        bookings.put(booking.id(), booking);
        return booking;
    }

    /**
     * Брондауды табады, бірақ болмаған жағдайда қате лақтырмайды.
     *
     * @param id брондау идентификаторы
     * @return брондау, егер бар болса; әйтпесе бос {@link Optional}
     */
    public Optional<Booking> findById(Long id) {
        return Optional.ofNullable(bookings.get(id));
    }
}
