package com.dxm.contentai.account;

import com.dxm.contentai.auth.CurrentUser;
import com.dxm.contentai.auth.CurrentUserContext;
import com.dxm.contentai.common.ApiResponse;
import com.dxm.contentai.user.UserRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    public AccountController(AccountRepository accountRepository, UserRepository userRepository) {
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ApiResponse<List<Account>> list() {
        CurrentUser u = CurrentUserContext.get();
        return ApiResponse.success(accountRepository.findByUserId(u.id()));
    }

    @PostMapping
    public ApiResponse<Account> create(@RequestBody Map<String, String> body) {
        CurrentUser u = CurrentUserContext.get();
        Account a = new Account();
        a.setUser(userRepository.getReferenceById(u.id()));
        a.setAccountName(body.get("accountName"));
        a.setPlatform(body.get("platform"));
        a.setBio(body.getOrDefault("bio", ""));
        return ApiResponse.success(accountRepository.save(a));
    }

    @PutMapping("/{id}")
    public ApiResponse<Account> update(@PathVariable Long id, @RequestBody Map<String, String> body) {
        CurrentUser u = CurrentUserContext.get();
        Account a = accountRepository.findById(id).orElseThrow();
        if (!a.getUser().getId().equals(u.id())) throw new IllegalArgumentException("无权操作");
        if (body.containsKey("accountName")) a.setAccountName(body.get("accountName"));
        if (body.containsKey("bio")) a.setBio(body.get("bio"));
        if (body.containsKey("active")) a.setActive(Boolean.parseBoolean(body.get("active")));
        return ApiResponse.success(accountRepository.save(a));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        CurrentUser u = CurrentUserContext.get();
        Account a = accountRepository.findById(id).orElseThrow();
        if (!a.getUser().getId().equals(u.id())) throw new IllegalArgumentException("无权操作");
        accountRepository.deleteById(id);
        return ApiResponse.success(null);
    }
}
