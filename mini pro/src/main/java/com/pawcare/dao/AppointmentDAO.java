package com.pawcare.dao;
import com.google.gson.*;
import java.sql.SQLException;
public class AppointmentDAO {
 private final GenericDAO d=new GenericDAO("appointments",new String[]{"pet_id","vet_name","clinic_name","contact_info","appointment_at","reason","status"});
 public JsonArray list(){try{return d.listAll();}catch(SQLException e){throw new RuntimeException(e);}}
 public JsonObject create(JsonObject j){try{return d.create(j,null);}catch(SQLException e){throw new RuntimeException(e);} }
 public JsonObject update(long id,JsonObject j){try{return d.update(id,j);}catch(SQLException e){throw new RuntimeException(e);} }
 public boolean delete(long id){try{return d.delete(id);}catch(SQLException e){throw new RuntimeException(e);} }
}
