package dao;

import config.DBConn;
import model.ServiceAvailability;
import model.ServiceBooking;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO {
    
    public List<ServiceAvailability> findAvailableSlots(LocalDate fromDate) throws SQLException {
        List<ServiceAvailability> slots = new ArrayList<>();
        String sql = "SELECT * FROM service_availability " +
                     "WHERE service_date >= ? AND is_available = TRUE " +
                     "AND current_bookings < max_bookings " +
                     "ORDER BY service_date, time_slot";
        
        try (Connection conn = DBConn.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDate(1, Date.valueOf(fromDate));
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                slots.add(mapResultSetToAvailability(rs));
            }
        }
        return slots;
    }
    
    public ServiceBooking insert(ServiceBooking booking) throws SQLException {
        Connection conn = null;
        try {
            conn = DBConn.getConnection();
            conn.setAutoCommit(false);
            
            // Insert booking
            String sql = "INSERT INTO service_booking (vehicle_id, catalog_id, service_date, " +
                         "time_slot, booking_status, booking_notes) VALUES (?, ?, ?, ?, ?, ?)";
            
            PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setInt(1, booking.getVehicleId());
            stmt.setInt(2, booking.getCatalogId());
            stmt.setDate(3, Date.valueOf(booking.getServiceDate()));
            stmt.setString(4, booking.getTimeSlot());
            stmt.setString(5, booking.getBookingStatus());
            stmt.setString(6, booking.getBookingNotes());
            
            stmt.executeUpdate();
            
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                booking.setBookingId(rs.getInt(1));
            }
            
            // Update availability
            String updateSql = "UPDATE service_availability SET current_bookings = current_bookings + 1 " +
                               "WHERE service_date = ? AND time_slot = ?";
            PreparedStatement updateStmt = conn.prepareStatement(updateSql);
            updateStmt.setDate(1, Date.valueOf(booking.getServiceDate()));
            updateStmt.setString(2, booking.getTimeSlot());
            updateStmt.executeUpdate();
            
            conn.commit();
            return booking;
            
        } 
        catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } 
        finally {
            if (conn != null) conn.setAutoCommit(true);
        }
    }
    
    
    public List<ServiceBooking> findByUserId(int userId) throws SQLException {
        List<ServiceBooking> bookings = new ArrayList<>();
        String sql = "SELECT sb.*, v.brand, v.model, v.registration_number, sc.service_name " +
                     "FROM service_booking sb " +
                     "JOIN vehicle v ON sb.vehicle_id = v.vehicle_id " +
                     "JOIN service_catalog sc ON sb.catalog_id = sc.catalog_id " +
                     "WHERE v.user_id = ? ORDER BY sb.service_date DESC, sb.booking_id DESC";
        
        try (Connection conn = DBConn.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                ServiceBooking booking = new ServiceBooking();
                booking.setBookingId(rs.getInt("booking_id"));
                booking.setVehicleId(rs.getInt("vehicle_id"));
                booking.setCatalogId(rs.getInt("catalog_id"));
                booking.setServiceDate(rs.getDate("service_date").toLocalDate());
                booking.setTimeSlot(rs.getString("time_slot"));
                booking.setBookingStatus(rs.getString("booking_status"));
                booking.setBookingNotes(rs.getString("booking_notes"));
                
                String vehicleInfo = String.format("%s %s (%s)", 
                    rs.getString("brand"), rs.getString("model"), rs.getString("registration_number"));
                booking.setVehicleInfo(vehicleInfo);
                booking.setServiceName(rs.getString("service_name"));
                
                bookings.add(booking);
            }
        }
        return bookings;
    }
    
    public ServiceBooking findById(int bookingId) throws SQLException {
    	String sql = "SELECT sb.*, v.brand, v.model, v.registration_number, sc.service_name"
    			+ "FROM service_booking sb"
    			+ "JOIN vehicle v ON sb.vehicle_id = v.vehicle_id"
    			+ "JOIN service_catalog sc ON sb.catalog_id = sc.catalog_id"
    			+ "WHERE sb.booking_id = ?";
    	
    	try(Connection conn = DBConn.getConnection();
    		PreparedStatement stmt = conn.prepareStatement(sql)) {
    		
    		stmt.setInt(1, bookingId);
    		
    		ResultSet rs = stmt.executeQuery();
    		
    		if(rs.next()) {
    			ServiceBooking booking = new ServiceBooking();
    			booking.setBookingId(rs.getInt("bookingId"));
    			booking.setVehicleId(rs.getInt("vehicle_id"));
    			booking.setCatalogId(rs.getInt("catalog_id"));
    			booking.setServiceDate(rs.getDate("service_date").toLocalDate());
    			booking.setTimeSlot(rs.getString("time_slot"));
    			booking.setBookingStatus(rs.getString("booking_status"));
    			booking.setBookingNotes(rs.getString("booking_notes"));
    			
    			String vehicleInfo = String.format("%s %s (%s)",
    					rs.getString("brand"),
    					rs.getString("model"),
    					rs.getString("registration_number"));
    			
    			booking.setVehicleInfo(vehicleInfo);
    			booking.setServiceName(rs.getString("service_name"));
    			
    			return booking;
    		}
    	}
    	return null;
    			
    }
    
    public void reschedule(int bookingId, LocalDate newServiceDate, String newTimeSlot, 
    		LocalDate oldServiceDate, String oldTimeSlot) throws SQLException{
    	Connection conn = null;
    	
    	try {
    		conn = DBConn.getConnection();
    		conn.setAutoCommit(false);
    		
    		String updateBookingSql = "UPDATE service_booking SET service_date = ?, "
    				+ "time_slot = ?, booking_status = 'RESCHEDULED' WHERE booking_id = ?";
    		PreparedStatement stmt1 = conn.prepareStatement(updateBookingSql);
    		
    		stmt1.setDate(1, Date.valueOf(newServiceDate));
    		stmt1.setString(2, newTimeSlot);
    		stmt1.setInt(3, bookingId);
    		stmt1.executeUpdate();
    		
    		//Old slot
    		String oldSlotSql = "UPDATE service_availability SET current_bookings = current_bookings - 1 "
    				+ "WHERE service_date = ? AND time_slot = ?";
    		PreparedStatement stmt2 = conn.prepareStatement(oldSlotSql);
    		
    		stmt2.setDate(1, Date.valueOf(oldServiceDate));
    		stmt2.setString(2, oldTimeSlot);
    		stmt2.executeUpdate();
    		
    		//New slot
    		String newSlotSql = "UPDATE service_availability SET current_bookings = current_bookings + 1 "
    				+ "WHERE service_date = ? AND time_slot = ?";
    		PreparedStatement stmt3 = conn.prepareStatement(newSlotSql);
    		
    		stmt3.setDate(1, Date.valueOf(newServiceDate));
    		stmt3.setString(2, newTimeSlot);
    		stmt3.executeUpdate();
    		
    		conn.commit();
    	}
    	catch(SQLException e) {
    		if(conn != null)
    			conn.rollback();
    		throw e;
    	}
    	finally {
    		if(conn != null)
    			conn.setAutoCommit(true);
    	}
    }
    

    public void cancel(int bookingId, LocalDate serviceDate, String timeSlot) throws SQLException {
    	Connection conn = null;
    	
    	try {
    		conn = DBConn.getConnection();
    		conn.setAutoCommit(false);
    		
    		//Update booking status
    		String cancSql = "UPDATE service_booking SET booking_status = 'CANCELLED' WHERE booking_id = ?";
    		PreparedStatement stmt1 = conn.prepareStatement(cancSql);
    		
    		stmt1.setInt(1, bookingId);
    		stmt1.executeUpdate();
    		
    		//Update availability
    		String updateSql = "UPDATE service_availability SET current_bookings = current_bookings + 1"
    				+ "WHERE service_date = ? AND time_slot = ?";
    		PreparedStatement stmt2 = conn.prepareStatement(updateSql);
    		
    		stmt2.setDate(1, Date.valueOf(serviceDate));
    		stmt2.setString(2, timeSlot);
    		stmt2.executeUpdate();
    		
    		conn.commit();
    	}
    	catch(SQLException e) {
    		if(conn != null)
    			conn.rollback();
    		throw e;
    	}
    	finally {
    		if(conn != null)
    			conn.setAutoCommit(true);
    	}
    }
    
    private ServiceAvailability mapResultSetToAvailability(ResultSet rs) throws SQLException {
        ServiceAvailability slot = new ServiceAvailability();
        slot.setAvailabilityId(rs.getInt("availability_id"));
        slot.setServiceDate(rs.getDate("service_date").toLocalDate());
        slot.setTimeSlot(rs.getString("time_slot"));
        slot.setMaxBookings(rs.getInt("max_bookings"));
        slot.setCurrentBookings(rs.getInt("current_bookings"));
        slot.setAvailable(rs.getBoolean("is_available"));
        return slot;
    }
}