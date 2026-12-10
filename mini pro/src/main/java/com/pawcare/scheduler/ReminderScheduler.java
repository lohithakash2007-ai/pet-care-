package com.pawcare.scheduler;

import com.pawcare.Database;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.sql.*;

@Component
public class ReminderScheduler {
    @Scheduled(fixedDelay=300000,initialDelay=30000)
    public void createReminderNotifications(){
        String sql="INSERT INTO notifications(user_id,title,message,notification_type,is_read) " +
            "SELECT p.user_id,CONCAT('Overdue: ',r.title),r.description,'OVERDUE',FALSE " +
            "FROM reminders r JOIN pets p ON p.id=r.pet_id " +
            "WHERE r.completed=FALSE AND r.scheduled_at<NOW() " +
            "AND NOT EXISTS (SELECT 1 FROM notifications n WHERE n.user_id=p.user_id AND n.title=CONCAT('Overdue: ',r.title) AND n.created_at>=NOW()-INTERVAL 1 DAY)";
        try(Connection c=Database.getConnection();PreparedStatement ps=c.prepareStatement(sql)){ps.executeUpdate();}
        catch(SQLException ignored){}
    }
}
