package com.pawcare.security;

import com.pawcare.dao.UserDAO;
import com.pawcare.model.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.sql.SQLException;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserDAO users=new UserDAO();
    private final BCryptPasswordEncoder encoder=new BCryptPasswordEncoder();

    @PostMapping("/register")
    public Map<String,Object> register(@RequestBody Map<String,Object> body,HttpSession session) {
        String name=required(body,"name"),email=required(body,"email").toLowerCase(),password=required(body,"password");
        if(password.length()<8) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Password must be at least 8 characters");
        try {
            if(users.findByEmail(email).isPresent()) throw new ResponseStatusException(HttpStatus.CONFLICT,"Email is already registered");
            User user=users.create(name,email,encoder.encode(password));
            session.setAttribute("USER",user);
            return Map.of("user",user);
        } catch(SQLException e){throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"Registration failed");}
    }

    @PostMapping("/login")
    public Map<String,Object> login(@RequestBody Map<String,Object> body,HttpSession session) {
        String email=required(body,"email").toLowerCase(),password=required(body,"password");
        try {
            String hash=users.passwordHash(email);
            if(hash==null||!encoder.matches(password,hash)) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid email or password");
            User user=users.findByEmail(email).orElseThrow();
            session.setAttribute("USER",user);
            return Map.of("user",user);
        } catch(SQLException e){throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"Login failed");}
    }
    @PostMapping("/logout")
    public Map<String,Object> logout(HttpSession session){session.invalidate();return Map.of("ok",true);}
    @GetMapping("/me")
    public Object me(HttpSession session){Object u=session.getAttribute("USER");if(u==null)throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Authentication required");return u;}

    private String required(Map<String,Object> body,String key){
        Object v=body.get(key);if(v==null||v.toString().isBlank())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,key+" is required");return v.toString().trim();
    }
}
