package org.example.empresa.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.empresa.Repository.SecretMessageRepository;
import org.example.empresa.Repository.ViewAttemptRepository;
import org.example.empresa.domain.SecretMessage;
import org.example.empresa.domain.User;
import org.example.empresa.domain.ViewAttempt;
import org.example.empresa.dto.SecretForm;
import org.example.empresa.dto.TokenForm;
import org.example.empresa.service.CryptoService;
import org.example.empresa.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class SecretController {

    private final UserService userService;
    private final CryptoService cryptoService;
    private final SecretMessageRepository secretMessageRepository;
    private final ViewAttemptRepository viewAttemptRepository;

    @GetMapping("/")
    public String home(Model model, Authentication authentication) {
        User user = userService.findByUsername(authentication.getName());

        model.addAttribute("secretForm", new SecretForm());
        model.addAttribute("tokenForm", new TokenForm());
        model.addAttribute("history", viewAttemptRepository.findByViewerOrderByAttemptedAtDesc(user));
        model.addAttribute("messages", secretMessageRepository.findByOwnerOrderByCreatedAtDesc(user));

        return "index";
    }

    @PostMapping("/encrypt")
    public String encrypt(@Valid @ModelAttribute SecretForm secretForm,
                          BindingResult result,
                          Authentication authentication,
                          RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorEncrypt", "Debes ingresar un texto");
            return "redirect:/#encrypt-section";
        }

        User user = userService.findByUsername(authentication.getName());
        var encrypted = cryptoService.encrypt(secretForm.getText());

        SecretMessage secretMessage = new SecretMessage();
        secretMessage.setToken(UUID.randomUUID().toString());
        secretMessage.setEncryptedText(encrypted.encryptedText());
        secretMessage.setIv(encrypted.iv());
        secretMessage.setOwner(user);
        secretMessage.setCreatedAt(LocalDateTime.now());

        secretMessageRepository.save(secretMessage);

        redirectAttributes.addFlashAttribute("generatedToken", secretMessage.getToken());

        return "redirect:/#encrypt-section";
    }

    @PostMapping("/decrypt")
    public String decrypt(@Valid @ModelAttribute TokenForm tokenForm,
                          BindingResult result,
                          Authentication authentication,
                          RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Debes ingresar un token");
            return "redirect:/#decrypt-section";
        }

        try {
            User user = userService.findByUsername(authentication.getName());

            SecretMessage secretMessage = secretMessageRepository
                    .findByTokenAndOwner(tokenForm.getToken(), user)
                    .orElseThrow(() -> new RuntimeException("Token no encontrado o no pertenece al usuario"));

            String originalText = cryptoService.decrypt(
                    secretMessage.getEncryptedText(),
                    secretMessage.getIv()
            );

            ViewAttempt attempt = new ViewAttempt();
            attempt.setSecretMessage(secretMessage);
            attempt.setViewer(user);
            attempt.setOriginalText(originalText);
            attempt.setAttemptedAt(LocalDateTime.now());
            viewAttemptRepository.save(attempt);

            redirectAttributes.addFlashAttribute("decryptedText", originalText);
            redirectAttributes.addFlashAttribute("ownerName", secretMessage.getOwner().getUsername());

            return "redirect:/#decrypt-section";

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/#decrypt-section";
        }
    }
}
