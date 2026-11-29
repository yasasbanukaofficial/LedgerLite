package org.example.walletservice.controller;

import jakarta.validation.Valid;
import org.example.walletservice.dto.CreateWalletRequest;
import org.example.walletservice.dto.DeleteWalletRequest;
import org.example.walletservice.dto.UpdateWalletRequest;
import org.example.walletservice.dto.WalletResponse;
import org.example.walletservice.service.WalletService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/wallet")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @PostMapping
    public ResponseEntity<WalletResponse> createWallet(@Valid @RequestBody CreateWalletRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(walletService.createWallet(request));
    }

    @GetMapping("/{id}")
    public WalletResponse getWallet(@PathVariable UUID id) {
        return walletService.getWallet(id);
    }

    @GetMapping("/number/{walletNumber}")
    public WalletResponse getWalletByNumber(@PathVariable String walletNumber) {
        return walletService.getWalletByNumber(walletNumber);
    }

    @GetMapping
    public List<WalletResponse> getWalletsByUser(@RequestParam UUID userId) {
        return walletService.getWalletsByUser(userId);
    }

    @PatchMapping("/{id}")
    public WalletResponse updateWallet(@PathVariable UUID id,
                                       @Valid @RequestBody UpdateWalletRequest request) {
        return walletService.updateWallet(id, request);
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteWallet(@Valid @RequestBody DeleteWalletRequest request) {
        walletService.deleteWallet(request);
        return ResponseEntity.noContent().build();
    }
}
