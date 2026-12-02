package com.springsecur.springsecur.Configuartions;

import com.springsecur.springsecur.Serivce.JwtService;
import com.springsecur.springsecur.Serivce.MyUserDetailsSerivce;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

//the main thing is validate the token
//then create the authicated object and pass to the next Filter
@Component
//to behuave like a fileer , extands the Filter
public class JwtFilter extends OncePerRequestFilter {

    @Autowired
    private JwtService jwtService;

    @Autowired
    ApplicationContext context;

    //behind the scens everything is servelt it gives two objects
    //request,response
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
       //we recive berarer {token} in request then,
        // take that token validate it, it sends this in header
        String authHeader = request.getHeader("Authorization");
        String token = null;
        String username = null;

        //if authheader not null and do we have a bearer token,then get the token
        if(authHeader != null && authHeader.startsWith("Bearer")){
            token = authHeader.substring(7);
            //token is encoded , then we need to decode to get username i do it in the serivce
            username = jwtService.extractUsername(token);
        }
        //now you got token , username
        //check if the objects are already authicated
        if(username !=null && SecurityContextHolder.getContext().getAuthentication() == null){
            //token should be valid and username is mentioned here is  part of database
            UserDetails userDetails =  context.getBean(MyUserDetailsSerivce.class).loadUserByUsername(username);
            if(jwtService.validateToken(token , userDetails)){
                //we need to pass authicattions after validtion to the usernamePasswordAuthicationFilter
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(userDetails ,null, userDetails.getAuthorities());
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request)); // now authToken also have info about the Request Object
                //after that,authToken is Ready set it into the Context
                //set the Authication
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }
        //now fikter is Ready , then go to the another filter
        filterChain.doFilter(request,response);
    }
}
