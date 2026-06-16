package klu.service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import klu.model.Users;
import klu.repo.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserRepository UR;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private JWTService jwtService;

    // REGISTER

    public Map<String, Object> signup(Users user) {

        Map<String, Object> response =
                new HashMap<>();

        try {

            boolean exists =
                    userRepository.existsByEmail(
                            user.getEmail()
                    );

            if (exists) {

                response.put("code", 409);
                response.put(
                        "message",
                        "Email already exists"
                );

            } else {

                user.setRole(1);
                user.setStatus(1);

                userRepository.save(user);

                response.put("code", 200);
                response.put(
                        "message",
                        "User registered successfully"
                );
            }

        } catch (Exception e) {

            response.put("code", 500);
            response.put(
                    "message",
                    e.getMessage()
            );
        }

        return response;
    }

    // LOGIN

    public Map<String, Object> login(Users user) {

        Map<String, Object> response =
                new HashMap<>();

        try {

            Users existingUser =
                    userRepository.findByEmail(
                            user.getEmail()
                    );

            if (existingUser == null) {

                response.put("code", 404);
                response.put(
                        "message",
                        "User not found"
                );

            } else if (
                    !existingUser.getPassword()
                            .equals(user.getPassword())
            ) {

                response.put("code", 401);
                response.put(
                        "message",
                        "Invalid password"
                );

            } else {

                 String token =
                         jwtService.generateToken(
                                 existingUser.getEmail(),
                                 existingUser.getId(),
                                 existingUser.getRole()
                         );

                 System.out.println("==================================================");
                 System.out.println("GENERATED JWT TOKEN FOR USER: " + existingUser.getEmail());
                 System.out.println(token);
                 System.out.println("==================================================");

                 response.put("code", 200);
                 response.put(
                         "message",
                         "Login success"
                 );

                 response.put("token", token);
                 response.put("user", existingUser);
            }

        } catch (Exception e) {

            response.put("code", 500);
            response.put(
                    "message",
                    e.getMessage()
            );
        }

        return response;
    }

    // GET USER

    public Users getUser(String email) {

        return userRepository.findByEmail(email);
    }

    public Object getAllUsers(int page, int size, String token) {
      Map<String, Object> response = new HashMap<>();
      try {
        
        Jwt.validateJWT(token);
        
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("id").ascending());
        Page<Users> users = UR.findAll(pageable);
        
        
        response.put("code", 200);
        response.put("page", page);
        response.put("size", size);
        response.put("totalpages", users.getTotalPages());
        response.put("users", users.getContent());
        
        List<Map<String, Object>> roles = jdbcTemplate.queryForList("SELECT role, rolename FROM roles");
        response.put("roles", roles);
        
      }catch(Exception e) {
        response.put("code", 500);
        response.put("message", e.getMessage());
      }
      
      return response;
    }
}