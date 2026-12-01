package com.springsecur.springsecur.Serivce;

import com.springsecur.springsecur.Model.Users;
import com.springsecur.springsecur.Repositry.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserSerivce {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private AuthenticationManager authMager;

    @Autowired
    private JwtService jwtService;

    private  BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(10);

    public Users register(Users user) {
        user.setPassword(encoder.encode(user.getPassword()));
        return userRepo.save(user);
    }

    public String verify(Users user) {
        Authentication authentication = authMager.authenticate(
                new UsernamePasswordAuthenticationToken(user.getUsername(),user.getPassword())
        );
        try {
            if(authentication.isAuthenticated())
                return jwtService.genrateToken(user.getUsername());
        }
        catch (BadCredentialsException e){
            return "Failed";
        }
        return  "failed";
    }
}
