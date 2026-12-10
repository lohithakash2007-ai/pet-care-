package com.pawcare.controller;

import com.pawcare.Database;
import com.pawcare.model.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.sql.*;
import java.util.Map;

@RestController
@RequestMapping("/api/settings")
public class SettingsController {
    @GetMapping
    public Map<String,Object> get(HttpSession session){
        long id=userId(session);
        try(Connection c=Database.getConnection();PreparedStatement ps=c.prepareStatement("SELECT theme,notification_preferences FROM user_settings WHERE user_id=?")){
            ps.setLong(1,id);
            try(ResultSet rs=ps.executeQuery()){if(rs.next())return Map.of("theme",rs.getString("theme"),"notificationPreferences",rs.getString("notification_preferences")==null?"{}":rs.getString("notification_preferences")); }
        }catch(SQLException e){throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"Could not load settings");}
        return Map.of("theme","light","notificationPreferences","{}");
    }
    @PutMapping
    public Map<String,Object> update(@RequestBody Map<String,Object> body,HttpSession session){
        long id=userId(session);String theme=String.valueOf(body.getOrDefault("theme","light"));
        String prefs=body.getOrDefault("notificationPreferences","{}").toString();
        String sql="INSERT INTO user_settings(user_id,theme,notification_preferences) VALUES(?,?,?) ON DUPLICATE KEY UPDATE theme=VALUES(theme),notification_preferences=VALUES(notification_preferences)";
        try(Connection c=Database.getConnection();PreparedStatement ps=c.prepareStatement(sql)){ps.setLong(1,id);ps.setString(2,theme);ps.setString(3,prefs);ps.executeUpdate();return Map.of("saved",true);}
        catch(SQLException e){throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"Could not save settings");}
    }
    private long userId(HttpSession session){Object u=session.getAttribute("USER");if(!(u instanceof User))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Authentication required");return ((User)u).getId();}
}
