package hotel.app;

import java.io.IOException;

import hotel.interfaces.IBookingFileService;
import hotel.interfaces.IGuestFileService;
import hotel.interfaces.IHotelService;
import hotel.interfaces.IRoomFileService;
import hotel.interfaces.IRoomTypeFileService;

public class HotelDataSaver {
    private final IHotelService hotelService;
    private final IRoomTypeFileService roomTypeFileService;
    private final IRoomFileService roomFileService;
    private final IGuestFileService guestFileService;
    private final IBookingFileService bookingFileService;
    private final String roomTypesFile;
    private final String roomsFile;
    private final String guestsFile;
    private final String bookingsFile;

    public HotelDataSaver(
            IHotelService hotelService,
            IRoomTypeFileService roomTypeFileService,
            IRoomFileService roomFileService,
            IGuestFileService guestFileService,
            IBookingFileService bookingFileService,
            String roomTypesFile,
            String roomsFile,
            String guestsFile,
            String bookingsFile) {
        this.hotelService = hotelService;
        this.roomTypeFileService = roomTypeFileService;
        this.roomFileService = roomFileService;
        this.guestFileService = guestFileService;
        this.bookingFileService = bookingFileService;
        this.roomTypesFile = roomTypesFile;
        this.roomsFile = roomsFile;
        this.guestsFile = guestsFile;
        this.bookingsFile = bookingsFile;
    }

    public void saveAll() throws IOException {
        roomTypeFileService.saveRoomTypes(hotelService.getRoomTypes(), roomTypesFile);
        roomFileService.saveRooms(hotelService.getRooms(), roomsFile);
        guestFileService.saveGuests(hotelService.getGuests(), guestsFile);
        bookingFileService.saveBookings(hotelService.getBookings(), bookingsFile);
    }
}
