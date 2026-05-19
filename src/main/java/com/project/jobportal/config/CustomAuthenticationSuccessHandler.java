package com.project.jobportal.config;

import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
       UserDetails userDetails = (UserDetails) authentication.getPrincipal();
       String username = userDetails.getUsername();
        System.out.println("The Username " + username + "is logged in.");
        boolean hasJobSeekerRole = authentication.getAuthorities().stream().anyMatch(role-> role.getAuthority().equals("Job Seeker"));
        boolean hasRecruiterRole = authentication.getAuthorities().stream().anyMatch(role -> role.getAuthority().equals("Recruiter"));
        boolean hasAdminRole = authentication.getAuthorities().stream().anyMatch(role -> role.getAuthority().equals("Admin"));

        if (hasAdminRole) {
            response.sendRedirect("/admin/dashboard");
        } else if (hasJobSeekerRole || hasRecruiterRole) {
            response.sendRedirect("/dashboard/");
        } else {
            response.sendRedirect("/");
        }
    }
}
