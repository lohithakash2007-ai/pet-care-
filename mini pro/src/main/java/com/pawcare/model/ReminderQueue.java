package com.pawcare.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

public class ReminderQueue {
    private final PriorityQueue<Reminder> queue = new PriorityQueue<>(
        Comparator.comparing((Reminder r) -> r.getPriority().ordinal())
            .thenComparing(Reminder::getScheduledAt)
            .thenComparingLong(Reminder::getId)
    );

    public void addReminder(Reminder reminder) { queue.offer(reminder); }
    public Reminder getNextReminder() { return queue.peek(); }
    public List<Reminder> displayReminders() { return new ArrayList<>(queue); }
    public boolean removeReminder(long reminderId) {
        return queue.removeIf(reminder -> reminder.getId() == reminderId);
    }
    public boolean updateReminderPriority(long reminderId, Reminder.Priority priority) {
        for (Reminder reminder : queue) {
            if (reminder.getId() == reminderId) {
                queue.remove(reminder);
                reminder.setPriority(priority);
                queue.offer(reminder);
                return true;
            }
        }
        return false;
    }
    public int size() { return queue.size(); }
    public Reminder peekNextReminder(){return getNextReminder();}
    public java.util.List<Reminder> getAllRemindersInPriorityOrder(){
        java.util.PriorityQueue<Reminder> copy=new java.util.PriorityQueue<>(queue);
        java.util.List<Reminder> ordered=new java.util.ArrayList<>();
        while(!copy.isEmpty())ordered.add(copy.poll());
        return ordered;
    }
    public boolean removeReminder(int reminderId){return removeReminder((long)reminderId);}
    public boolean updateReminderPriority(int reminderId,Reminder.Priority priority){return updateReminderPriority((long)reminderId,priority);}
    public void rebuildQueue(java.util.List<Reminder> reminders){
        queue.clear();
        for(Reminder reminder:reminders){if(!reminder.isCompleted())queue.offer(reminder);}
    }
}
