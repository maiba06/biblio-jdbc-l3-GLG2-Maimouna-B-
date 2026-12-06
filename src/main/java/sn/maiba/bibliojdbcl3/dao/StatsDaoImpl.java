package sn.maiba.bibliojdbcl3.dao;

import sn.maiba.bibliojdbcl3.DatabaseConnection;
import sn.maiba.bibliojdbcl3.model.Stat;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StatsDaoImpl implements StatsDao {

    @Override
    public List<Stat> topBorrowedBooks(int limit) throws SQLException {
        if (limit <= 0) {
            throw new IllegalArgumentException("La limite doit être positive.");
        }
        String sql = "SELECT b.title AS label, COUNT(l.id) AS total "
                + "FROM book b "
                + "JOIN loan l ON l.book_id = b.id "
                + "GROUP BY b.id, b.title "
                + "ORDER BY total DESC, b.title ASC "
                + "LIMIT ?";
        List<Stat> stats = new ArrayList<>();
        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    stats.add(new Stat(rs.getString("label"), rs.getLong("total")));
                }
            }
        }
        return stats;
    }

    @Override
    public List<Stat> loansByCategory() throws SQLException {
        String sql = "SELECT c.label AS label, COUNT(l.id) AS total "
                + "FROM category c "
                + "LEFT JOIN book b ON b.category_id = c.id "
                + "LEFT JOIN loan l ON l.book_id = b.id "
                + "GROUP BY c.id, c.label "
                + "ORDER BY total DESC, c.label ASC";
        List<Stat> stats = new ArrayList<>();
        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                stats.add(new Stat(rs.getString("label"), rs.getLong("total")));
            }
        }
        return stats;
    }

    @Override
    public List<Stat> topStudents(int limit) throws SQLException {
        if (limit <= 0) {
            throw new IllegalArgumentException("La limite doit être positive.");
        }
        String sql = "SELECT CONCAT(s.first_name, ' ', s.last_name) AS label, COUNT(l.id) AS total "
                + "FROM student s "
                + "JOIN loan l ON l.student_id = s.id "
                + "GROUP BY s.id, s.first_name, s.last_name "
                + "ORDER BY total DESC, s.last_name ASC, s.first_name ASC "
                + "LIMIT ?";
        List<Stat> stats = new ArrayList<>();
        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    stats.add(new Stat(rs.getString("label"), rs.getLong("total")));
                }
            }
        }
        return stats;
    }

    @Override
    public double occupancyRate() throws SQLException {
        String sql = "SELECT COALESCE(100.0 * SUM(total_copies - available_copies) / NULLIF(SUM(total_copies), 0), 0) AS rate "
                + "FROM book";
        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble("rate");
            }
        }
        return 0.0;
    }
}