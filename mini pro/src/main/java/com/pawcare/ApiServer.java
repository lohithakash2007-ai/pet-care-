package com.pawcare;

import com.google.gson.*;
import com.pawcare.dao.*;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.Base64;

public class ApiServer {
    private static final Gson GSON=new GsonBuilder().setPrettyPrinting().create();
    private static final PetDAO pets=new PetDAO();
    private static final ReminderDAO reminders=new ReminderDAO();
    private static final AppointmentDAO appointments=new AppointmentDAO();
    private static final FeedingDAO feeding=new FeedingDAO();
    private static final MedicalRecordDAO medical=new MedicalRecordDAO();
    private static final HealthRecordDAO health=new HealthRecordDAO();
    private static final GroomingDAO grooming=new GroomingDAO();
    private static final ExpenseDAO expenses=new ExpenseDAO();
    private static final FoodInventoryDAO inventory=new FoodInventoryDAO();
    private static final NotificationDAO notifications=new NotificationDAO();
    private static final GenericDAO checklist=new GenericDAO("daily_checklist",
        new String[]{"pet_id","task_name","task_date","category","completed","completed_at"});

    public static void start() throws IOException {
        int port=Integer.parseInt(System.getenv().getOrDefault("PORT","8080"));
        HttpServer server=HttpServer.create(new InetSocketAddress(port),0);
        server.createContext("/",ApiServer::handleRoot);
        server.createContext("/api",ApiServer::handleApi);
        server.setExecutor(java.util.concurrent.Executors.newCachedThreadPool());
        server.start();
        System.out.println("PawCare is running at http://localhost:"+port);
    }

    private static void handleRoot(HttpExchange ex) throws IOException {
        String path=ex.getRequestURI().getPath();
        if(path.equals("/")) path="/index.html";
        String resource="/static"+path;
        try(InputStream in=ApiServer.class.getResourceAsStream(resource)){
            if(in!=null){
                byte[] bytes=in.readAllBytes();
                String mime=path.endsWith(".css")?"text/css":path.endsWith(".js")?"application/javascript":"text/html";
                ex.getResponseHeaders().set("Content-Type",mime+"; charset=utf-8");
                ex.sendResponseHeaders(200,bytes.length);
                try(OutputStream os=ex.getResponseBody()){os.write(bytes);}
                return;
            }
        }
        Path file=Path.of("src/main/resources/static"+path);
        if(Files.exists(file)&&Files.isRegularFile(file)){
            String mime=path.endsWith(".css")?"text/css":path.endsWith(".js")?"application/javascript":"text/html";
            ex.getResponseHeaders().set("Content-Type",mime+"; charset=utf-8");
            byte[] bytes=Files.readAllBytes(file); ex.sendResponseHeaders(200,bytes.length);
            try(OutputStream os=ex.getResponseBody()){os.write(bytes);} return;
        }
        send(ex,404,"{\"error\":\"Not found\"}");
    }

    private static void handleApi(HttpExchange ex) throws IOException {
        ex.getResponseHeaders().set("Access-Control-Allow-Origin","*");
        ex.getResponseHeaders().set("Access-Control-Allow-Headers","Content-Type");
        ex.getResponseHeaders().set("Access-Control-Allow-Methods","GET,POST,PUT,DELETE,OPTIONS");
        if(ex.getRequestMethod().equals("OPTIONS")){ex.sendResponseHeaders(204,-1);return;}
        String path=ex.getRequestURI().getPath();
        String method=ex.getRequestMethod();
        try{
            if(path.equals("/api/dashboard")&&method.equals("GET")) sendDashboard(ex);
            else if(path.startsWith("/api/pets")) routePet(ex,path,method);
            else if(path.startsWith("/api/reminders")) routeReminder(ex,path,method);
            else if(path.startsWith("/api/appointments")) routeCollection(ex,path,method,appointments);
            else if(path.startsWith("/api/feeding")) routeCollection(ex,path,method,feeding);
            else if(path.startsWith("/api/medical")) routeCollection(ex,path,method,medical);
            else if(path.startsWith("/api/health")) routeCollection(ex,path,method,health);
            else if(path.startsWith("/api/grooming")) routeCollection(ex,path,method,grooming);
            else if(path.startsWith("/api/expenses")) routeCollection(ex,path,method,expenses);
            else if(path.startsWith("/api/inventory")) routeCollection(ex,path,method,inventory);
            else if(path.startsWith("/api/notifications")) routeCollection(ex,path,method,notifications);
            else if(path.startsWith("/api/checklist")) routeChecklist(ex,path,method);
            else if(path.equals("/api/ai/chat")&&method.equals("POST")) aiChat(ex);
            else send(ex,404,"{\"error\":\"Endpoint not found\"}");
        }catch(SQLException e){send(ex,500,"{\"error\":\"Database operation failed\"}");}
        catch(IllegalArgumentException e){send(ex,400,"{\"error\":\""+esc(e.getMessage())+"\"}");}
        catch(RuntimeException e){e.printStackTrace();send(ex,500,"{\"error\":\"Database operation failed\",\"detail\":\""+esc(e.getMessage())+"\"}");}
    }

    private static void routePet(HttpExchange ex,String path,String method)throws IOException,SQLException{
        long id=resourceId(path);
        if(method.equals("GET")&&id<0) send(ex,200,pets.list(1).toString());
        else if(method.equals("GET")) {JsonObject o=pets.get(id);if(o==null)send(ex,404,"{\"error\":\"Pet not found\"}");else send(ex,200,o.toString());}
        else if(method.equals("POST")) {JsonObject j=readJson(ex);send(ex,201,pets.create(1,j).toString());}
        else if(method.equals("PUT")&&id>=0) send(ex,200,pets.update(id,readJson(ex)).toString());
        else if(method.equals("DELETE")&&id>=0){if(pets.delete(id))send(ex,200,"{\"deleted\":true}");else send(ex,404,"{\"error\":\"Pet not found\"}");}
        else send(ex,405,"{\"error\":\"Method not allowed\"}");
    }
    private static void routeReminder(HttpExchange ex,String path,String method)throws IOException,SQLException{
        long id=resourceId(path);
        if(method.equals("GET")&&id<0) send(ex,200,reminders.list().toString());
        else if(method.equals("POST")) send(ex,201,reminders.create(readJson(ex)).toString());
        else if(method.equals("PUT")&&id>=0) send(ex,200,reminders.update(id,readJson(ex)).toString());
        else if(method.equals("DELETE")&&id>=0){if(reminders.delete(id))send(ex,200,"{\"deleted\":true}");else send(ex,404,"{\"error\":\"Reminder not found\"}");}
        else send(ex,405,"{\"error\":\"Method not allowed\"}");
    }
    private interface CollectionDAO {JsonArray list();JsonObject create(JsonObject j);JsonObject update(long id,JsonObject j);boolean delete(long id);}
    private static void routeCollection(HttpExchange ex,String path,String method,Object dao)throws IOException{
        long id=resourceId(path);
        CollectionDAO d=(CollectionDAO)java.lang.reflect.Proxy.newProxyInstance(CollectionDAO.class.getClassLoader(),
            new Class[]{CollectionDAO.class},(proxy,m,args)->m.invoke(dao,args));
        if(method.equals("GET")&&id<0) send(ex,200,d.list().toString());
        else if(method.equals("POST")) send(ex,201,d.create(readJson(ex)).toString());
        else if(method.equals("PUT")&&id>=0) send(ex,200,d.update(id,readJson(ex)).toString());
        else if(method.equals("DELETE")&&id>=0){if(d.delete(id))send(ex,200,"{\"deleted\":true}");else send(ex,404,"{\"error\":\"Record not found\"}");}
        else send(ex,405,"{\"error\":\"Method not allowed\"}");
    }
    private static void routeChecklist(HttpExchange ex,String path,String method)throws IOException,SQLException{
        long id=resourceId(path);
        if(method.equals("GET")&&id<0) send(ex,200,checklist.listAll().toString());
        else if(method.equals("POST")) send(ex,201,checklist.create(readJson(ex),null).toString());
        else if(method.equals("PUT")&&id>=0) send(ex,200,checklist.update(id,readJson(ex)).toString());
        else if(method.equals("DELETE")&&id>=0){if(checklist.delete(id))send(ex,200,"{\"deleted\":true}");else send(ex,404,"{\"error\":\"Task not found\"}");}
        else send(ex,405,"{\"error\":\"Method not allowed\"}");
    }

    private static void sendDashboard(HttpExchange ex)throws IOException{
        JsonObject d=new JsonObject();
        try(Connection c=Database.getConnection()){
            d.addProperty("pets",scalar(c,"SELECT COUNT(*) FROM pets"));
            d.addProperty("today_feeding",scalar(c,"SELECT COUNT(*) FROM feeding_schedules WHERE schedule_date=CURDATE()"));
            d.addProperty("upcoming_appointments",scalar(c,"SELECT COUNT(*) FROM appointments WHERE appointment_at>=NOW() AND status='SCHEDULED'"));
            d.addProperty("pending_reminders",scalar(c,"SELECT COUNT(*) FROM reminders WHERE completed=FALSE"));
            d.addProperty("overdue",scalar(c,"SELECT COUNT(*) FROM reminders WHERE completed=FALSE AND scheduled_at<NOW()"));
            d.addProperty("low_stock",scalar(c,"SELECT COUNT(*) FROM food_inventory WHERE quantity<=2 OR (expiry_date IS NOT NULL AND expiry_date<=DATE_ADD(CURDATE(),INTERVAL 30 DAY))"));
            d.addProperty("expense_total",scalar(c,"SELECT COALESCE(SUM(amount),0) FROM expenses"));
            d.addProperty("monthly_expense",scalar(c,"SELECT COALESCE(SUM(amount),0) FROM expenses WHERE YEAR(expense_date)=YEAR(CURDATE()) AND MONTH(expense_date)=MONTH(CURDATE())"));
        }catch(SQLException e){throw new RuntimeException(e);}
        send(ex,200,d.toString());
    }
    private static int scalar(Connection c,String sql)throws SQLException{try(Statement s=c.createStatement();ResultSet r=s.executeQuery(sql)){return r.next()?r.getInt(1):0;}}
    private static void aiChat(HttpExchange ex)throws IOException{
        JsonObject j=readJson(ex); String message=j.has("message")?j.get("message").getAsString().trim(): "";
        if(message.isEmpty()){send(ex,400,"{\"error\":\"Message is required\"}");return;}
        String key=System.getenv("PAWCARE_AI_API_KEY");
        String reply="PawCare Assistant: I can help with general pet-care routines and reminder planning. For health concerns or unusual symptoms, please consult a qualified veterinarian.";
        if(key!=null&&!key.isBlank()){
            reply="AI integration is configured. Add an approved provider call in ApiServer.aiChat() to enable live responses.";
        }
        JsonObject r=new JsonObject();r.addProperty("reply",reply);send(ex,200,r.toString());
    }
    private static JsonObject readJson(HttpExchange ex)throws IOException{
        try(InputStream in=ex.getRequestBody()){String s=new String(in.readAllBytes(),StandardCharsets.UTF_8).trim();if(s.isEmpty())throw new IllegalArgumentException("JSON body is required");try{return GSON.fromJson(s,JsonObject.class);}catch(JsonParseException e){throw new IllegalArgumentException("Invalid JSON");}}
    }
    private static long resourceId(String path){String[] p=path.split("/");if(p.length<4)return -1;try{return Long.parseLong(p[3]);}catch(NumberFormatException e){return -1;}}
    private static String esc(String s){return s==null?"":s.replace("\\","\\\\").replace("\"","\\\"").replace("\n"," ");}
    private static void send(HttpExchange ex,int status,String body)throws IOException{byte[] b=body.getBytes(StandardCharsets.UTF_8);ex.getResponseHeaders().set("Content-Type","application/json");ex.sendResponseHeaders(status,b.length);try(OutputStream os=ex.getResponseBody()){os.write(b);} }
}
