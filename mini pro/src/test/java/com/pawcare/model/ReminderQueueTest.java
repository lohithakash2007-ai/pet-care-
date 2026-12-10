package com.pawcare.model;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ReminderQueueTest {
    private Reminder reminder(long id,Reminder.Priority priority,LocalDateTime time){
        return new Reminder(id,1,"Reminder "+id,"General",priority,time,"",false);
    }
    @Test void urgentPrecedesLowerPriorities(){
        ReminderQueue queue=new ReminderQueue();
        queue.addReminder(reminder(1,Reminder.Priority.LOW,LocalDateTime.now()));
        queue.addReminder(reminder(2,Reminder.Priority.URGENT,LocalDateTime.now().plusDays(2)));
        queue.addReminder(reminder(3,Reminder.Priority.HIGH,LocalDateTime.now().plusDays(1)));
        assertEquals(Reminder.Priority.URGENT,queue.getNextReminder().getPriority());
    }
    @Test void equalPriorityUsesEarlierTimeThenId(){
        ReminderQueue queue=new ReminderQueue();
        LocalDateTime time=LocalDateTime.now();
        queue.addReminder(reminder(9,Reminder.Priority.HIGH,time.plusHours(2)));
        queue.addReminder(reminder(7,Reminder.Priority.HIGH,time.plusHours(1)));
        queue.addReminder(reminder(8,Reminder.Priority.HIGH,time.plusHours(1)));
        List<Reminder> ordered=queue.getAllRemindersInPriorityOrder();
        assertEquals(7,ordered.get(0).getId());
        assertEquals(8,ordered.get(1).getId());
    }
    @Test void rebuildExcludesCompletedAndUpdatesPriority(){
        ReminderQueue queue=new ReminderQueue();
        LocalDateTime time=LocalDateTime.now();
        Reminder completed=reminder(1,Reminder.Priority.URGENT,time);
        Reminder pending=reminder(2,Reminder.Priority.LOW,time);
        java.lang.reflect.Field completedField;
        try{
            completedField=Reminder.class.getDeclaredField("completed");
            completedField.setAccessible(true);
            completedField.setBoolean(completed,true);
        }catch(Exception e){throw new RuntimeException(e);}
        queue.rebuildQueue(List.of(completed,pending));
        assertEquals(1,queue.size());
        assertTrue(queue.updateReminderPriority(2,Reminder.Priority.HIGH));
        assertEquals(Reminder.Priority.HIGH,queue.getNextReminder().getPriority());
        assertTrue(queue.removeReminder(2));
        assertEquals(0,queue.size());
    }
}
