package com.TallerVetTurno.VetTurno.controller;



import com.TallerVetTurno.VetTurno.dto.AuthResponse;
import com.TallerVetTurno.VetTurno.dto.LoginRequest;
import com.TallerVetTurno.VetTurno.dto.RegistroRequest;
import com.TallerVetTurno.VetTurno.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService s){ this.authService = s; }

    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegistroRequest req){
        return authService.registrar(req);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req){
        return authService.login(req);
    }
}
