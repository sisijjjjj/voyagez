package com.example.voyagez.Controller;

import com.example.voyagez.Entity.User;
import com.example.voyagez.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    // Connexion utilisateur (sans chiffrement de mot de passe)
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody User user) {
        User existingUser = userRepository.findByUsername(user.getUsername());
        Map<String, Object> response = new HashMap<>();

        if (existingUser != null && user.getPassword().equals(existingUser.getPassword())) {
            response.put("message", "Connexion réussie! Bienvenue " + existingUser.getUsername());
            response.put("user", existingUser);
            response.put("token", "mock-jwt-token-" + existingUser.getId()); // Token simulé
            return ResponseEntity.ok(response);
        } else {
            response.put("message", "Échec de la connexion: nom d'utilisateur ou mot de passe incorrect");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
    }

    // Création de compte utilisateur (sans chiffrement de mot de passe)
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody User user) {
        Map<String, Object> response = new HashMap<>();

        // Vérifier si l'utilisateur existe déjà
        if (userRepository.findByUsername(user.getUsername()) != null) {
            response.put("message", "Erreur: Ce nom d'utilisateur est déjà pris");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        if (userRepository.findByEmail(user.getEmail()) != null) {
            response.put("message", "Erreur: Cet email est déjà utilisé");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        // Sauvegarder l'utilisateur sans chiffrer le mot de passe
        User savedUser = userRepository.save(user);

        response.put("message", "Compte créé avec succès! Vous pouvez maintenant vous connecter");
        response.put("user", savedUser);
        response.put("token", "mock-jwt-token-" + savedUser.getId()); // Token simulé

        return ResponseEntity.ok(response);
    }

    // Récupérer les informations d'un utilisateur
    @GetMapping("/user/{username}")
    public ResponseEntity<User> getUser(@PathVariable String username) {
        Optional<User> user = Optional.ofNullable(userRepository.findByUsername(username));
        if (user.isPresent()) {
            return ResponseEntity.ok(user.get()); // Ajoutez .get() ici
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}