package fr.jrlelo.bnaiss.security.authentication;

import fr.jrlelo.bnaiss.profiles.ProfilReponseDTO;
import fr.jrlelo.bnaiss.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class AuthenticationController {
    private final AuthenticationService authenticationService;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @PostMapping(value = "/sign-up", consumes = "application/json")
    public ResponseEntity<ProfilReponseDTO> signup(
            @RequestBody SignupRequestDTO signupRequestDTO) {
        ProfilReponseDTO savedProfile = authenticationService.signup(signupRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedProfile);
    }

    @PostMapping(value = "/sign-in", consumes = "application/json")
    public ResponseEntity<Map<String, String>> signin(
            @RequestBody Map<String, String> parameters) {
        String email = parameters.get("email");
        String password = parameters.get("password");
        Authentication authentication = this.authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, password));
        String bearer = this.jwtService.generateToken(authentication);
        return new ResponseEntity<>(Map.of("token", bearer), HttpStatus.OK);


    }

    @PostMapping(value = "/activate", consumes = "application/json")
    public ResponseEntity<ProfilReponseDTO> activateAccount(
            @RequestBody Map<String, String> signupRequesParams) {
        ProfilReponseDTO savedProfile = authenticationService.active(signupRequesParams);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedProfile);
    }


}
