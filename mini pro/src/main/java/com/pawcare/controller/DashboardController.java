package com.pawcare.controller;

import com.pawcare.Database;
import com.pawcare.model.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class DashboardController {
    @GetMapping("/api/dashboard")
    public Map<String,Object> dashboard(HttpSession session){
        Object u=session.getAttribute("USER");
        if(!(u instanceof User))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Authentication required");
        long userId=((User)u).getId();
        Map<String,Object> data=new LinkedHashMap<>();
        try(Connection c=Database.getConnection()){
            data.put("pets",count(c,"SELECT COUNT(*) FROM pets WHERE user_id=?",userId));
            data.put("today_feeding",count(c,"SELECT COUNT(*) FROM feeding_schedules fs JOIN pets p ON p.id=fs.pet_id WHERE p.user_id=? AND fs.schedule_date=CURDATE()",userId));
            data.put("upcoming_appointments",count(c,"SELECT COUNT(*) FROM appointments a JOIN pets p ON p.id=a.pet_id WHERE p.user_id=? AND a.appointment_at>=NOW() AND a.status='SCHEDULED'",userId));
            data.put("pending_reminders",count(c,"SELECT COUNT(*) FROM reminders r JOIN pets p ON p.id=r.pet_id WHERE p.user_id=? AND r.completed=FALSE",userId));
            data.put("overdue",count(c,"SELECT COUNT(*) FROM reminders r JOIN pets p ON p.id=r.pet_id WHERE p.user_id=? AND r.completed=FALSE AND r.scheduled_at<NOW()",userId));
            data.put("low_stock",count(c,"SELECT COUNT(*) FROM food_inventory WHERE user_id=? AND (quantity<=COALESCE(minimum_stock_threshold,2) OR (expiry_date IS NOT NULL AND expiry_date<=CURDATE()))",userId));
            data.put("expense_total",amount(c,"SELECT COALESCE(SUM(amount),0) FROM expenses WHERE user_id=?",userId));
            data.put("monthly_expense",amount(c,"SELECT COALESCE(SUM(amount),0) FROM expenses WHERE user_id=? AND YEAR(expense_date)=YEAR(CURDATE()) AND MONTH(expense_date)=MONTH(CURDATE())",userId));
        }catch(SQLException e){throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"Could not load dashboard");}
        return data;
    }
    private int count(Connection c,String sql,long userId)throws SQLException{try(PreparedStatement ps=c.prepareStatement(sql)){ps.setLong(1,userId);try(ResultSet rs=ps.executeQuery()){rs.next();return rs.getInt(1);}}}
    private double amount(Connection c,String sql,long userId)throws SQLException{try(PreparedStatement ps=c.prepareStatement(sql)){ps.setLong(1,userId);try(ResultSet rs=ps.executeQuery()){rs.next();return rs.getDouble(1);}}}
}
