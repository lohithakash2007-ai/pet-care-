package com.pawcare.dao;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.pawcare.Database;
import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class GenericDAO {
    private final String table;
    private final String[] columns;
    private final String whereClause;

    public GenericDAO(String table, String[] columns) {
        this(table, columns, null);
    }
    public GenericDAO(String table, String[] columns, String whereClause) {
        this.table=table; this.columns=columns; this.whereClause=whereClause;
    }

    public JsonArray list(String whereColumn, long whereValue) throws SQLException {
        JsonArray out=new JsonArray();
        String sql="SELECT * FROM "+table+(whereColumn==null?"":" WHERE "+whereColumn+"=?")+" ORDER BY id DESC";
        try(Connection c=Database.getConnection(); PreparedStatement ps=c.prepareStatement(sql)) {
            if(whereColumn!=null) ps.setLong(1,whereValue);
            try(ResultSet rs=ps.executeQuery()){ while(rs.next()) out.add(resultRow(rs)); }
        }
        return out;
    }

    public JsonArray listAll() throws SQLException { return list(null,0); }

    public JsonObject get(long id) throws SQLException {
        try(Connection c=Database.getConnection(); PreparedStatement ps=c.prepareStatement("SELECT * FROM "+table+" WHERE id=?")) {
            ps.setLong(1,id); try(ResultSet rs=ps.executeQuery()){ return rs.next()?resultRow(rs):null; }
        }
    }

    public JsonObject create(JsonObject input, Map<String,Object> fixed) throws SQLException {
        LinkedHashMap<String,Object> values=new LinkedHashMap<>();
        if(fixed!=null) values.putAll(fixed);
        for(String col:columns) if(input.has(col)&&!input.get(col).isJsonNull()) values.put(col,fromJson(input.get(col)));
        if(values.isEmpty()) throw new IllegalArgumentException("No valid fields supplied");
        StringBuilder names=new StringBuilder(), marks=new StringBuilder();
        for(String col:values.keySet()) { if(names.length()>0){names.append(',');marks.append(',');} names.append(col); marks.append('?'); }
        String sql="INSERT INTO "+table+"("+names+") VALUES("+marks+")";
        try(Connection c=Database.getConnection(); PreparedStatement ps=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)) {
            int i=1; for(Object v:values.values()) ps.setObject(i++,v);
            ps.executeUpdate();
            try(ResultSet keys=ps.getGeneratedKeys()){ if(keys.next()) return get(keys.getLong(1)); }
        }
        return null;
    }

    public JsonObject update(long id,JsonObject input) throws SQLException {
        LinkedHashMap<String,Object> values=new LinkedHashMap<>();
        for(String col:columns) if(input.has(col)&&!input.get(col).isJsonNull()) values.put(col,fromJson(input.get(col)));
        if(values.isEmpty()) throw new IllegalArgumentException("No fields supplied");
        StringBuilder set=new StringBuilder();
        for(String col:values.keySet()){if(set.length()>0)set.append(',');set.append(col).append("=?");}
        try(Connection c=Database.getConnection(); PreparedStatement ps=c.prepareStatement("UPDATE "+table+" SET "+set+" WHERE id=?")) {
            int i=1; for(Object v:values.values()) ps.setObject(i++,v); ps.setLong(i,id); ps.executeUpdate(); return get(id);
        }
    }

    public boolean delete(long id) throws SQLException {
        try(Connection c=Database.getConnection(); PreparedStatement ps=c.prepareStatement("DELETE FROM "+table+" WHERE id=?")) {
            ps.setLong(1,id); return ps.executeUpdate()>0;
        }
    }

    private Object fromJson(com.google.gson.JsonElement e){
        if(e.isJsonPrimitive()){
            var p=e.getAsJsonPrimitive();
            if(p.isBoolean()) return p.getAsBoolean();
            if(p.isNumber()) { try{return p.getAsDouble();}catch(Exception ex){return p.getAsString();}}
            return p.getAsString();
        }
        return e.toString();
    }

    private JsonObject resultRow(ResultSet rs) throws SQLException {
        JsonObject o=new JsonObject();
        ResultSetMetaData md=rs.getMetaData();
        for(int i=1;i<=md.getColumnCount();i++){
            Object v=rs.getObject(i); if(v!=null) o.addProperty(md.getColumnLabel(i),v.toString());
        }
        return o;
    }
}
