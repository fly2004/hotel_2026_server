package hotel.app;

import java.io.File;
import java.time.LocalDate;
import java.util.Map;

import hotel.generator.RandomHotelDataGenerator;
import hotel.interfaces.IBookingFileService;
import hotel.interfaces.IGuestFileService;
import hotel.interfaces.IHotelAnalyticsService;
import hotel.interfaces.IHotelService;
import hotel.interfaces.IRandomHotelDataGenerator;
import hotel.interfaces.IRoomFileService;
import hotel.interfaces.IRoomTypeFileService;
import hotel.models.Booking;
import hotel.models.Guest;
import hotel.models.Room;
import hotel.models.RoomType;
import hotel.protocol.HotelTcpProtocol;
import hotel.services.BookingFileService;
import hotel.services.DataStreamService;
import hotel.services.GuestFileService;
import hotel.services.HotelAnalyticsService;
import hotel.services.HotelService;
import hotel.services.RoomFileService;
import net.server.ServerJava;

public class HotelTcpServerAppl {
    private static final int PORT = 2000;
    private static final String ROOM_TYPES_FILE = "roomtypes.data";
    private static final String ROOMS_FILE = "rooms.data";
    private static final String BOOKINGS_FILE = "bookings.data";
    private static final String GUESTS_FILE = "guests.data";

    public static void main(String[] args) throws Exception {
        IRandomHotelDataGenerator generator = new RandomHotelDataGenerator();
        IRoomTypeFileService roomTypeFileService = new DataStreamService();
        IRoomFileService roomFileService = new RoomFileService();
        IBookingFileService bookingFileService = new BookingFileService();
        IGuestFileService guestFileService = new GuestFileService();

        IHotelService hotelService = new HotelService();
        IHotelAnalyticsService analyticsService = new HotelAnalyticsService();

        String roomTypesPath = new File(ROOM_TYPES_FILE).getAbsolutePath();
        String roomsPath = new File(ROOMS_FILE).getAbsolutePath();
        String bookingsPath = new File(BOOKINGS_FILE).getAbsolutePath();
        String guestsPath = new File(GUESTS_FILE).getAbsolutePath();

        Map<String, RoomType> roomTypes = loadOrGenerateRoomTypes(generator, roomTypeFileService, roomTypesPath);
        Map<Integer, Room> rooms = loadOrGenerateRooms(generator, roomFileService, roomsPath, roomTypes);
        Map<Integer, Guest> guests = loadOrGenerateGuests(generator, guestFileService, guestsPath);
        Map<Integer, Booking> bookings = loadOrGenerateBookings(generator, bookingFileService, bookingsPath, guests, rooms);

        roomTypes.values().forEach(hotelService::addRoomType);
        rooms.values().forEach(hotelService::addRoom);
        guests.values().forEach(hotelService::addGuest);
        bookings.values().forEach(hotelService::addBooking);
        hotelService.rebuildBookingsByCheckInDate();

        HotelDataSaver dataSaver = new HotelDataSaver(
                hotelService,
                roomTypeFileService,
                roomFileService,
                guestFileService,
                bookingFileService,
                roomTypesPath,
                roomsPath,
                guestsPath,
                bookingsPath);

        HotelTcpProtocol protocol = new HotelTcpProtocol(hotelService, analyticsService, dataSaver);
        ServerJava server = new ServerJava(protocol, PORT);
        server.run();
    }

    private static boolean fileExistsAndNotEmpty(String fileName) {
        File file = new File(fileName);
        return file.exists() && file.length() > 0;
    }

    private static Map<String, RoomType> loadOrGenerateRoomTypes(
            IRandomHotelDataGenerator generator,
            IRoomTypeFileService roomTypeFileService,
            String fileName) throws Exception {
        if (fileExistsAndNotEmpty(fileName)) {
            return roomTypeFileService.loadRoomTypes(fileName);
        }
        Map<String, RoomType> roomTypes = generator.getRoomTypes();
        roomTypeFileService.saveRoomTypes(roomTypes, fileName);
        return roomTypes;
    }

    private static Map<Integer, Room> loadOrGenerateRooms(
            IRandomHotelDataGenerator generator,
            IRoomFileService roomFileService,
            String fileName,
            Map<String, RoomType> roomTypes) throws Exception {
        if (fileExistsAndNotEmpty(fileName)) {
            return roomFileService.loadRooms(fileName);
        }
        Map<Integer, Room> rooms = generator.getRooms(roomTypes);
        roomFileService.saveRooms(rooms, fileName);
        return rooms;
    }

    private static Map<Integer, Guest> loadOrGenerateGuests(
            IRandomHotelDataGenerator generator,
            IGuestFileService guestFileService,
            String fileName) throws Exception {
        if (fileExistsAndNotEmpty(fileName)) {
            return guestFileService.loadGuests(fileName);
        }
        Map<Integer, Guest> guests = generator.getGuests();
        guestFileService.saveGuests(guests, fileName);
        return guests;
    }

    private static Map<Integer, Booking> loadOrGenerateBookings(
            IRandomHotelDataGenerator generator,
            IBookingFileService bookingFileService,
            String fileName,
            Map<Integer, Guest> guests,
            Map<Integer, Room> rooms) throws Exception {
        if (fileExistsAndNotEmpty(fileName)) {
            return bookingFileService.loadBookings(fileName);
        }
        Map<Integer, Booking> bookings = generator.getBookings(guests, rooms);
        bookingFileService.saveBookings(bookings, fileName);
        return bookings;
    }
}
