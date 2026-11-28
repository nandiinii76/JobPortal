
package com.job_portal.job.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.job_portal.job.exception.UserNotFoundException;
import com.job_portal.job.model.Company;
import com.job_portal.job.model.User;
import com.job_portal.job.repository.CompanyRepository;
import com.job_portal.job.repository.UserRepository;

@Service
@Transactional
public class UserService {

    private final UserRepository repo;
    private final CompanyRepository companyRepository;
    private final PasswordEncoder passwordEncoder;

    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public UserService(
            UserRepository repo,
            CompanyRepository companyRepository,
            PasswordEncoder passwordEncoder) {

        this.repo = repo;
        this.companyRepository = companyRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // =====================================================
    // REGISTER USER - BACKWARD COMPATIBILITY
    // =====================================================

    public User register(User user) {

        return register(user, null);
    }

    // =====================================================
    // REGISTER USER WITH INVITATION CODE
    // =====================================================

    public User register(
            User user,
            String invitationCode) {

        if (user == null) {
            throw new IllegalArgumentException(
                    "User details are required"
            );
        }

        if (user.getEmail() == null ||
                user.getEmail().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Email is required"
            );
        }

        String email = user.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (repo.findByEmail(email) != null) {
            throw new IllegalArgumentException(
                    "Email already exists"
            );
        }

        user.setEmail(email);

        // ================================================
        // PASSWORD VALIDATION
        // ================================================

        if (user.getPassword() == null ||
                user.getPassword().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Password is required"
            );
        }

        if (user.getPassword().length() < 6) {
            throw new IllegalArgumentException(
                    "Password must be at least 6 characters"
            );
        }

        if (user.getPassword().length() > 100) {
            throw new IllegalArgumentException(
                    "Password cannot exceed 100 characters"
            );
        }

        // ================================================
        // ROLE VALIDATION
        // ================================================

        String role = user.getRole();

        if (role == null || role.trim().isEmpty()) {
            role = "ROLE_JOB_SEEKER";
        }

        role = role.trim().toUpperCase(Locale.ROOT);

        if (role.equals("ROLE_USER") ||
                role.equals("USER") ||
                role.equals("ROLE_CANDIDATE") ||
                role.equals("CANDIDATE")) {

            role = "ROLE_JOB_SEEKER";
        }

        if (!role.equals("ROLE_JOB_SEEKER") &&
                !role.equals("ROLE_EMPLOYER") &&
                !role.equals("ROLE_RECRUITER")) {

            throw new IllegalArgumentException(
                    "Invalid registration role"
            );
        }

        user.setRole(role);

        // ================================================
        // RECRUITER COMPANY INVITATION
        // ================================================

        if (role.equals("ROLE_RECRUITER")) {

            if (invitationCode == null ||
                    invitationCode.trim().isEmpty()) {

                throw new IllegalArgumentException(
                        "Company invitation code is required for recruiters"
                );
            }

            String codeHash =
                    hashInvitationCode(invitationCode.trim());

            Company company = companyRepository
                    .findByInvitationCodeHash(codeHash)
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Invalid company invitation code"
                            )
                    );

            user.setCompany(company);
        }

        // ================================================
        // PREVENT NON-RECRUITERS FROM USING INVITATIONS
        // ================================================

        if (!role.equals("ROLE_RECRUITER") &&
                invitationCode != null &&
                !invitationCode.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Invitation codes are only for recruiter registration"
            );
        }

        // ================================================
        // ENCODE PASSWORD
        // ================================================

        user.setPassword(
                passwordEncoder.encode(user.getPassword())
        );

        // ================================================
        // SAVE USER
        // ================================================

        return repo.save(user);
    }

    // =====================================================
    // HASH INVITATION CODE
    // =====================================================

    private String hashInvitationCode(String invitationCode) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    invitationCode.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {

            throw new IllegalStateException(
                    "Unable to process invitation code",
                    exception
            );
        }
    }

    // =====================================================
    // LOGIN
    // =====================================================

    @Transactional(readOnly = true)
    public User login(
            String email,
            String password) {

        if (email == null ||
                email.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Email is required"
            );
        }

        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException(
                    "Password is required"
            );
        }

        String normalizedEmail = email
                .trim()
                .toLowerCase(Locale.ROOT);

        User user = repo.findByEmail(normalizedEmail);

        if (user == null) {
            throw new BadCredentialsException(
                    "Invalid email or password"
            );
        }

        if (!passwordEncoder.matches(
                password,
                user.getPassword())) {

            throw new BadCredentialsException(
                    "Invalid email or password"
            );
        }

        return user;
    }

    // =====================================================
    // GET USER ROLE
    // =====================================================

    @Transactional(readOnly = true)
    public String getUserRole(String email) {

        if (email == null ||
                email.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Email is required"
            );
        }

        String normalizedEmail = email
                .trim()
                .toLowerCase(Locale.ROOT);

        User user = repo.findByEmail(normalizedEmail);

        if (user == null) {
            throw new UserNotFoundException(
                    "User not found with email: " + normalizedEmail
            );
        }

        return user.getRole();
    }

    // =====================================================
    // GET USER BY ID
    // =====================================================

    @Transactional(readOnly = true)
    public User getUserById(Long userId) {

        if (userId == null) {
            throw new IllegalArgumentException(
                    "User ID is required"
            );
        }

        return repo.findById(userId)
                .orElseThrow(() ->
                        new UserNotFoundException(
                                "User not found with ID: " + userId
                        )
                );
    }

    // =====================================================
    // UPDATE USER PROFILE
    // =====================================================

    public User updateProfile(
            Long userId,
            String name,
            String contactNumber) {

        if (userId == null) {
            throw new IllegalArgumentException(
                    "User ID is required"
            );
        }

        User user = repo.findById(userId)
                .orElseThrow(() ->
                        new UserNotFoundException(
                                "User not found with ID: " + userId
                        )
                );

        if (name != null &&
                !name.trim().isEmpty()) {

            String updatedName = name.trim();

            if (updatedName.length() < 2) {
                throw new IllegalArgumentException(
                        "Name must be at least 2 characters"
                );
            }

            if (updatedName.length() > 100) {
                throw new IllegalArgumentException(
                        "Name cannot exceed 100 characters"
                );
            }

            user.setName(updatedName);
        }

        if (contactNumber != null) {

            String updatedContact = contactNumber.trim();

            if (updatedContact.length() > 20) {
                throw new IllegalArgumentException(
                        "Contact number cannot exceed 20 characters"
                );
            }

            user.setContactNumber(updatedContact);
        }

        return repo.save(user);
    }

    // =====================================================
    // CHANGE PASSWORD
    // =====================================================

    public boolean changePassword(
            Long userId,
            String currentPassword,
            String newPassword) {

        if (userId == null) {
            throw new IllegalArgumentException(
                    "User ID is required"
            );
        }

        if (currentPassword == null ||
                currentPassword.isEmpty()) {

            throw new IllegalArgumentException(
                    "Current password is required"
            );
        }

        if (newPassword == null ||
                newPassword.isEmpty()) {

            throw new IllegalArgumentException(
                    "New password is required"
            );
        }

        if (newPassword.length() < 6) {
            throw new IllegalArgumentException(
                    "New password must be at least 6 characters"
            );
        }

        if (newPassword.length() > 100) {
            throw new IllegalArgumentException(
                    "New password cannot exceed 100 characters"
            );
        }

        User user = repo.findById(userId)
                .orElseThrow(() ->
                        new UserNotFoundException(
                                "User not found with ID: " + userId
                        )
                );

        if (!passwordEncoder.matches(
                currentPassword,
                user.getPassword())) {

            throw new IllegalArgumentException(
                    "Current password is incorrect"
            );
        }

        if (passwordEncoder.matches(
                newPassword,
                user.getPassword())) {

            throw new IllegalArgumentException(
                    "New password must be different from current password"
            );
        }

        user.setPassword(
                passwordEncoder.encode(newPassword)
        );

        repo.save(user);

        return true;
    }
}
