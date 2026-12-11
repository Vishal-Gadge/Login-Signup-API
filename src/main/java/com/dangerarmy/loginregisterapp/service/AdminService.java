package com.dangerarmy.loginregisterapp.service;


import com.dangerarmy.loginregisterapp.dto.AddNewAdmin;
import com.dangerarmy.loginregisterapp.exception.InvalidEmailException;
import com.dangerarmy.loginregisterapp.exception.InvalidException;
import com.dangerarmy.loginregisterapp.model.UserModel;
import com.dangerarmy.loginregisterapp.model.UserRoles;
import com.dangerarmy.loginregisterapp.repo.UserRepo;
import com.dangerarmy.loginregisterapp.repo.UserRolesRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {

    private final UserRepo userRepo;
    private final UserRolesRepo userRolesRepo;
    private final EmailService emailService;


    public void addAdmin(AddNewAdmin admin){

        if(admin.getEmail().isEmpty()){
            throw new InvalidEmailException("Email is Empty");
        }

        String email = admin.getEmail().trim().toLowerCase();
        emailService.isValidEmail(email);

        Optional<UserModel> user = userRepo.findByEmail(email);

        if(user.isEmpty()){
            throw new UsernameNotFoundException("User not present");
        }

        //if already admin
        List<String> roles = userRolesRepo.getRoles(user.get().getId());
        for(String role : roles){
            if(role.equals("ADMIN")){
                throw new InvalidException("User is already Admin");
            }
        }

        UserRoles newAdmin = new UserRoles();
        newAdmin.setUserModel(user.get());
        newAdmin.setRoles("ADMIN");
        userRolesRepo.save(newAdmin);
        log.info("{} was promoted as admin",emailService.maskEmail(email));
    }
}
