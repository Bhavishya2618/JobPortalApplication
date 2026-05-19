# Admin User Controller Implementation Guide

## Overview
This document provides a comprehensive guide to the Admin User Controller implementation for the JobPortal application. The admin controller allows administrators to manage user accounts by activating and deactivating both Job Seekers and Recruiters.

## Components Created

### 1. **AdminUserService** (`AdminUserService.java`)
A comprehensive service layer that handles all admin-related business logic.

**Key Methods:**
- `getAllActiveUsers()` - Get all active users (excludes admin users)
- `getAllInactiveUsers()` - Get all inactive users
- `getAllJobSeekers()` - Get all job seekers (active and inactive)
- `getAllActiveJobSeekers()` - Get active job seekers only
- `getAllInactiveJobSeekers()` - Get inactive job seekers only
- `getAllRecruiters()` - Get all recruiters (active and inactive)
- `getAllActiveRecruiters()` - Get active recruiters only
- `getAllInactiveRecruiters()` - Get inactive recruiters only
- `activateUser(userId)` - Activate a user account
- `deactivateUser(userId)` - Deactivate a user account
- `getJobSeekerProfile(userId)` - Get job seeker profile details
- `getRecruiterProfile(userId)` - Get recruiter profile details
- `getUserStatus(userId)` - Get comprehensive user status with profile information

**Inner Class:**
- `UserStatusDTO` - Data Transfer Object containing user and profile information

### 2. **AdminUserController** (`AdminUserController.java`)
Controller that handles all admin endpoints for user management.

**Endpoints:**

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/admin/dashboard` | Admin dashboard with statistics |
| GET | `/admin/users` | View all users with filters |
| GET | `/admin/job-seekers` | View all job seekers with filters |
| GET | `/admin/recruiters` | View all recruiters with filters |
| GET | `/admin/user/{userId}` | View individual user details |
| POST | `/admin/job-seeker/{userId}/activate` | Activate a job seeker |
| POST | `/admin/job-seeker/{userId}/deactivate` | Deactivate a job seeker |
| POST | `/admin/recruiter/{userId}/activate` | Activate a recruiter |
| POST | `/admin/recruiter/{userId}/deactivate` | Deactivate a recruiter |
| GET | `/admin/user/{userId}/quick-activate` | Quick activate from list view |
| GET | `/admin/user/{userId}/quick-deactivate` | Quick deactivate from list view |
| GET | `/admin/search` | Search users by email |

### 3. **Updated Security Configuration** (`WebSecurityConfig.java`)
Enhanced security configuration to support admin-only access.

**Changes Made:**
- Added `/login` to public URLs to fix the existing configuration
- Added admin endpoint protection: `auth.requestMatchers("/admin/**").hasAuthority("Admin");`
- Only users with "Admin" authority can access `/admin/**` endpoints

### 4. **Updated CustomUserDetails** (`CustomUserDetails.java`)
Modified the `isEnabled()` method to respect user activation status.

**Change:**
- Changed `isEnabled()` to return `user.isActive()` instead of always returning `true`
- This ensures deactivated users cannot log in

### 5. **Updated UsersTypeRepository** (`UsersTypeRepository.java`)
Added a custom query method to find user types by name.

**New Method:**
- `findByUserTypeName(String userTypeName)` - Find user type by its name

### 6. **Thymeleaf Templates**
Created comprehensive admin UI templates:

- **admin-dashboard.html** - Admin dashboard with statistics and quick actions
- **admin-manage-users.html** - Manage all users with filters and bulk actions
- **admin-job-seekers.html** - Manage job seekers specifically
- **admin-recruiters.html** - Manage recruiters specifically
- **admin-user-details.html** - View detailed user information and manage status
- **admin-search-users.html** - Search users by email

## Setup Instructions

### Step 1: Database Setup (Optional - for testing purposes)

If you want to test with an admin account, insert the following into your database:

```sql
-- Add Admin user type if not exists
INSERT INTO users_type (user_type_id, user_type_name) VALUES (3, 'Admin');

-- Add admin user (password should be hashed with BCryptPasswordEncoder)
-- For testing, you can create a user with password 'admin123' hashed
INSERT INTO users (email, password, is_active, registration_date, user_type_id) 
VALUES ('admin@jobportal.com', '$2a$10$...', true, NOW(), 3);
-- Note: Replace the password hash with an actual BCrypt hash of your desired password
```

### Step 2: Compile the Application

```bash
mvn clean compile
```

### Step 3: Build and Run

```bash
mvn spring-boot:run
```

## Usage Guide

### Accessing the Admin Panel

1. **Login as Admin**
   - Navigate to `/login`
   - Enter admin credentials (email: admin@jobportal.com, password: your_admin_password)
   - You'll be redirected to `/dashboard/` after login

2. **Navigate to Admin Dashboard**
   - Go to `/admin/dashboard`
   - The sidebar provides easy navigation to all admin features

### Admin Dashboard Features

#### 1. **Dashboard Overview**
- View total users, active users, inactive users
- See counts for job seekers and recruiters
- Quick access to management pages

#### 2. **Manage All Users**
- Navigate to `/admin/users`
- Filter by: All, Active, Inactive
- View user email, type, registration date, and status
- Quick activate/deactivate buttons
- Click on email to view detailed user information

#### 3. **Manage Job Seekers**
- Navigate to `/admin/job-seekers`
- Filter by: All, Active, Inactive
- Specifically manage job seeker accounts
- Same activate/deactivate functionality

#### 4. **Manage Recruiters**
- Navigate to `/admin/recruiters`
- Filter by: All, Active, Inactive
- Specifically manage recruiter accounts
- Same activate/deactivate functionality

#### 5. **User Details Page**
- Access individual user details via `/admin/user/{userId}`
- View all profile information
- See activation status
- Activate/deactivate from detailed view

#### 6. **Search Users**
- Navigate to `/admin/search`
- Search by email address
- Quick access to user details from search results

## Key Features

### 1. **User Activation/Deactivation**
- **Deactivate**: When deactivated, users cannot log in (isEnabled() returns false)
- **Activate**: Reactivates user accounts for login
- Deactivated users are marked with a red "Inactive" badge

### 2. **Filtering**
- Filter users by status (Active/Inactive/All)
- Filter job seekers separately from recruiters
- Real-time filtering with button group selection

### 3. **User Protection**
- Admin users cannot deactivate other admin users
- Admin users are excluded from user lists
- Confirmation dialogs prevent accidental deactivations

### 4. **Search Functionality**
- Search users by email address
- Direct access to user details from search results
- Helpful for finding specific users

### 5. **Comprehensive User Information**
- Display email, user type, registration date, status
- Show profile information (name, location, company)
- View complete user details on dedicated page

## Security Considerations

1. **Role-Based Access Control**
   - Only users with "Admin" authority can access `/admin/**` endpoints
   - Managed by Spring Security configuration

2. **Account Deactivation**
   - Deactivated accounts cannot log in
   - Implements `isEnabled()` method in UserDetails

3. **Admin Protection**
   - Admin users cannot be managed through this interface
   - Prevents accidental admin account lockout

4. **Confirmation Dialogs**
   - Deactivation requires confirmation to prevent accidents

## Data Model

### User Flow
```
Users (Main Entity)
  ├── userId (Primary Key)
  ├── email (Unique)
  ├── password (Hashed)
  ├── isActive (Boolean) ← Key for activation/deactivation
  ├── registrationDate
  └── userTypeId (Foreign Key to UsersType)
      ├── Recruiter
      ├── Job Seeker
      └── Admin

Profile Entities
  ├── JobSeekerProfile (OneToOne with Users)
  │   ├── firstName, lastName
  │   ├── city, state, country
  │   └── Other profile fields
  └── RecruiterProfile (OneToOne with Users)
      ├── firstName, lastName
      ├── company
      └── Other profile fields
```

## Testing the Admin Controller

### Test Scenario 1: Activate a Job Seeker
1. Go to `/admin/job-seekers?filter=inactive`
2. Find an inactive job seeker
3. Click the "Activate" button
4. Verify the user status changes to "Active"
5. User should now be able to log in

### Test Scenario 2: Deactivate a Recruiter
1. Go to `/admin/recruiters?filter=active`
2. Find an active recruiter
3. Click the "Deactivate" button
4. Confirm the action
5. Verify the user status changes to "Inactive"
6. User should not be able to log in

### Test Scenario 3: Search for a User
1. Go to `/admin/search`
2. Enter a user's email address
3. Click "Search"
4. View the user's detailed information
5. Activate/deactivate from the search results

## Troubleshooting

### Issue: Cannot access admin panel
**Solution:** Ensure your user account has the "Admin" user type. Check the database to verify the user_type_id is set to the Admin type ID.

### Issue: Deactivated user can still log in
**Solution:** Ensure the CustomUserDetails `isEnabled()` method returns `user.isActive()`. Clear browser cache and restart the application.

### Issue: Admin users visible in user lists
**Solution:** Verify that the AdminUserService filters out admin users using `isAdminUser()` method.

## Future Enhancements

1. **Bulk Actions** - Activate/deactivate multiple users at once
2. **User Reports** - Generate reports on user activity
3. **Email Notifications** - Send notification emails when users are deactivated
4. **Audit Logging** - Track all admin actions
5. **Advanced Filtering** - Filter by registration date, location, company, etc.
6. **User Activity Tracking** - View last login date and activity
7. **Reason for Deactivation** - Track why users were deactivated
8. **Temporary Deactivation** - Schedule auto-reactivation

## Database Schema Changes (Optional)

If you want to track additional information:

```sql
-- Add columns to track admin actions (optional)
ALTER TABLE users ADD COLUMN last_login TIMESTAMP;
ALTER TABLE users ADD COLUMN deactivation_reason VARCHAR(255);
ALTER TABLE users ADD COLUMN deactivation_date TIMESTAMP;
ALTER TABLE users ADD COLUMN admin_notes TEXT;

-- Create admin action log table (optional)
CREATE TABLE admin_action_log (
    id INT PRIMARY KEY AUTO_INCREMENT,
    admin_id INT,
    user_id INT,
    action VARCHAR(50),
    reason TEXT,
    action_date TIMESTAMP,
    FOREIGN KEY (admin_id) REFERENCES users(user_id),
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);
```

## Files Modified/Created

### New Files:
1. `src/main/java/com/project/jobportal/services/AdminUserService.java`
2. `src/main/java/com/project/jobportal/controller/AdminUserController.java`
3. `src/main/resources/templates/admin-dashboard.html`
4. `src/main/resources/templates/admin-manage-users.html`
5. `src/main/resources/templates/admin-job-seekers.html`
6. `src/main/resources/templates/admin-recruiters.html`
7. `src/main/resources/templates/admin-user-details.html`
8. `src/main/resources/templates/admin-search-users.html`

### Modified Files:
1. `src/main/java/com/project/jobportal/config/WebSecurityConfig.java`
2. `src/main/java/com/project/jobportal/utils/CustomUserDetails.java`
3. `src/main/java/com/project/jobportal/repository/UsersTypeRepository.java`

## Support

For any questions or issues with the admin controller implementation, refer to this documentation or contact the development team.
