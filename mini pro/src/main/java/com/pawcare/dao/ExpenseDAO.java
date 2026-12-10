package com.pawcare.dao;
import com.google.gson.*;import java.sql.SQLException;
public class ExpenseDAO {
 private final GenericDAO d=new GenericDAO("expenses",new String[]{"user_id","pet_id","category","amount","expense_date","description"});
 public JsonArray list(){try{return d.listAll();}catch(SQLException e){throw new RuntimeException(e);}}
 public JsonObject create(JsonObject j){try{j.addProperty("user_id",1);return d.create(j,null);}catch(SQLException e){throw new RuntimeException(e);}}
 public JsonObject update(long id,JsonObject j){try{return d.update(id,j);}catch(SQLException e){throw new RuntimeException(e);}}
 public boolean delete(long id){try{return d.delete(id);}catch(SQLException e){throw new RuntimeException(e);}}
}
