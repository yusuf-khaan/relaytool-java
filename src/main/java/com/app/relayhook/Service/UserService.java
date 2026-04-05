package com.app.relayhook.Service;

import java.security.SecureRandom;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.app.relayhook.DTO.WorkflowDTO;
import com.app.relayhook.DTO.WorkflowNodesDTO;
import com.app.relayhook.Integrations.Mail.MailAbs;
import com.app.relayhook.Integrations.Relayhook.RelayhookAbs;
import com.app.relayhook.Logs.NodeErrorLogger;
import com.app.relayhook.Models.BlackListedJWT;
import com.app.relayhook.Models.SystemIntegrations;
import com.app.relayhook.Models.Users;
import com.app.relayhook.Models.Workflow;
import com.app.relayhook.Models.WorkflowNodes;
import com.app.relayhook.Models.WorkflowRequests;
import com.app.relayhook.Repository.BlackListedJwtRepository;
import com.app.relayhook.Repository.SystemIntegrationsRepository;
import com.app.relayhook.Repository.UsersRepository;
import com.app.relayhook.Repository.WorkflowRepository;
import com.app.relayhook.Repository.WorkflowRequestsRepository;
import com.app.relayhook.SecurityConfig.JwtUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.crypto.password.PasswordEncoder;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

        private final WorkflowRepository workflowRepository;
        private final SystemIntegrationsRepository systemIntegrationsRepository;
        private final RelayhookAbs relayhookAbs;
        private final ObjectMapper objectMapper;
        private final UsersRepository usersRepository;
        private final PasswordEncoder passwordEncoder;
        private final JwtUtil jwtUtil;
        private final WorkflowRequestsRepository workflowRequestsRepository;
        private static final long EXPIRATION_MILLIS = 1000L * 60 * 60 * 24 * 7; // 7 days
        private final MailAbs mailAbs;
        private final BlackListedJwtRepository blackListedJwtRepository;

        @Value("${app.registration-approval.admin-email:khanyusuf0966@gmail.com}")
        private String registrationApprovalAdminEmail;

        @Value("${app.registration-approval.confirm-url:http://localhost:8080/auth/approve-registration}")
        private String registrationApprovalConfirmUrl;

        @Value("${app.login-url:https://relayhook.in/login}")
        private String loginUrl;

        public Object createUser(Map<String, String> userDTO, HttpServletResponse response) {
                String email = Optional.ofNullable(userDTO.get("email")).map(String::trim).orElse("");
                String password = Optional.ofNullable(userDTO.get("password")).orElse("");
                if (email.isBlank() || password.isBlank()) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email and password are required");
                }

                Optional<Users> existingUser = usersRepository.findByEmail(email);
                if (existingUser.isPresent()) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User with this email already exists");
                }

                String approvalToken = jwtUtil.generateRegistrationApprovalToken(email, passwordEncoder.encode(password));
                String approvalUrl = registrationApprovalConfirmUrl + "?token="
                                + URLEncoder.encode(approvalToken, StandardCharsets.UTF_8);
                Map<String, Object> map = new HashMap<>();
                map.put("email", email);
                map.put("approvalUrl", approvalUrl);
                map.put("requestedAt", new SimpleDateFormat("dd-MM-yyyy HH:mm").format(new Date()));
                map.put("expiryHours", 24);
                mailAbs.sendTemplateMail(new String[] { registrationApprovalAdminEmail },
                                "Approve Relayhook Registration",
                                "registration-approval", map);
                approveRegistration(approvalToken);
                return Map.of("message", "Registration request sent for approval");
        }

        public Map<String, String> approveRegistration(String token) {
                jwtUtil.throwErrorOnJwtBlackListedToken(token);

                Claims claims;
                try {
                        claims = jwtUtil.parseRegistrationApprovalToken(token);
                } catch (ExpiredJwtException e) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Registration approval link has expired");
                } catch (JwtException | IllegalArgumentException e) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid registration approval link");
                }

                String tokenType = claims.get("type", String.class);
                if (!"REGISTRATION_APPROVAL".equals(tokenType)) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid registration approval link");
                }

                String email = Optional.ofNullable(claims.getSubject()).map(String::trim).orElse("");
                String passwordHash = claims.get("passwordHash", String.class);
                if (email.isBlank() || passwordHash == null || passwordHash.isBlank()) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid registration approval link");
                }

                if (usersRepository.findByEmail(email).isPresent()) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                                        "User with this email already exists or has already been approved");
                }

                Users user = new Users();
                user.setEmail(email);
                user.setPassword(passwordHash);
                user.setRoles(List.of("admin"));
                user.setRelaytoken(generateRandomPassword(20));
                usersRepository.save(user);
                blackListedJwtRepository.save(new BlackListedJWT(null, token));

                Map<String, Object> map = new HashMap<>();
                map.put("email", email);
                map.put("loginDate", new SimpleDateFormat("dd-MM-yyyy").format(new Date()));
                map.put("loginUrl", loginUrl);
                mailAbs.sendTemplateMail(new String[] { email }, "Welcome to Relayhooks! ", "register-email", map);

                return Map.of("message", "User approved and account created successfully");
        }

        private String generateRandomPassword(int length) {
                SecureRandom random = new SecureRandom();
                String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789@#$%!&*";
                StringBuilder password = new StringBuilder(length);
                for (int i = 0; i < length; i++) {
                        password.append(chars.charAt(random.nextInt(chars.length())));
                }
                return password.toString();
        }

        public Map<String, String> loginUser(Map<String, String> userDTO, HttpServletResponse response,
                        HttpServletRequest request) {
                Users user = usersRepository.findByEmail(userDTO.get("email")).orElseThrow(
                                () -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                                                "Invalid username or password"));
                if (!passwordEncoder.matches(userDTO.get("password"), user.getPassword())) {
                        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
                }
                String jwtToken = jwtUtil.generateToken(userDTO.get("email"));
                ResponseCookie cookie = ResponseCookie.from("jwt", jwtToken)
                                .httpOnly(true)
                                .secure(true)
                                .sameSite("None")
                                .path("/")
                                .maxAge(EXPIRATION_MILLIS / 1000)
                                .build();
                response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
                Map<String, Object> map = Map.of(
                                "name", user.getUsername(),
                                "loginDate", new SimpleDateFormat("dd-MM-yyyy").format(new Date()),
                        "resetUrl", "https://relayhook.in/login");
                mailAbs.sendTemplateMail(List.of("khanyusuf0966@gmail.com").toArray(new String[0]),
                                "Someone logged in with email: " + user.getEmail(), "login-email", map);
                mailAbs.sendTemplateMail(List.of(user.getEmail()).toArray(new String[0]), "Welcome to Relayhooks! ",
                                "login-email", map);
                return Map.of("message", "Login successful",
                                "navigate", "/hooks/project");
        }
}
