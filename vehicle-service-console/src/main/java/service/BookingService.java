package service;

import dao.BookingDAO;
import dao.ServiceCatalogDAO;
import exception.BusinessException;
import model.ServiceAvailability;
import model.ServiceBooking;
import model.ServiceCatalog;
import util.ValidationUtil;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class BookingService {
    private BookingDAO bookingDAO;
    private ServiceCatalogDAO catalogDAO;
    
    public BookingService() {
        this.bookingDAO = new BookingDAO();
        this.catalogDAO = new ServiceCatalogDAO();
    }
    
    public List<ServiceCatalog> getAllServices() throws BusinessException {
        try {
            return catalogDAO.findAllActive();
        } catch (SQLException e) {
            throw new BusinessException("Error fetching services: " + e.getMessage());
        }
    }
    
    public List<ServiceCatalog> getServicesByVehicleType(String vehicleType) throws BusinessException {
        try {
            return catalogDAO.findByVehicleType(vehicleType);
        } catch (SQLException e) {
            throw new BusinessException("Error fetching services: " + e.getMessage());
        }
    }
    
    public List<ServiceAvailability> getAvailableSlots(LocalDate fromDate) throws BusinessException {
        try {
            if (!ValidationUtil.isFutureDate(fromDate) && !fromDate.equals(LocalDate.now())) {
                throw new BusinessException("Cannot book for past dates");
            }
            return bookingDAO.findAvailableSlots(fromDate);
        } catch (SQLException e) {
            throw new BusinessException("Error fetching available slots: " + e.getMessage());
        }
    }
    
    public ServiceBooking createBooking(int vehicleId, int catalogId, LocalDate serviceDate,
                                       String timeSlot, String notes) throws BusinessException {
        try {
            if (!ValidationUtil.isFutureDate(serviceDate) && !serviceDate.equals(LocalDate.now())) {
                throw new BusinessException("Cannot book for past dates");
            }
            
            ServiceCatalog service = catalogDAO.findById(catalogId);
            if (service == null || !service.isActive()) {
                throw new BusinessException("Service not available");
            }
            
            ServiceBooking booking = new ServiceBooking();
            booking.setVehicleId(vehicleId);
            booking.setCatalogId(catalogId);
            booking.setServiceDate(serviceDate);
            booking.setTimeSlot(timeSlot);
            booking.setBookingStatus("CONFIRMED");
            booking.setBookingNotes(notes);
            
            return bookingDAO.insert(booking);
            
        } catch (SQLException e) {
            throw new BusinessException("Booking failed: " + e.getMessage());
        }
    }
    
    public List<ServiceBooking> getBookingsByUser(int userId) throws BusinessException {
        try {
            return bookingDAO.findByUserId(userId);
        } catch (SQLException e) {
            throw new BusinessException("Error fetching bookings: " + e.getMessage());
        }
    }
}
