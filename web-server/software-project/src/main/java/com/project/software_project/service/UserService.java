package com.project.software_project.service;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import com.project.software_project.dtos.SignupRequest;
import com.project.software_project.entities.User;
import com.project.software_project.entities.User_info;
import com.project.software_project.repositories.UserInfoRepository;
import com.project.software_project.repositories.UserRepository;
import com.project.software_project.security.AuthService;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class UserService {

    @Autowired
    private final UserInfoRepository userInfoRepo;

    @Autowired
    private final UserRepository userRepo;

    @Autowired
    private final AuthService authService;

    public boolean verifyLogin(String email, String password) {
        User_info user_info = getUserByEmail(email);

        if (user_info  == null) return false; //Check user exists

        User u = getUserById(user_info.getUser_id());

        boolean correctPassword = authService.verifyPassword(password, u.getPassword());
        System.out.println(correctPassword);
        if(correctPassword) {
            return true;
        }

        //Auth method 

        return true;
    }

    public User_info getUserByEmail(@PathVariable String email) {
        User_info u = userInfoRepo.findByEmail(email);

        return u;
    }

    public User getUserById(@PathVariable Long id) {
        User u = userRepo.findById(id).orElse(null);

        return u;
    }

    @Transactional
    public ResponseEntity<?> signup(@RequestBody SignupRequest request, HttpServletResponse response) {
        System.out.println(request.getEmail() + " " + request.getPassword());
        String email = request.getEmail();
        String firstName = request.getFirstName();
        String lastName = request.getLastName();
        String phoneNumber = request.getPhoneNumber();
        String password = request.getPassword();

        if(password == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid signup details");

        User u = new User();
        User_info u_info = new User_info();
        
        String hashedPassword = authService.hashPassword(password);
        
        u.setPassword(hashedPassword);
        
        System.out.println(u);

        u_info.setEmail(email);
        u_info.setFirstName(firstName);
        u_info.setLastName(lastName);
        u_info.setPhoneNumber(phoneNumber);

        try {
            u.setUserInfo(u_info);
            u_info.setUser(u);
            userRepo.save(u);
            // u_info.setUser_id(saved_user.getUser_id());
            // userInfoRepo.save(u_info);
            // System.out.println("Saved users");
            return ResponseEntity.ok("Signed Up");

        } catch (Error e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid signup details");
        }
               
    }
}
