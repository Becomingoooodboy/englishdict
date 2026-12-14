package com.englishdict.user;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class PersonalController {
    private final PersonalService service;

    public PersonalController(PersonalService service) {
        this.service = service;
    }

    @GetMapping("/me")
    public Map<String, String> me(Principal principal) {
        return Map.of("loginName", principal.getName());
    }

    @GetMapping("/me/favorites")
    public List<PersonalMapper.WordRow> favorites(Principal principal) {
        return service.favorites(principal.getName());
    }

    @GetMapping("/me/favorites/{entryId}")
    public Map<String, Boolean> isFavorite(Principal principal, @PathVariable long entryId) {
        return Map.of("saved", service.isFavorite(principal.getName(), entryId));
    }

    @PutMapping("/me/favorites/{entryId}")
    public Map<String, Boolean> save(Principal principal, @PathVariable long entryId) {
        service.save(principal.getName(), entryId);
        return Map.of("saved", true);
    }

    @DeleteMapping("/me/favorites/{entryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(Principal principal, @PathVariable long entryId) {
        service.remove(principal.getName(), entryId);
    }

    @GetMapping("/me/history")
    public List<PersonalMapper.WordRow> history(
            Principal principal, @RequestParam(defaultValue = "10") int limit) {
        return service.history(principal.getName(), limit);
    }

    @PostMapping("/me/history/{entryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void record(Principal principal, @PathVariable long entryId) {
        service.record(principal.getName(), entryId);
    }
}
