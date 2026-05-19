# Admin User Setup Guide

This guide explains how to set up admin users for the JobPortal admin controller.

## Prerequisites

- MySQL database running
- JobPortal application tables created
- BCrypt password encoder utility (or online tool)

## Step 1: Create Admin User Type (if not exists)

Run the following SQL query to add the Admin user type:

```sql
-- Check if Admin user type exists
SELECT * FROM users_type WHERE user_type_name = 'Admin';

-- If it doesn't exist, insert it
INSERT INTO users_type (user_type_name) VALUES ('Admin');
```

Get the ID of the Admin user type:
```sql
SELECT user_type_id FROM users_type WHERE user_type_name = 'Admin';
```

Note down this ID (usually 3 if you only have "Recruiter" and "Job Seeker").

## Step 2: Generate Password Hash

The password must be hashed using BCrypt. You can use:

### Option A: Using Spring Boot Application
Create a small utility class to generate the hash:

```java
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordHashGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String password = "admin123"; // Change this to your desired password
        String hashedPassword = encoder.encode(password);
        System.out.println("Hashed password: " + hashedPassword);
    }
}
```

Run this and copy the output hash.

### Option B: Using Online Tool
Visit [bcrypt-generator.com](https://bcrypt-generator.com) and generate the hash there.

### Option C: Using Command Line (if bcrypt available)
```bash
echo -n "admin123" | bcrypt
```

## Step 3: Create Admin User in Database

```sql
-- Determine the admin user type ID (usually 3)
SET @admin_type_id = 3;

-- Insert admin user
INSERT INTO users (email, password, is_active, registration_date, user_type_id) 
VALUES (
    'admin@jobportal.com',
    '$2a$10$YOUR_BCRYPT_HASH_HERE', -- Replace with actual hash from Step 2
    true,
    NOW(),
    @admin_type_id
);
```

**Example with actual hash:**
```sql
INSERT INTO users (email, password, is_active, registration_date, user_type_id) 
VALUES (
    'admin@jobportal.com',
    '$2a$10$X7VZ8d8DUz2nLvwvEEPIIOb5.5pCgIoJzR0bfj8lEU8h7Oy2x2yWu',
    true,
    NOW(),
    3
);
```

## Step 4: Verify Admin User Creation

```sql
-- Check if admin user was created
SELECT u.user_id, u.email, u.is_active, ut.user_type_name 
FROM users u 
JOIN users_type ut ON u.user_type_id = ut.user_type_id 
WHERE u.email = 'admin@jobportal.com';
```

Expected output:
```
user_id | email              | is_active | user_type_name
--------|------------------|-----------|---------------
    X   | admin@jobportal.com |    1     | Admin
```

## Step 5: Test Login

1. Start the application: `mvn spring-boot:run`
2. Go to `http://localhost:8080/login`
3. Enter email: `admin@jobportal.com`
4. Enter password: `admin123` (or your chosen password)
5. Click Login

Expected behavior:
- Successfully logs in
- Redirected to `/dashboard/`
- Can access `/admin/dashboard`

## Step 6: Create Additional Admin Users (Optional)

For multiple admin accounts:

```sql
-- Generate another hash for password "admin456"
INSERT INTO users (email, password, is_active, registration_date, user_type_id) 
VALUES (
    'admin2@jobportal.com',
    '$2a$10$ANOTHER_BCRYPT_HASH_HERE',
    true,
    NOW(),
    3
);
```

## Complete SQL Script

Here's a complete script to set up everything:

```sql
-- 1. Create Admin user type if not exists
INSERT IGNORE INTO users_type (user_type_name) VALUES ('Admin');

-- 2. Get the admin type ID
SELECT @admin_type_id := user_type_id FROM users_type WHERE user_type_name = 'Admin' LIMIT 1;

-- 3. Insert admin user with hash (replace the hash below)
INSERT INTO users (email, password, is_active, registration_date, user_type_id) 
VALUES (
    'admin@jobportal.com',
    '$2a$10$X7VZ8d8DUz2nLvwvEEPIIOb5.5pCgIoJzR0bfj8lEU8h7Oy2x2yWu',
    true,
    NOW(),
    @admin_type_id
);

-- 4. Verify creation
SELECT u.user_id, u.email, u.is_active, ut.user_type_name 
FROM users u 
JOIN users_type ut ON u.user_type_id = ut.user_type_id 
WHERE ut.user_type_name = 'Admin';
```

## Security Best Practices

1. **Strong Passwords**: Use strong passwords (at least 8 characters, mix of letters, numbers, symbols)
2. **Secure Hashing**: Always use BCrypt encoder (never store plain text passwords)
3. **Limited Admin Accounts**: Create only necessary admin accounts
4. **Regular Updates**: Change admin passwords regularly
5. **Audit Logging**: (Future enhancement) Log all admin actions
6. **Environment Variables**: In production, use environment variables for sensitive data

## Troubleshooting

### Admin User Cannot Login

**Symptom**: "Invalid username or password" error

**Solutions**:
1. Verify email exists in database: `SELECT * FROM users WHERE email = 'admin@jobportal.com';`
2. Check that `is_active` is `1` (true)
3. Verify user_type_id refers to Admin type
4. Ensure password hash is correct (check for typos)
5. Check application logs for authentication errors

### Admin User Cannot Access Admin Panel

**Symptom**: "Access Denied" or redirected to login when accessing `/admin/dashboard`

**Solutions**:
1. Verify user has Admin user type: 
   ```sql
   SELECT ut.user_type_name FROM users u 
   JOIN users_type ut ON u.user_type_id = ut.user_type_id 
   WHERE u.email = 'admin@jobportal.com';
   ```
   Should return "Admin"

2. Clear browser cache and cookies
3. Log out and log back in
4. Restart the application
5. Check Spring Security configuration in WebSecurityConfig.java

### Cannot Generate BCrypt Hash

If you have access to the application:

```java
// Run in a test
@SpringBootTest
public class PasswordEncoderTest {
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Test
    public void generateHash() {
        String password = "admin123";
        String hash = passwordEncoder.encode(password);
        System.out.println("Hash: " + hash);
    }
}
```

Or use command line:

```bash
# Using Python
python3 -c "import bcrypt; print(bcrypt.hashpw(b'admin123', bcrypt.gensalt()).decode())"
```

## Default Credentials (Change After First Login)

```
Email: admin@jobportal.com
Password: admin123
```

⚠️ **IMPORTANT**: Change the default password after first login in production environments!

## Password Reset Procedure

To reset an admin password:

```sql
-- Generate new password hash
SET @new_password = '$2a$10$NEW_BCRYPT_HASH_HERE';

-- Update password
UPDATE users 
SET password = @new_password 
WHERE email = 'admin@jobportal.com';

-- Verify update
SELECT email, password FROM users WHERE email = 'admin@jobportal.com';
```

## Database Schema (Reference)

```sql
-- users_type table
CREATE TABLE users_type (
    user_type_id INT AUTO_INCREMENT PRIMARY KEY,
    user_type_name VARCHAR(50) UNIQUE NOT NULL
);

-- users table (relevant columns)
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    is_active BOOLEAN DEFAULT true,
    registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    user_type_id INT NOT NULL,
    FOREIGN KEY (user_type_id) REFERENCES users_type(user_type_id)
);
```

## Next Steps

1. Create admin user using the guide above
2. Start the application
3. Log in with admin credentials
4. Navigate to `/admin/dashboard`
5. Begin managing users (activate/deactivate job seekers and recruiters)

## Additional Resources

- [BCrypt Online Generator](https://bcrypt-generator.com)
- [Spring Security Password Encoding](https://spring.io/blog/2013/11/01/spring-security-java-config-preview-password-encoding)
- [MySQL Documentation](https://dev.mysql.com/doc/)
