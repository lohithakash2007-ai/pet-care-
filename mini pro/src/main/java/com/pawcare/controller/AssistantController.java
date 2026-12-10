package com.pawcare.controller;

import com.pawcare.Database;
import com.pawcare.model.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/assistant")
public class AssistantController {
    @Value("${app.ai.api-key:}")
    private String apiKey;

    @PostMapping("/chat")
    public Map<String,Object> chat(@RequestBody Map<String,Object> body,HttpSession session){
        Object u=session.getAttribute("USER");
        if(!(u instanceof User))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Authentication required");
        long userId=((User)u).getId();
        String message=String.valueOf(body.getOrDefault("message","")).trim();
        if(message.isEmpty())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Message is required");
        if(!apiKey.isBlank())return Map.of("reply","A live AI provider is configured, but no provider client has been selected. Configure PAWCARE_AI_API_URL and add the approved provider call before sending data externally.","mode","configured");
        String reply=ruleBasedReply(message,userId);
        return Map.of("reply",reply,"mode","rule-based","timestamp",LocalDateTime.now().toString());
    }

    private String ruleBasedReply(String message,long userId){
        String m=message.toLowerCase(Locale.ROOT);
        if(m.contains("feed")||m.contains("meal"))return "General feeding guidance should match the pet's size, species, age, veterinarian guidance and food label. PawCare can store breakfast, lunch, dinner and snack schedules; avoid abrupt diet changes.";
        if(m.contains("vaccin"))return "Vaccination timing varies by species, age, travel, environment and veterinarian guidance. PawCare can schedule reminders for future vaccination dates; consult a qualified veterinarian for the correct plan.";
        if(m.contains("groom")||m.contains("bath"))return "Grooming frequency depends on breed, coat, skin condition and activity. PawCare can track bathing, brushing and nail-trimming schedules.";
        if(m.contains("reminder"))return "PawCare orders pending reminders by URGENT, HIGH, MEDIUM, then LOW. When priorities match, earlier scheduled times appear first.";
        if(m.contains("weight")||m.contains("health"))return "Track weight regularly with consistent conditions and discuss notable changes or symptoms with a qualified veterinarian. PawCare does not classify values as healthy or diagnose illness.";
        try(Connection c=Database.getConnection();
            PreparedStatement ps=c.prepareStatement("SELECT COUNT(*) FROM pets WHERE user_id=?")){
            ps.setLong(1,userId);
            try(ResultSet rs=ps.executeQuery()){if(rs.next()&&rs.getInt(1)>0)return "You currently have "+rs.getInt(1)+" registered pet(s). You can review their schedules from the Dashboard or Pet pages."; }
        }catch(SQLException ignored){}
        return "PawCare Assistant can explain general pet-care routines and show how to use your reminder, feeding and health pages. For symptoms or medical decisions, consult a qualified veterinarian.";
    }
}
