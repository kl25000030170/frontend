package klu.controllers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import klu.model.Users;
import klu.repo.UserRepository;
import klu.service.UserService;
import klu.service.JWTService;

@RestController
@RequestMapping("/authservice")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private UserService US;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JWTService jwtService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @PostMapping("/signup")
    public Map<String, Object> signup(@RequestBody Users user) {
        return userService.signup(user);
    }

    @PostMapping("/signin")
    public Map<String, Object> signin(@RequestBody Users user) {
        return userService.login(user);
    }

    @GetMapping("/uinfo")
    public Map<String, Object> getUinfo(@RequestHeader(value = "Token", required = false) String token) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (token == null || token.isEmpty()) {
                response.put("code", 401);
                response.put("message", "Token missing");
                return response;
            }
            String email = jwtService.extractEmail(token);
            Users user = userRepository.findByEmail(email);
            if (user == null) {
                response.put("code", 404);
                response.put("message", "User not found");
                return response;
            }

            // Query allowed menus from roles_mapping and menus
            List<Map<String, Object>> menulist = jdbcTemplate.queryForList(
                "SELECT m.mid, m.menu, m.icon FROM menus m JOIN roles_mapping r ON m.mid = r.mid WHERE r.role = ?",
                user.getRole()
            );

            response.put("code", 200);
            response.put("fullname", user.getFullname() != null ? user.getFullname() : user.getEmail().split("@")[0]);
            response.put("menulist", menulist);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @GetMapping("/getallusers/{PAGE}/{SIZE}")
    public Object getAllUsers(@PathVariable("PAGE") int page, @PathVariable("SIZE") int size, @RequestHeader String Token) {
        return US.getAllUsers(page, size, Token);
    }

    @GetMapping("/getuser/{id}")
    public Map<String, Object> getUserById(@PathVariable int id) {
        Map<String, Object> response = new HashMap<>();
        try {
            Optional<Users> userOpt = userRepository.findById(id);
            if (userOpt.isPresent()) {
                response.put("code", 200);
                response.put("user", userOpt.get());
            } else {
                response.put("code", 404);
                response.put("message", "User not found");
            }
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @DeleteMapping("/deleteuser/{id}")
    public Map<String, Object> deleteUser(@PathVariable int id) {
        Map<String, Object> response = new HashMap<>();
        try {
            userRepository.deleteById(id);
            response.put("code", 200);
            response.put("message", "User deleted successfully");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @PostMapping("/saveuser")
    public Map<String, Object> saveUser(@RequestBody Users user) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (userRepository.existsByEmail(user.getEmail())) {
                response.put("code", 409);
                response.put("message", "Email already exists");
                return response;
            }
            userRepository.save(user);
            response.put("code", 200);
            response.put("message", "User saved successfully");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @PutMapping("/updateuser/{id}")
    public Map<String, Object> updateUser(@PathVariable int id, @RequestBody Users userDetails) {
        Map<String, Object> response = new HashMap<>();
        try {
            Optional<Users> userOpt = userRepository.findById(id);
            if (userOpt.isPresent()) {
                Users existingUser = userOpt.get();
                existingUser.setFullname(userDetails.getFullname());
                existingUser.setEmail(userDetails.getEmail());
                existingUser.setPassword(userDetails.getPassword());
                existingUser.setPhone(userDetails.getPhone());
                existingUser.setRole(userDetails.getRole());
                existingUser.setStatus(userDetails.getStatus());
                userRepository.save(existingUser);
                response.put("code", 200);
                response.put("message", "User updated successfully");
            } else {
                response.put("code", 404);
                response.put("message", "User not found");
            }
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @GetMapping("/searchuser/{query}")
    public Map<String, Object> searchUser(@PathVariable String query) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Users> users = userRepository.findByFullnameContainingIgnoreCaseOrEmailContainingIgnoreCase(query, query);
            response.put("code", 200);
            response.put("users", users);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @GetMapping("/profile")
    public Map<String, Object> getProfile(@RequestHeader(value = "Token", required = false) String token) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (token == null || token.isEmpty()) {
                response.put("code", 401);
                response.put("message", "Token missing");
                return response;
            }
            String email = jwtService.extractEmail(token);
            Users user = userRepository.findByEmail(email);
            if (user == null) {
                response.put("code", 404);
                response.put("message", "User not found");
                return response;
            }

            String rolename = "User";
            try {
                rolename = jdbcTemplate.queryForObject(
                    "SELECT rolename FROM roles WHERE role = ?",
                    String.class,
                    user.getRole()
                );
            } catch (Exception e) {
                // fallback if role mapping query fails
            }

            Map<String, Object> userMap = new HashMap<>();
            userMap.put("fullname", user.getFullname() != null ? user.getFullname() : user.getEmail().split("@")[0]);
            userMap.put("phone", user.getPhone());
            userMap.put("email", user.getEmail());
            userMap.put("role", user.getRole());

            Map<String, Object> roleMap = new HashMap<>();
            roleMap.put("rolename", rolename);

            response.put("code", 200);
            response.put("user", new Object[] { userMap, roleMap });
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", e.getMessage());
        }
        return response;
    }
}