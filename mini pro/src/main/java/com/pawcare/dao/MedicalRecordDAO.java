package com.pawcare.dao;
import com.google.gson.*;import java.sql.SQLException;
public class MedicalRecordDAO {
 private final GenericDAO d=new GenericDAO("medical_records",new String[]{"pet_id","record_type","record_date","title","description","veterinarian","notes"});
 public JsonArray list(){try{return d.listAll();}catch(SQLException e){throw new RuntimeException(e);}}
 public JsonObject create(JsonObject j){try{return d.create(j,null);}catch(SQLException e){throw new RuntimeException(e);}}
 public JsonObject update(long id,JsonObject j){try{return d.update(id,j);}catch(SQLException e){throw new RuntimeException(e);}}
 public boolean delete(long id){try{return d.delete(id);}catch(SQLException e){throw new RuntimeException(e);}}
}
