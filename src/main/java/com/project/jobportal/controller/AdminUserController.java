package com.project.jobportal.controller;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.project.jobportal.entity.JobPostActivity;
import com.project.jobportal.entity.JobSeekerProfile;
import com.project.jobportal.entity.RecruiterProfile;
import com.project.jobportal.entity.Users;
import com.project.jobportal.services.AdminUserService;
import com.project.jobportal.services.JobPostActivityService;
import com.project.jobportal.services.JobPostDeleteService;

@Controller
@RequestMapping("/admin")
public class AdminUserController {

    private final AdminUserService adminUserService;
    private final JobPostActivityService jobPostActivityService;
    private final JobPostDeleteService jobPostDeleteService;

    @Autowired
    public AdminUserController(AdminUserService adminUserService,
                               JobPostActivityService jobPostActivityService,
                               JobPostDeleteService jobPostDeleteService) {
        this.adminUserService = adminUserService;
        this.jobPostActivityService = jobPostActivityService;
        this.jobPostDeleteService = jobPostDeleteService;
    }

    /**
     * Admin Dashboard - Overview of all users
     */
    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {
        long totalUsers = adminUserService.getAllActiveUsers().size() + adminUserService.getAllInactiveUsers().size();
        long activeUsers = adminUserService.getAllActiveUsers().size();
        long inactiveUsers = adminUserService.getAllInactiveUsers().size();
        long totalJobSeekers = adminUserService.getAllJobSeekers().size();
        long totalRecruiters = adminUserService.getAllRecruiters().size();

        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("activeUsers", activeUsers);
        model.addAttribute("inactiveUsers", inactiveUsers);
        model.addAttribute("totalJobSeekers", totalJobSeekers);
        model.addAttribute("totalRecruiters", totalRecruiters);

        return "admin-dashboard";
    }

    /**
     * View all users - both active and inactive
     */
    @GetMapping("/users")
    public String viewAllUsers(@RequestParam(value = "filter", defaultValue = "all") String filter, Model model) {
        List<Users> users;

        switch (filter) {
            case "active":
                users = adminUserService.getAllActiveUsers();
                model.addAttribute("filterLabel", "Active Users");
                break;
            case "inactive":
                users = adminUserService.getAllInactiveUsers();
                model.addAttribute("filterLabel", "Inactive Users");
                break;
            default:
                users = adminUserService.getAllActiveUsers();
                users.addAll(adminUserService.getAllInactiveUsers());
                model.addAttribute("filterLabel", "All Users");
        }

        model.addAttribute("users", adminUserService.mapToUserStatusList(users));
        model.addAttribute("currentFilter", filter);
        return "admin-all-users";
    }

    /**
     * View all Job Seekers
     */
    @GetMapping("/job-seekers")
    public String viewJobSeekers(@RequestParam(value = "filter", defaultValue = "all") String filter, Model model) {
        List<Users> jobSeekers;

        switch (filter) {
            case "active":
                jobSeekers = adminUserService.getAllActiveJobSeekers();
                model.addAttribute("filterLabel", "Active Job Seekers");
                break;
            case "inactive":
                jobSeekers = adminUserService.getAllInactiveJobSeekers();
                model.addAttribute("filterLabel", "Inactive Job Seekers");
                break;
            default:
                jobSeekers = adminUserService.getAllJobSeekers();
                model.addAttribute("filterLabel", "All Job Seekers");
        }

        // Fetch profiles for each job seeker
        model.addAttribute("jobSeekers", jobSeekers);
        model.addAttribute("currentFilter", filter);
        return "admin-job-seekers";
    }

    /**
     * View all Recruiters
     */
    @GetMapping("/recruiters")
    public String viewRecruiters(@RequestParam(value = "filter", defaultValue = "all") String filter, Model model) {
        List<Users> recruiters;

        switch (filter) {
            case "active":
                recruiters = adminUserService.getAllActiveRecruiters();
                model.addAttribute("filterLabel", "Active Recruiters");
                break;
            case "inactive":
                recruiters = adminUserService.getAllInactiveRecruiters();
                model.addAttribute("filterLabel", "Inactive Recruiters");
                break;
            default:
                recruiters = adminUserService.getAllRecruiters();
                model.addAttribute("filterLabel", "All Recruiters");
        }

        model.addAttribute("recruiters", recruiters);
        model.addAttribute("currentFilter", filter);
        return "admin-recruiters";
    }

    /**
     * View jobs posted by recruiters
     */
    @GetMapping("/recruiter-jobs")
    public String viewRecruiterJobs(Model model) {
        List<JobPostActivity> recruiterJobs = jobPostActivityService.getAll().stream()
                .filter(job -> job.getPostedById() != null
                        && job.getPostedById().getUserTypeId() != null
                        && "Recruiter".equalsIgnoreCase(job.getPostedById().getUserTypeId().getUserTypeName()))
                .collect(Collectors.toList());

        model.addAttribute("recruiterJobs", recruiterJobs);
        model.addAttribute("totalRecruiterJobs", recruiterJobs.size());
        return "admin-recruiter-jobs";
    }

    /**
     * Delete a recruiter job post
     */
    @GetMapping("/recruiter-jobs/delete/{id}")
    public String deleteRecruiterJob(@PathVariable int id, RedirectAttributes redirectAttributes) {
        jobPostDeleteService.deleteJobPost(id);
        redirectAttributes.addFlashAttribute("successMessage", "Job deleted successfully!");
        return "redirect:/admin/recruiter-jobs";
    }

    /**
     * View individual user details
     */
    @GetMapping("/user/{userId}")
    public String viewUserDetails(@PathVariable int userId, Model model) {
        AdminUserService.UserStatusDTO userStatus = adminUserService.getUserStatus(userId);

        if (userStatus == null) {
            return "error";
        }

        model.addAttribute("userStatus", userStatus);

        // Fetch profile based on user type
        if ("Job Seeker".equals(userStatus.getUserType())) {
            JobSeekerProfile profile = adminUserService.getJobSeekerProfile(userId);
            model.addAttribute("userProfile", profile);
        } else if ("Recruiter".equals(userStatus.getUserType())) {
            RecruiterProfile profile = adminUserService.getRecruiterProfile(userId);
            model.addAttribute("userProfile", profile);
        }

        return "admin-user-details";
    }

    /**
     * Activate a Job Seeker
     */
    @PostMapping("/job-seeker/{userId}/activate")
    public String activateJobSeeker(@PathVariable int userId, RedirectAttributes redirectAttributes) {
        boolean success = adminUserService.activateUser(userId);

        if (success) {
            redirectAttributes.addFlashAttribute("successMessage", "Job Seeker activated successfully!");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to activate Job Seeker!");
        }

        return "redirect:/admin/user/" + userId;
    }

    /**
     * Deactivate a Job Seeker
     */
    @PostMapping("/job-seeker/{userId}/deactivate")
    public String deactivateJobSeeker(@PathVariable int userId, RedirectAttributes redirectAttributes) {
        boolean success = adminUserService.deactivateUser(userId);

        if (success) {
            redirectAttributes.addFlashAttribute("successMessage", "Job Seeker deactivated successfully!");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to deactivate Job Seeker!");
        }

        return "redirect:/admin/user/" + userId;
    }

    /**
     * Activate a Recruiter
     */
    @PostMapping("/recruiter/{userId}/activate")
    public String activateRecruiter(@PathVariable int userId, RedirectAttributes redirectAttributes) {
        boolean success = adminUserService.activateUser(userId);

        if (success) {
            redirectAttributes.addFlashAttribute("successMessage", "Recruiter activated successfully!");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to activate Recruiter!");
        }

        return "redirect:/admin/user/" + userId;
    }

    /**
     * Deactivate a Recruiter
     */
    @PostMapping("/recruiter/{userId}/deactivate")
    public String deactivateRecruiter(@PathVariable int userId, RedirectAttributes redirectAttributes) {
        boolean success = adminUserService.deactivateUser(userId);

        if (success) {
            redirectAttributes.addFlashAttribute("successMessage", "Recruiter deactivated successfully!");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to deactivate Recruiter!");
        }

        return "redirect:/admin/user/" + userId;
    }

    /**
     * Quick activate action from users list
     */
    @GetMapping("/user/{userId}/quick-activate")
    public String quickActivateUser(@PathVariable int userId,
                                    @RequestParam(value = "view", defaultValue = "users") String view,
                                    RedirectAttributes redirectAttributes) {
        boolean success = adminUserService.activateUser(userId);

        if (success) {
            redirectAttributes.addFlashAttribute("successMessage", "User activated successfully!");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to activate user!");
        }

        // Redirect back to appropriate view
        if ("job-seekers".equals(view)) {
            return "redirect:/admin/job-seekers";
        } else if ("recruiters".equals(view)) {
            return "redirect:/admin/recruiters";
        }
        return "redirect:/admin/users";
    }

    /**
     * Quick deactivate action from users list
     */
    @GetMapping("/user/{userId}/quick-deactivate")
    public String quickDeactivateUser(@PathVariable int userId,
                                      @RequestParam(value = "view", defaultValue = "users") String view,
                                      RedirectAttributes redirectAttributes) {
        boolean success = adminUserService.deactivateUser(userId);

        if (success) {
            redirectAttributes.addFlashAttribute("successMessage", "User deactivated successfully!");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to deactivate user!");
        }

        // Redirect back to appropriate view
        if ("job-seekers".equals(view)) {
            return "redirect:/admin/job-seekers";
        } else if ("recruiters".equals(view)) {
            return "redirect:/admin/recruiters";
        }
        return "redirect:/admin/users";
    }

    /**
     * Search users by email or name
     */
    @GetMapping("/search")
    public String searchUsers(@RequestParam(value = "query", defaultValue = "") String query, Model model) {
        List<Users> searchResults;

        if (query != null && !query.isEmpty()) {
            Optional<Users> userByEmail = adminUserService.getUserByEmail(query);
            if (userByEmail.isPresent()) {
                searchResults = List.of(userByEmail.get());
            } else {
                searchResults = List.of();
            }
            model.addAttribute("searchQuery", query);
        } else {
            searchResults = List.of();
        }

        model.addAttribute("searchResults", searchResults);
        return "admin-search-users";
    }
}
