package com.pawcare.dao;

import com.pawcare.Database;
import com.google.gson.*;
import java.sql.*;

public class PetDAO {
    private static final Gson GSON = new Gson();
    public JsonArray list(long userId) throws SQLException {
        JsonArray result = new JsonArray();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM pets WHERE user_id=? ORDER BY name")) {
            ps.setLong(1,userId);
            try (ResultSet rs=ps.executeQuery()) { while(rs.next()) result.add(row(rs)); }
        }
        return result;
    }
    public JsonObject get(long id) throws SQLException {
        try (Connection c=Database.getConnection();
             PreparedStatement ps=c.prepareStatement("SELECT * FROM pets WHERE id=?")) {
            ps.setLong(1,id);
            try(ResultSet rs=ps.executeQuery()) { return rs.next()?row(rs):null; }
        }
    }
    public JsonObject create(long userId, JsonObject json) throws SQLException {
        String sql="INSERT INTO pets(user_id,name,animal_type,breed,date_of_birth,gender,weight,adoption_date,photo_url,special_notes) VALUES(?,?,?,?,?,?,?,?,?,?)";
        try(Connection c=Database.getConnection(); PreparedStatement ps=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1,userId); ps.setString(2,required(json,"name")); ps.setString(3,required(json,"animal_type"));
            ps.setString(4,str(json,"breed")); date(ps,5,json,"date_of_birth"); ps.setString(6,str(json,"gender"));
            ps.setObject(7,decimal(json,"weight")); date(ps,8,json,"adoption_date"); ps.setString(9,str(json,"photo_url"));
            ps.setString(10,str(json,"special_notes")); ps.executeUpdate();
            try(ResultSet k=ps.getGeneratedKeys()) { if(k.next()) return get(k.getLong(1)); }
        }
        return null;
    }
    public JsonObject update(long id, JsonObject json) throws SQLException {
        String sql="UPDATE pets SET name=?,animal_type=?,breed=?,date_of_birth=?,gender=?,weight=?,adoption_date=?,photo_url=?,special_notes=? WHERE id=?";
        try(Connection c=Database.getConnection(); PreparedStatement ps=c.prepareStatement(sql)) {
            ps.setString(1,required(json,"name")); ps.setString(2,required(json,"animal_type")); ps.setString(3,str(json,"breed"));
            date(ps,4,json,"date_of_birth"); ps.setString(5,str(json,"gender")); ps.setObject(6,decimal(json,"weight"));
            date(ps,7,json,"adoption_date"); ps.setString(8,str(json,"photo_url")); ps.setString(9,str(json,"special_notes")); ps.setLong(10,id);
            ps.executeUpdate(); return get(id);
        }
    }
    public boolean delete(long id) throws SQLException {
        try(Connection c=Database.getConnection(); PreparedStatement ps=c.prepareStatement("DELETE FROM pets WHERE id=?")) {
            ps.setLong(1,id); return ps.executeUpdate()>0;
        }
    }
    private static JsonObject row(ResultSet rs) throws SQLException {
        JsonObject o=new JsonObject();
        for(String col:new String[]{"id","user_id","name","animal_type","breed","date_of_birth","gender","weight","adoption_date","photo_url","special_notes","created_at","updated_at"}) {
            Object v=rs.getObject(col); if(v!=null) o.addProperty(col,v.toString());
        }
        return o;
    }
    private static String str(JsonObject o,String k){ return o.has(k)&&!o.get(k).isJsonNull()?o.get(k).getAsString():null; }
    private static String required(JsonObject o,String k){ String v=str(o,k); if(v==null||v.isBlank()) throw new IllegalArgumentException(k+" is required"); return v; }
    private static Double decimal(JsonObject o,String k){ return o.has(k)&&!o.get(k).isJsonNull()?o.get(k).getAsDouble():null; }
    private static void date(PreparedStatement ps,int i,JsonObject o,String k) throws SQLException {
        String v=str(o,k); ps.setObject(i,v==null||v.isBlank()?null:Date.valueOf(v));
    }
}
