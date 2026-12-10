package com.pawcare.dao;

import com.pawcare.Database;
import com.pawcare.model.User;
import java.sql.*;
import java.util.Optional;

public class UserDAO {
    public Optional<User> findByEmail(String email) throws SQLException {
        try(Connection c=Database.getConnection();
            PreparedStatement ps=c.prepareStatement("SELECT id,name,email,password_hash FROM users WHERE email=?")) {
            ps.setString(1,email);
            try(ResultSet rs=ps.executeQuery()) {
                if(rs.next()) return Optional.of(new User(rs.getLong("id"),rs.getString("name"),rs.getString("email")));
            }
        }
        return Optional.empty();
    }
    public String passwordHash(String email) throws SQLException {
        try(Connection c=Database.getConnection();
            PreparedStatement ps=c.prepareStatement("SELECT password_hash FROM users WHERE email=?")) {
            ps.setString(1,email);
            try(ResultSet rs=ps.executeQuery()) { return rs.next()?rs.getString(1):null; }
        }
    }
    public User create(String name,String email,String passwordHash) throws SQLException {
        try(Connection c=Database.getConnection();
            PreparedStatement ps=c.prepareStatement("INSERT INTO users(name,email,password_hash) VALUES(?,?,?)",Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1,name); ps.setString(2,email); ps.setString(3,passwordHash); ps.executeUpdate();
            try(ResultSet rs=ps.getGeneratedKeys()) {
                if(rs.next()) return new User(rs.getLong(1),name,email);
            }
        }
        throw new SQLException("Could not create user");
    }
}
