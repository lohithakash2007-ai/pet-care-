package com.pawcare.dao;
import com.google.gson.*;import java.sql.SQLException;
public class HealthRecordDAO {
 private final GenericDAO d=new GenericDAO("health_records",new String[]{"pet_id","record_date","weight","checkup_date","allergies","previous_treatment","medication","veterinary_notes"});
 public JsonArray list(){try{return d.listAll();}catch(SQLException e){throw new RuntimeException(e);}}
 public JsonObject create(JsonObject j){try{return d.create(j,null);}catch(SQLException e){throw new RuntimeException(e);}}
 public JsonObject update(long id,JsonObject j){try{return d.update(id,j);}catch(SQLException e){throw new RuntimeException(e);}}
 public boolean delete(long id){try{return d.delete(id);}catch(SQLException e){throw new RuntimeException(e);}}
}
