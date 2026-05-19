package com.project.jobportal.services;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.project.jobportal.entity.JobSeekerProfile;
import com.project.jobportal.entity.RecruiterProfile;
import com.project.jobportal.entity.Users;
import com.project.jobportal.entity.UsersType;
import com.project.jobportal.repository.JobSeekerProfileRepository;
import com.project.jobportal.repository.RecruiterProfileRepository;
import com.project.jobportal.repository.UsersRepository;
import com.project.jobportal.repository.UsersTypeRepository;

@Service
public class AdminUserService {

    private final UsersRepository usersRepository;
    private final UsersTypeRepository usersTypeRepository;
    private final JobSeekerProfileRepository jobSeekerProfileRepository;
    private final RecruiterProfileRepository recruiterProfileRepository;

    @Autowired
    public AdminUserService(UsersRepository usersRepository,
                           UsersTypeRepository usersTypeRepository,
                           JobSeekerProfileRepository jobSeekerProfileRepository,
                           RecruiterProfileRepository recruiterProfileRepository) {
        this.usersRepository = usersRepository;
        this.usersTypeRepository = usersTypeRepository;
        this.jobSeekerProfileRepository = jobSeekerProfileRepository;
        this.recruiterProfileRepository = recruiterProfileRepository;
    }

    /**
     * Get all active users (both Job Seekers and Recruiters)
     */
    public List<Users> getAllActiveUsers() {
        return usersRepository.findAll()
                .stream()
                .filter(user -> user.isActive() && !isAdminUser(user))
                .collect(Collectors.toList());
    }

    /**
     * Get all inactive users (both Job Seekers and Recruiters)
     */
    public List<Users> getAllInactiveUsers() {
        return usersRepository.findAll()
                .stream()
                .filter(user -> !user.isActive() && !isAdminUser(user))
                .collect(Collectors.toList());
    }

    /**
     * Get all Job Seekers (active and inactive)
     */
    public List<Users> getAllJobSeekers() {
        UsersType jobSeekerType = usersTypeRepository.findByUserTypeName("Job Seeker");
        if (jobSeekerType != null) {
                return usersRepository.findAll()
                    .stream()
                    .filter(user -> user.getUserTypeId() != null
                        && user.getUserTypeId().getUserTypeId() == jobSeekerType.getUserTypeId()
                        && !isAdminUser(user))
                    .collect(Collectors.toList());
        }
        return List.of();
    }

    /**
     * Get all active Job Seekers
     */
    public List<Users> getAllActiveJobSeekers() {
        UsersType jobSeekerType = usersTypeRepository.findByUserTypeName("Job Seeker");
        if (jobSeekerType != null) {
                return usersRepository.findAll()
                    .stream()
                    .filter(user -> user.getUserTypeId() != null
                        && user.getUserTypeId().getUserTypeId() == jobSeekerType.getUserTypeId()
                        && user.isActive() && !isAdminUser(user))
                    .collect(Collectors.toList());
        }
        return List.of();
    }

    /**
     * Get all inactive Job Seekers
     */
    public List<Users> getAllInactiveJobSeekers() {
        UsersType jobSeekerType = usersTypeRepository.findByUserTypeName("Job Seeker");
        if (jobSeekerType != null) {
                return usersRepository.findAll()
                    .stream()
                    .filter(user -> user.getUserTypeId() != null
                        && user.getUserTypeId().getUserTypeId() == jobSeekerType.getUserTypeId()
                        && !user.isActive() && !isAdminUser(user))
                    .collect(Collectors.toList());
        }
        return List.of();
    }

    /**
     * Get all Recruiters (active and inactive)
     */
    public List<Users> getAllRecruiters() {
        UsersType recruiterType = usersTypeRepository.findByUserTypeName("Recruiter");
        if (recruiterType != null) {
                return usersRepository.findAll()
                    .stream()
                    .filter(user -> user.getUserTypeId() != null
                        && user.getUserTypeId().getUserTypeId() == recruiterType.getUserTypeId()
                        && !isAdminUser(user))
                    .collect(Collectors.toList());
        }
        return List.of();
    }

    /**
     * Get all active Recruiters
     */
    public List<Users> getAllActiveRecruiters() {
        UsersType recruiterType = usersTypeRepository.findByUserTypeName("Recruiter");
        if (recruiterType != null) {
                return usersRepository.findAll()
                    .stream()
                    .filter(user -> user.getUserTypeId() != null
                        && user.getUserTypeId().getUserTypeId() == recruiterType.getUserTypeId()
                        && user.isActive() && !isAdminUser(user))
                    .collect(Collectors.toList());
        }
        return List.of();
    }

    /**
     * Get all inactive Recruiters
     */
    public List<Users> getAllInactiveRecruiters() {
        UsersType recruiterType = usersTypeRepository.findByUserTypeName("Recruiter");
        if (recruiterType != null) {
                return usersRepository.findAll()
                    .stream()
                    .filter(user -> user.getUserTypeId() != null
                        && user.getUserTypeId().getUserTypeId() == recruiterType.getUserTypeId()
                        && !user.isActive() && !isAdminUser(user))
                    .collect(Collectors.toList());
        }
        return List.of();
    }

    /**
     * Activate a user (Job Seeker or Recruiter)
     */
    public boolean activateUser(int userId) {
        Optional<Users> userOptional = usersRepository.findById(userId);
        if (userOptional.isPresent()) {
            Users user = userOptional.get();
            if (!isAdminUser(user)) {
                user.setActive(true);
                usersRepository.save(user);
                return true;
            }
        }
        return false;
    }

    /**
     * Deactivate a user (Job Seeker or Recruiter)
     */
    public boolean deactivateUser(int userId) {
        Optional<Users> userOptional = usersRepository.findById(userId);
        if (userOptional.isPresent()) {
            Users user = userOptional.get();
            if (!isAdminUser(user)) {
                user.setActive(false);
                usersRepository.save(user);
                return true;
            }
        }
        return false;
    }

    /**
     * Get Job Seeker profile details
     */
    public JobSeekerProfile getJobSeekerProfile(int userId) {
        return jobSeekerProfileRepository.findById(userId).orElse(null);
    }

    /**
     * Get Recruiter profile details
     */
    public RecruiterProfile getRecruiterProfile(int userId) {
        return recruiterProfileRepository.findById(userId).orElse(null);
    }

    /**
     * Get user by ID
     */
    public Optional<Users> getUserById(int userId) {
        return usersRepository.findById(userId);
    }

    /**
     * Get user by email
     */
    public Optional<Users> getUserByEmail(String email) {
        return usersRepository.findByEmail(email);
    }

    /**
     * Map a Users entity to a DTO that includes display name
     */
    public UserStatusDTO mapToUserStatusDTO(Users user) {
        if (user == null) {
            return null;
        }

        UserStatusDTO dto = new UserStatusDTO();
        dto.setUserId(user.getUserId());
        dto.setEmail(user.getEmail());
        dto.setUserType(user.getUserTypeId() != null ? user.getUserTypeId().getUserTypeName() : "Unknown");
        dto.setActive(user.isActive());
        dto.setRegistrationDate(user.getRegistrationDate());

        if ("Job Seeker".equals(dto.getUserType())) {
            JobSeekerProfile profile = getJobSeekerProfile(user.getUserId());
            if (profile != null) {
                dto.setFirstName(profile.getFirstName());
                dto.setLastName(profile.getLastName());
            }
        } else if ("Recruiter".equals(dto.getUserType())) {
            RecruiterProfile profile = getRecruiterProfile(user.getUserId());
            if (profile != null) {
                dto.setFirstName(profile.getFirstName());
                dto.setLastName(profile.getLastName());
            }
        }

        return dto;
    }

    public List<UserStatusDTO> mapToUserStatusList(List<Users> users) {
        return users.stream()
                .map(this::mapToUserStatusDTO)
                .collect(Collectors.toList());
    }

    /**
     * Check if user is admin
     */
    private boolean isAdminUser(Users user) {
        UsersType adminType = usersTypeRepository.findByUserTypeName("Admin");
        return adminType != null && 
               user.getUserTypeId() != null && 
               user.getUserTypeId().getUserTypeId() == adminType.getUserTypeId();
    }

    /**
     * Get user status along with profile information
     */
    public UserStatusDTO getUserStatus(int userId) {
        Optional<Users> userOptional = usersRepository.findById(userId);
        if (userOptional.isPresent()) {
            Users user = userOptional.get();
            String userType = user.getUserTypeId() != null ? user.getUserTypeId().getUserTypeName() : "Unknown";
            
            UserStatusDTO dto = new UserStatusDTO();
            dto.setUserId(user.getUserId());
            dto.setEmail(user.getEmail());
            dto.setUserType(userType);
            dto.setActive(user.isActive());
            dto.setRegistrationDate(user.getRegistrationDate());
            
            if ("Job Seeker".equals(userType)) {
                JobSeekerProfile profile = getJobSeekerProfile(userId);
                if (profile != null) {
                    dto.setFirstName(profile.getFirstName());
                    dto.setLastName(profile.getLastName());
                    dto.setCity(profile.getCity());
                    dto.setState(profile.getState());
                    dto.setCountry(profile.getCountry());
                }
            } else if ("Recruiter".equals(userType)) {
                RecruiterProfile profile = getRecruiterProfile(userId);
                if (profile != null) {
                    dto.setFirstName(profile.getFirstName());
                    dto.setLastName(profile.getLastName());
                    dto.setCity(profile.getCity());
                    dto.setState(profile.getState());
                    dto.setCountry(profile.getCountry());
                    dto.setCompanyName(profile.getCompany());
                }
            }
            
            return dto;
        }
        return null;
    }

    /**
     * DTO class for user status information
     */
    public static class UserStatusDTO {
        private int userId;
        private String email;
        private String userType;
        private boolean isActive;
        private java.util.Date registrationDate;
        private String firstName;
        private String lastName;
        private String city;
        private String state;
        private String country;
        private String companyName;

        // Getters and Setters
        public int getUserId() {
            return userId;
        }

        public void setUserId(int userId) {
            this.userId = userId;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getUserType() {
            return userType;
        }

        public void setUserType(String userType) {
            this.userType = userType;
        }

        public boolean isActive() {
            return isActive;
        }

        public void setActive(boolean active) {
            isActive = active;
        }

        public java.util.Date getRegistrationDate() {
            return registrationDate;
        }

        public void setRegistrationDate(java.util.Date registrationDate) {
            this.registrationDate = registrationDate;
        }

        public String getFirstName() {
            return firstName;
        }

        public void setFirstName(String firstName) {
            this.firstName = firstName;
        }

        public String getLastName() {
            return lastName;
        }

        public void setLastName(String lastName) {
            this.lastName = lastName;
        }

        public String getCity() {
            return city;
        }

        public void setCity(String city) {
            this.city = city;
        }

        public String getState() {
            return state;
        }

        public void setState(String state) {
            this.state = state;
        }

        public String getCountry() {
            return country;
        }

        public void setCountry(String country) {
            this.country = country;
        }

        public String getCompanyName() {
            return companyName;
        }

        public void setCompanyName(String companyName) {
            this.companyName = companyName;
        }

        public String getFullName() {
            if ((firstName == null || firstName.isBlank()) && (lastName == null || lastName.isBlank())) {
                return "";
            }
            if (firstName == null || firstName.isBlank()) {
                return lastName;
            }
            if (lastName == null || lastName.isBlank()) {
                return firstName;
            }
            return firstName + " " + lastName;
        }
    }
}
