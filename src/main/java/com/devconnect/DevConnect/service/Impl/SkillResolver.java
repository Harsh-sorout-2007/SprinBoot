package com.devconnect.DevConnect.service.Impl;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.*;
@Component
public class SkillResolver {
    private final SkillRepository repository;
    public SkillResolver(SkillRepository repository) { this.repository = repository; }
    public List<Skill> resolve(List<Long> ids) {
        List<Skill> skills = new ArrayList<>();
        if (ids == null) return skills;
        for (Long id : new LinkedHashSet<>(ids)) {
            if (id == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Skill ID cannot be null");
            skills.add(repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Skill not found: " + id)));
        }
        return skills;
    }
    public static List<Long> ids(List<Skill> skills) {
        return skills == null ? List.of() : skills.stream().map(Skill::getId).toList();
    }
    public static void required(String value, String field) {
        if (value == null || value.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " is required");
    }
}
