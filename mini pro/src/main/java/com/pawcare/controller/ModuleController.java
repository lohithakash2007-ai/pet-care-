package com.pawcare.controller;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.pawcare.dao.*;
import com.pawcare.model.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class ModuleController {
    private final AppointmentDAO appointments=new AppointmentDAO();
    private final FeedingDAO feeding=new FeedingDAO();
    private final MedicalRecordDAO medical=new MedicalRecordDAO();
    private final HealthRecordDAO health=new HealthRecordDAO();
    private final GroomingDAO grooming=new GroomingDAO();
    private final ExpenseDAO expenses=new ExpenseDAO();
    private final FoodInventoryDAO inventory=new FoodInventoryDAO();
    private final NotificationDAO notifications=new NotificationDAO();
    private final ReminderDAO reminders=new ReminderDAO();
    private final PetDAO pets=new PetDAO();
    private final GenericDAO checklist=new GenericDAO("daily_checklist",
        new String[]{"pet_id","task_name","task_date","category","completed","completed_at"});

    private Long userId(HttpSession session){
        Object u=session.getAttribute("USER");
        if(!(u instanceof User)) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Authentication required");
        return ((User)u).getId();
    }

    @GetMapping("/pets") public JsonArray pets(HttpSession s)throws Exception{return pets.list(userId(s));}
    @GetMapping("/pets/{id}") public JsonObject pet(@PathVariable long id)throws Exception{
        JsonObject pet=pets.get(id);if(pet==null)throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Pet not found");return pet;
    }
    @PostMapping("/pets") public JsonObject createPet(@RequestBody JsonObject body,HttpSession s)throws Exception{return pets.create(userId(s),body);}
    @PutMapping("/pets/{id}") public JsonObject updatePet(@PathVariable long id,@RequestBody JsonObject body)throws Exception{return pets.update(id,body);}
    @DeleteMapping("/pets/{id}") public Map<String,Object> deletePet(@PathVariable long id)throws Exception{
        if(!pets.delete(id))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Pet not found");return Map.of("deleted",true);
    }

    @GetMapping({"/feedings","/feeding"}) public JsonArray feeding(){return feeding.list();}
    @PostMapping({"/feedings","/feeding"}) public JsonObject createFeeding(@RequestBody JsonObject body){return feeding.create(body);}
    @PutMapping({"/feedings/{id}","/feeding/{id}"}) public JsonObject updateFeeding(@PathVariable long id,@RequestBody JsonObject body){return feeding.update(id,body);}
    @DeleteMapping({"/feedings/{id}","/feeding/{id}"}) public Map<String,Object> deleteFeeding(@PathVariable long id){return feeding.delete(id)?Map.of("deleted",true):Map.of("deleted",false);}

    @GetMapping("/appointments") public JsonArray appointments(){return appointments.list();}
    @PostMapping("/appointments") public JsonObject createAppointment(@RequestBody JsonObject body){return appointments.create(body);}
    @PutMapping("/appointments/{id}") public JsonObject updateAppointment(@PathVariable long id,@RequestBody JsonObject body){return appointments.update(id,body);}
    @DeleteMapping("/appointments/{id}") public Map<String,Object> deleteAppointment(@PathVariable long id){return appointments.delete(id)?Map.of("deleted",true):Map.of("deleted",false);}

    @GetMapping("/reminders") public JsonArray reminders()throws Exception{return reminders.list();}
    @GetMapping("/reminders/priority-queue") public JsonArray priorityQueue()throws Exception{return reminders.list();}
    @PostMapping("/reminders") public JsonObject createReminder(@RequestBody JsonObject body)throws Exception{return reminders.create(body);}
    @PutMapping("/reminders/{id}") public JsonObject updateReminder(@PathVariable long id,@RequestBody JsonObject body)throws Exception{return reminders.update(id,body);}
    @DeleteMapping("/reminders/{id}") public Map<String,Object> deleteReminder(@PathVariable long id)throws Exception{return reminders.delete(id)?Map.of("deleted",true):Map.of("deleted",false);}

    @GetMapping({"/medical-records","/medical"}) public JsonArray medical(){return medical.list();}
    @PostMapping({"/medical-records","/medical"}) public JsonObject createMedical(@RequestBody JsonObject body){return medical.create(body);}
    @PutMapping("/medical-records/{id}") public JsonObject updateMedical(@PathVariable long id,@RequestBody JsonObject body){return medical.update(id,body);}
    @DeleteMapping("/medical-records/{id}") public Map<String,Object> deleteMedical(@PathVariable long id){return medical.delete(id)?Map.of("deleted",true):Map.of("deleted",false);}

    @GetMapping({"/health-records","/health"}) public JsonArray health(){return health.list();}
    @PostMapping({"/health-records","/health"}) public JsonObject createHealth(@RequestBody JsonObject body){return health.create(body);}
    @PutMapping("/health-records/{id}") public JsonObject updateHealth(@PathVariable long id,@RequestBody JsonObject body){return health.update(id,body);}
    @DeleteMapping("/health-records/{id}") public Map<String,Object> deleteHealth(@PathVariable long id){return health.delete(id)?Map.of("deleted",true):Map.of("deleted",false);}

    @GetMapping("/grooming") public JsonArray grooming(){return grooming.list();}
    @PostMapping("/grooming") public JsonObject createGrooming(@RequestBody JsonObject body){return grooming.create(body);}
    @PutMapping("/grooming/{id}") public JsonObject updateGrooming(@PathVariable long id,@RequestBody JsonObject body){return grooming.update(id,body);}
    @DeleteMapping("/grooming/{id}") public Map<String,Object> deleteGrooming(@PathVariable long id){return grooming.delete(id)?Map.of("deleted",true):Map.of("deleted",false);}

    @GetMapping("/inventory") public JsonArray inventory(){return inventory.list();}
    @PostMapping("/inventory") public JsonObject createInventory(@RequestBody JsonObject body){return inventory.create(body);}
    @PutMapping("/inventory/{id}") public JsonObject updateInventory(@PathVariable long id,@RequestBody JsonObject body){return inventory.update(id,body);}
    @DeleteMapping("/inventory/{id}") public Map<String,Object> deleteInventory(@PathVariable long id){return inventory.delete(id)?Map.of("deleted",true):Map.of("deleted",false);}

    @GetMapping("/expenses") public JsonArray expenses(){return expenses.list();}
    @PostMapping("/expenses") public JsonObject createExpense(@RequestBody JsonObject body){return expenses.create(body);}
    @PutMapping("/expenses/{id}") public JsonObject updateExpense(@PathVariable long id,@RequestBody JsonObject body){return expenses.update(id,body);}
    @DeleteMapping("/expenses/{id}") public Map<String,Object> deleteExpense(@PathVariable long id){return expenses.delete(id)?Map.of("deleted",true):Map.of("deleted",false);}

    @GetMapping("/checklist") public JsonArray checklist()throws Exception{return checklist.listAll();}
    @PostMapping("/checklist") public JsonObject createChecklist(@RequestBody JsonObject body)throws Exception{return checklist.create(body,null);}
    @PutMapping("/checklist/{id}") public JsonObject updateChecklist(@PathVariable long id,@RequestBody JsonObject body)throws Exception{return checklist.update(id,body);}
    @DeleteMapping("/checklist/{id}") public Map<String,Object> deleteChecklist(@PathVariable long id)throws Exception{return checklist.delete(id)?Map.of("deleted",true):Map.of("deleted",false);}

    @GetMapping("/notifications") public JsonArray notifications(){return notifications.list();}
    @PutMapping("/notifications/{id}/read") public JsonObject readNotification(@PathVariable long id)throws Exception{
        JsonObject body=new JsonObject();body.addProperty("is_read",true);return notifications.update(id,body);
    }
    @DeleteMapping("/notifications/{id}") public Map<String,Object> deleteNotification(@PathVariable long id){return notifications.delete(id)?Map.of("deleted",true):Map.of("deleted",false);}
}
