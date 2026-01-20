package dao;

import config.DBConn;
import model.ServiceCatalog;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceCatalogDAO {
    
    public List<ServiceCatalog> findAllActive() throws SQLException {
        List<ServiceCatalog> services = new ArrayList<>();
        String sql = "SELECT * FROM service_catalog WHERE is_active = TRUE ORDER BY service_type, service_name";
        
        try (Connection conn = DBConn.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                services.add(mapResultSetToServiceCatalog(rs));
            }
        }
        return services;
    }
    
    public List<ServiceCatalog> findByVehicleType(String vehicleType) throws SQLException {
        List<ServiceCatalog> services = new ArrayList<>();
        String sql = "SELECT * FROM service_catalog WHERE is_active = TRUE " +
                     "AND vehicle_type = ? ORDER BY service_type, service_name";
        
        try (Connection conn = DBConn.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, vehicleType);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                services.add(mapResultSetToServiceCatalog(rs));
            }
        }
        return services;
    }
    
    public ServiceCatalog findById(int catalogId) throws SQLException {
        String sql = "SELECT * FROM service_catalog WHERE catalog_id = ?";
        
        try (Connection conn = DBConn.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, catalogId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToServiceCatalog(rs);
            }
        }
        return null;
    }
    
    private ServiceCatalog mapResultSetToServiceCatalog(ResultSet rs) throws SQLException {
        ServiceCatalog service = new ServiceCatalog();
        service.setCatalogId(rs.getInt("catalog_id"));
        service.setServiceName(rs.getString("service_name"));
        service.setServiceType(rs.getString("service_type"));
        service.setDescription(rs.getString("description"));
        service.setBasePrice(rs.getBigDecimal("base_price"));
        service.setVehicleType(rs.getString("vehicle_type"));
        service.setDurationHours(rs.getDouble("duration_hours"));
        service.setActive(rs.getBoolean("is_active"));
        return service;
    }
}