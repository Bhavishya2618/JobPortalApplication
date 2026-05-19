# Admin Controller Quick Reference

## Endpoint Summary

### Admin Dashboard & Management

#### 1. Dashboard
- **URL**: `/admin/dashboard`
- **Method**: GET
- **Description**: Admin dashboard with user statistics
- **Response**: HTML template with dashboard overview
- **Requires**: Admin authentication

#### 2. View All Users
- **URL**: `/admin/users`
- **Method**: GET
- **Query Parameters**:
  - `filter` (optional): "all" (default), "active", "inactive"
- **Description**: View all users with filtering options
- **Response**: HTML template with user table
- **Requires**: Admin authentication

#### 3. View Job Seekers
- **URL**: `/admin/job-seekers`
- **Method**: GET
- **Query Parameters**:
  - `filter` (optional): "all" (default), "active", "inactive"
- **Description**: View all job seekers with filtering
- **Response**: HTML template with job seeker table
- **Requires**: Admin authentication

#### 4. View Recruiters
- **URL**: `/admin/recruiters`
- **Method**: GET
- **Query Parameters**:
  - `filter` (optional): "all" (default), "active", "inactive"
- **Description**: View all recruiters with filtering
- **Response**: HTML template with recruiter table
- **Requires**: Admin authentication

### User Management

#### 5. View User Details
- **URL**: `/admin/user/{userId}`
- **Method**: GET
- **Path Parameters**:
  - `userId` (required): Integer ID of the user
- **Description**: View detailed information about a specific user
- **Response**: HTML template with user details and profile info
- **Requires**: Admin authentication

#### 6. Activate Job Seeker
- **URL**: `/admin/job-seeker/{userId}/activate`
- **Method**: POST
- **Path Parameters**:
  - `userId` (required): Integer ID of the job seeker
- **Description**: Activate a job seeker account
- **Response**: Redirect to user details page with success message
- **Requires**: Admin authentication

#### 7. Deactivate Job Seeker
- **URL**: `/admin/job-seeker/{userId}/deactivate`
- **Method**: POST
- **Path Parameters**:
  - `userId` (required): Integer ID of the job seeker
- **Description**: Deactivate a job seeker account
- **Response**: Redirect to user details page with success message
- **Requires**: Admin authentication

#### 8. Activate Recruiter
- **URL**: `/admin/recruiter/{userId}/activate`
- **Method**: POST
- **Path Parameters**:
  - `userId` (required): Integer ID of the recruiter
- **Description**: Activate a recruiter account
- **Response**: Redirect to user details page with success message
- **Requires**: Admin authentication

#### 9. Deactivate Recruiter
- **URL**: `/admin/recruiter/{userId}/deactivate`
- **Method**: POST
- **Path Parameters**:
  - `userId` (required): Integer ID of the recruiter
- **Description**: Deactivate a recruiter account
- **Response**: Redirect to user details page with success message
- **Requires**: Admin authentication

### Quick Actions

#### 10. Quick Activate User
- **URL**: `/admin/user/{userId}/quick-activate`
- **Method**: GET
- **Path Parameters**:
  - `userId` (required): Integer ID of the user
- **Query Parameters**:
  - `view` (optional): "users" (default), "job-seekers", "recruiters"
- **Description**: Quick activate user from list view
- **Response**: Redirect to appropriate list page
- **Requires**: Admin authentication

#### 11. Quick Deactivate User
- **URL**: `/admin/user/{userId}/quick-deactivate`
- **Method**: GET
- **Path Parameters**:
  - `userId` (required): Integer ID of the user
- **Query Parameters**:
  - `view` (optional): "users" (default), "job-seekers", "recruiters"
- **Description**: Quick deactivate user from list view
- **Response**: Redirect to appropriate list page
- **Requires**: Admin authentication

### Search

#### 12. Search Users
- **URL**: `/admin/search`
- **Method**: GET
- **Query Parameters**:
  - `query` (optional): Email address to search
- **Description**: Search users by email address
- **Response**: HTML template with search results
- **Requires**: Admin authentication

## Service Methods Reference

### AdminUserService

```java
// Get users
List<Users> getAllActiveUsers()
List<Users> getAllInactiveUsers()
List<Users> getAllJobSeekers()
List<Users> getAllActiveJobSeekers()
List<Users> getAllInactiveJobSeekers()
List<Users> getAllRecruiters()
List<Users> getAllActiveRecruiters()
List<Users> getAllInactiveRecruiters()

// User operations
boolean activateUser(int userId)
boolean deactivateUser(int userId)

// Get profiles
JobSeekerProfile getJobSeekerProfile(int userId)
RecruiterProfile getRecruiterProfile(int userId)

// Get user info
Optional<Users> getUserById(int userId)
Optional<Users> getUserByEmail(String email)
UserStatusDTO getUserStatus(int userId)
```

## Example Usage

### Activate a User via Service
```java
@Autowired
private AdminUserService adminUserService;

public void activateUserExample() {
    int userId = 5;
    boolean success = adminUserService.activateUser(userId);
    if (success) {
        System.out.println("User activated successfully");
    } else {
        System.out.println("Failed to activate user");
    }
}
```

### Get User Status
```java
AdminUserService.UserStatusDTO userStatus = adminUserService.getUserStatus(5);
System.out.println("Email: " + userStatus.getEmail());
System.out.println("Type: " + userStatus.getUserType());
System.out.println("Active: " + userStatus.isActive());
```

### Get All Active Job Seekers
```java
List<Users> activeJobSeekers = adminUserService.getAllActiveJobSeekers();
for (Users user : activeJobSeekers) {
    System.out.println(user.getEmail() + " - " + user.getUserTypeId().getUserTypeName());
}
```

## HTTP Request Examples

### Using curl

```bash
# View dashboard
curl -u admin@jobportal.com:password http://localhost:8080/admin/dashboard

# View all users
curl -u admin@jobportal.com:password http://localhost:8080/admin/users?filter=active

# View user details
curl -u admin@jobportal.com:password http://localhost:8080/admin/user/5

# Activate a job seeker
curl -X POST -u admin@jobportal.com:password http://localhost:8080/admin/job-seeker/5/activate

# Deactivate a recruiter
curl -X POST -u admin@jobportal.com:password http://localhost:8080/admin/recruiter/3/deactivate

# Search user
curl -u admin@jobportal.com:password "http://localhost:8080/admin/search?query=john@example.com"
```

## Response Codes

- **200 OK**: Request successful
- **302 Found**: Redirect (successful action)
- **403 Forbidden**: Admin authentication required
- **404 Not Found**: User not found
- **500 Internal Server Error**: Server error

## Error Handling

### Deactivation Failure
```
Failed to deactivate user!
// Possible reasons:
// 1. User doesn't exist (userId invalid)
// 2. User is an admin (protected)
```

### Activation Failure
```
Failed to activate user!
// Possible reasons:
// 1. User doesn't exist (userId invalid)
// 2. User is an admin (protected)
```

## Important Notes

1. **Admin-Only Access**: All `/admin/**` endpoints require Admin authority
2. **Protected Admin Accounts**: Admin users cannot be activated/deactivated
3. **Account Lockout**: Deactivated users cannot log in
4. **Confirmation Required**: Deactivation requires confirmation in UI
5. **Email Search**: Search is case-insensitive and matches exact email
6. **Profile Information**: Profile data is fetched dynamically based on user type

## Filter Options

### Status Filter
- `all` (default): Shows all users
- `active`: Shows only active users
- `inactive`: Shows only inactive users

### View Parameter (Quick Actions)
- `users` (default): Return to all users list
- `job-seekers`: Return to job seekers list
- `recruiters`: Return to recruiters list

## UI Features

- **Status Badges**: Green for active, red for inactive
- **Quick Actions**: Activate/deactivate buttons on list pages
- **Detailed View**: Click email to view full user details
- **Filtering**: Button groups for easy status filtering
- **Search**: Email-based search with instant results
- **Confirmation Dialogs**: Prevent accidental deactivations
- **Success/Error Messages**: Flash messages for user feedback

## Testing Checklist

- [ ] Admin can access `/admin/dashboard`
- [ ] Admin can view all users
- [ ] Admin can view job seekers only
- [ ] Admin can view recruiters only
- [ ] Admin can activate an inactive user
- [ ] Admin can deactivate an active user
- [ ] Deactivated user cannot log in
- [ ] Deactivated user cannot see deactivated notice when logged in
- [ ] Admin users appear in list (or are filtered out)
- [ ] Search functionality works correctly
- [ ] Filters work correctly (all/active/inactive)
- [ ] Quick actions redirect correctly
- [ ] User details page displays all information
- [ ] Non-admin users cannot access `/admin/**`
