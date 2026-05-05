package hotel.protocol;

import java.io.Serializable;
import java.time.LocalDate;

import hotel.api.APIConstants;
import hotel.app.HotelDataSaver;
import hotel.interfaces.IHotelAnalyticsService;
import hotel.interfaces.IHotelService;
import hotel.models.Booking;
import hotel.models.Guest;
import hotel.models.Room;
import hotel.models.RoomType;
import net.protocol.ProtocolJava;
import net.protocol.RequestJava;
import net.protocol.ResponseJava;
import net.protocol.TCPResponseCode;

public class HotelTcpProtocol implements ProtocolJava, APIConstants {
    private final IHotelService hotelService;
    private final IHotelAnalyticsService analyticsService;
    private final HotelDataSaver dataSaver;

    public HotelTcpProtocol(
            IHotelService hotelService,
            IHotelAnalyticsService analyticsService,
            HotelDataSaver dataSaver) {
        this.hotelService = hotelService;
        this.analyticsService = analyticsService;
        this.dataSaver = dataSaver;
    }

    @Override
    public ResponseJava getResponse(RequestJava request) {
        try {
            Serializable data = request.requestData;
            return switch (request.requestType) {
                case ADD_ROOM_TYPE -> addRoomType(data);
                case ADD_ROOM -> addRoom(data);
                case ADD_GUEST -> addGuest(data);
                case ADD_BOOKING -> addBooking(data);
                case CREATE_BOOKING -> createBooking(data);
                case CANCEL_BOOKING -> ok(hotelService.cancelBooking((Integer) data));
                case REMOVE_ROOM -> ok(hotelService.removeRoom((Integer) data));
                case REMOVE_ROOM_TYPE -> ok(hotelService.removeRoomType((String) data));
                case REMOVE_GUEST -> ok(hotelService.removeGuest((Integer) data));
                case IS_ROOM_AVAILABLE -> isRoomAvailable(data);
                case GET_ROOM -> ok(hotelService.findRoomByNumber((Integer) data));
                case GET_ROOM_TYPE -> ok(hotelService.findRoomTypeByName((String) data));
                case GET_GUEST -> ok(hotelService.findGuestById((Integer) data));
                case GET_BOOKING -> ok(hotelService.findBookingById((Integer) data));
                case REBUILD_BOOKINGS_BY_CHECK_IN -> rebuildBookingsByCheckInDate();
                case GET_ROOM_TYPES -> ok((Serializable) hotelService.getRoomTypes());
                case GET_ROOMS -> ok((Serializable) hotelService.getRooms());
                case GET_GUESTS -> ok((Serializable) hotelService.getGuests());
                case GET_BOOKINGS -> ok((Serializable) hotelService.getBookings());
                case GET_BOOKINGS_CHECK_IN_INDEX -> ok((Serializable) hotelService.getBookingsCheckInDate());
                case GET_BOOKINGS_BY_CHECK_IN -> ok((Serializable) hotelService.getBookingsStartOn((LocalDate) data));
                case GET_GUEST_BOOKINGS -> ok((Serializable) hotelService.getBookingsByGuestsId((Integer) data));
                case GET_AVAILABLE_ROOMS -> getAvailableRooms(data);
                case GET_TOTAL_BOOKINGS -> ok(analyticsService.getTotalBookings(hotelService.getBookings()));
                case GET_AVERAGE_BOOKING_PRICE -> ok(analyticsService.getAverageBookingPrice(hotelService.getBookings()));
                case GET_MOST_POPULAR_ROOM_TYPES -> ok((Serializable) analyticsService.getMostPopularRoomTypes(hotelService.getBookings()));
                case GET_AVAILABLE_ROOMS_COUNT -> ok(analyticsService.getAvailableRoomsCount(
                        hotelService.getRooms(), hotelService.getBookings(), (LocalDate) data));
                case GET_OCCUPIED_ROOMS_COUNT -> ok(analyticsService.getOccupiedRoomsCount(
                        hotelService.getRooms(), hotelService.getBookings(), (LocalDate) data));
                case GET_MOST_POPULAR_ROOM_TYPES_FOR_AGE_RANGE -> getMostPopularRoomTypesForAgeRange(data);
                case SAVE_DATA -> saveData();
                default -> wrong("Unknown request type: " + request.requestType);
            };
        } catch (Exception e) {
            return wrong(e.getMessage());
        }
    }

    private ResponseJava addRoomType(Serializable data) {
        hotelService.addRoomType((RoomType) data);
        return ok(true);
    }

    private ResponseJava addRoom(Serializable data) {
        hotelService.addRoom((Room) data);
        return ok(true);
    }

    private ResponseJava addGuest(Serializable data) {
        hotelService.addGuest((Guest) data);
        return ok(true);
    }

    private ResponseJava addBooking(Serializable data) {
        hotelService.addBooking((Booking) data);
        return ok(true);
    }

    private ResponseJava createBooking(Serializable data) {
        Object[] params = (Object[]) data;
        Booking booking = hotelService.createBooking(
                (Guest) params[0],
                (Room) params[1],
                (LocalDate) params[2],
                (LocalDate) params[3]);
        return ok(booking);
    }

    private ResponseJava isRoomAvailable(Serializable data) {
        Object[] params = (Object[]) data;
        return ok(hotelService.isRoomAvailable(
                (Room) params[0],
                (LocalDate) params[1],
                (LocalDate) params[2]));
    }

    private ResponseJava rebuildBookingsByCheckInDate() {
        hotelService.rebuildBookingsByCheckInDate();
        return ok(true);
    }

    private ResponseJava getAvailableRooms(Serializable data) {
        LocalDate[] dates = (LocalDate[]) data;
        return ok((Serializable) hotelService.getAvailableRooms(dates[0], dates[1]));
    }

    private ResponseJava getMostPopularRoomTypesForAgeRange(Serializable data) {
        Integer[] ages = (Integer[]) data;
        return ok((Serializable) analyticsService.getMostPopularRoomTypesForAgeRange(
                hotelService.getBookings(), ages[0], ages[1]));
    }

    private ResponseJava saveData() {
        try {
            dataSaver.saveAll();
            return ok(true);
        } catch (Exception e) {
            return wrong(e.getMessage());
        }
    }

    private ResponseJava ok(Serializable data) {
        return new ResponseJava(TCPResponseCode.OK, data);
    }

    private ResponseJava wrong(String message) {
        return new ResponseJava(TCPResponseCode.WRONG_REQUEST, message);
    }
}
