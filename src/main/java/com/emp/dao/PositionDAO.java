package com.emp.dao;

import com.emp.model.Position;
import com.emp.config.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PositionDAO {

    public List<Position> findAll() {
        String sql = "SELECT * FROM positions ORDER BY position_name";
        List<Position> positions = new ArrayList<>();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();

            while (rs.next()) {
                Position pos = new Position();
                pos.setId(rs.getInt("id"));
                pos.setPositionName(rs.getString("position_name"));
                pos.setDescription(rs.getString("description"));

                Timestamp createdAt = rs.getTimestamp("created_at");
                if (createdAt != null) {
                    pos.setCreatedAt(createdAt.toLocalDateTime());
                }

                positions.add(pos);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(conn, stmt, rs);
        }

        return positions;
    }

    public Position findById(int id) {
        String sql = "SELECT * FROM positions WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            rs = stmt.executeQuery();

            if (rs.next()) {
                Position pos = new Position();
                pos.setId(rs.getInt("id"));
                pos.setPositionName(rs.getString("position_name"));
                pos.setDescription(rs.getString("description"));

                Timestamp createdAt = rs.getTimestamp("created_at");
                if (createdAt != null) {
                    pos.setCreatedAt(createdAt.toLocalDateTime());
                }

                return pos;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(conn, stmt, rs);
        }

        return null;
    }

    public boolean save(Position position) {
        String sql = "INSERT INTO positions (position_name, description) VALUES (?, ?)";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, position.getPositionName());
            stmt.setString(2, position.getDescription());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, stmt, null);
        }
    }

    public boolean update(Position position) {
        String sql = "UPDATE positions SET position_name = ?, description = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, position.getPositionName());
            stmt.setString(2, position.getDescription());
            stmt.setInt(3, position.getId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, stmt, null);
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM positions WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, stmt, null);
        }
    }

    public boolean existsByName(String name) {
        String sql = "SELECT COUNT(*) FROM positions WHERE position_name = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, name);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(conn, stmt, rs);
        }

        return false;
    }

    public boolean existsByNameAndNotId(String name, int id) {
        String sql = "SELECT COUNT(*) FROM positions WHERE position_name = ? AND id != ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, name);
            stmt.setInt(2, id);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(conn, stmt, rs);
        }

        return false;
    }

    private void closeResources(Connection conn, PreparedStatement stmt, ResultSet rs) {
        if (rs != null) {
            try { rs.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
        if (stmt != null) {
            try { stmt.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
        DatabaseConnection.closeConnection(conn);
    }
}
