package com.pawcare.dao;

import com.google.gson.*;
import com.pawcare.Database;
import com.pawcare.model.Reminder;
import com.pawcare.model.ReminderQueue;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ReminderDAO {
    private final GenericDAO generic = new GenericDAO("reminders",
        new String[]{"pet_id","title","category","priority","scheduled_at","description","completed"});

    public JsonArray list() throws SQLException {
        ReminderQueue queue=loadQueue();
        JsonArray out=new JsonArray();
        for(Reminder r:queue.displayReminders().stream().sorted().toList()) {
            JsonObject o=new JsonObject();
            o.addProperty("id",r.getId()); o.addProperty("pet_id",r.getPetId());
            o.addProperty("title",r.getTitle()); o.addProperty("category",r.getCategory());
            o.addProperty("priority",r.getPriority().name());
            o.addProperty("scheduled_at",r.getScheduledAt().toString().replace('T',' '));
            o.addProperty("description",r.getDescription()==null?"":r.getDescription());
            o.addProperty("completed",r.isCompleted());
            out.add(o);
        }
        return out;
    }
    public JsonObject create(JsonObject j) throws SQLException {
        JsonObject created=generic.create(j,null);
        ReminderQueue queue=loadQueue();
        return created;
    }
    public JsonObject update(long id,JsonObject j) throws SQLException { return generic.update(id,j); }
    public boolean delete(long id) throws SQLException { return generic.delete(id); }

    public ReminderQueue loadQueue() throws SQLException {
        ReminderQueue queue=new ReminderQueue();
        try(Connection c=Database.getConnection();
            PreparedStatement ps=c.prepareStatement("SELECT * FROM reminders WHERE completed=FALSE ORDER BY scheduled_at")) {
            try(ResultSet rs=ps.executeQuery()) {
                while(rs.next()) {
                    Timestamp ts=rs.getTimestamp("scheduled_at");
                    Reminder r=new Reminder(rs.getLong("id"),rs.getLong("pet_id"),rs.getString("title"),
                        rs.getString("category"),Reminder.Priority.valueOf(rs.getString("priority")),
                        ts==null?LocalDateTime.now():ts.toLocalDateTime(),
                        rs.getString("description"),rs.getBoolean("completed"));
                    queue.addReminder(r);
                }
            }
        }
        return queue;
    }
}
