package com.devconnect.DevConnect.service.Impl;
import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.List;
import jakarta.validation.Validator;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {
    private final DeveloperRepository repository;
    private final SkillResolver skills;
    private final Validator validator;
    public DeveloperServiceImpl(DeveloperRepository repository, SkillResolver skills, Validator validator) {
        this.repository = repository;
        this.skills = skills;
        this.validator = validator;
    }
    private Developer find(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found"));
    }
    private DeveloperResponse response(Developer d) {
        return new DeveloperResponse(d.getDeveloperId(), d.getName(), d.getEmail(), d.getPhoneNumber(),
            d.getBio(), d.getLinkedInURL(), d.getGitHubURL(), SkillResolver.ids(d.getSkills()), d.getCreatedAt(), d.getUpdatedAt());
    }
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getAllDevelopers() { return repository.findAll().stream().map(this::response).toList(); }
    @Transactional(readOnly = true)
    public DeveloperResponse getDeveloperById(Long id) { return response(find(id)); }
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getDevelopersBySkill(String skill) { return repository.getDeveloperBySkill(skill).stream().map(this::response).toList(); }
    public DeveloperResponse createDeveloper(CreateDeveloperRequestDTO r) { return apply(new Developer(), r); }
    public DeveloperResponse replaceDeveloper(Long id, CreateDeveloperRequestDTO r) { return apply(find(id), r); }
    public DeveloperResponse updateDeveloper(Long id, UpdateDeveloperRequestDTO r) {
        Developer d = find(id);
        return apply(d, new CreateDeveloperRequestDTO(
            r.name() == null ? d.getName() : r.name(),
            r.email() == null ? d.getEmail() : r.email(),
            r.phoneNumber() == null ? d.getPhoneNumber() : r.phoneNumber(),
            r.bio() == null ? d.getBio() : r.bio(),
            r.githubUrl() == null ? d.getGitHubURL() : r.githubUrl(),
            r.linkedInUrl() == null ? d.getLinkedInURL() : r.linkedInUrl(),
            r.skillIds() == null ? SkillResolver.ids(d.getSkills()) : r.skillIds()));
    }
    private DeveloperResponse apply(Developer d, CreateDeveloperRequestDTO r) {
        var violations = validator.validate(r);
        if (!violations.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, violations.iterator().next().getMessage());
        Long id = d.getDeveloperId();
        boolean duplicate = id == null ? repository.existsByEmailOrPhoneNumber(r.email(), r.phoneNumber())
            : repository.existsByDeveloperIdNotAndEmail(id, r.email()) || repository.existsByDeveloperIdNotAndPhoneNumber(id, r.phoneNumber());
        if (duplicate) throw new ResponseStatusException(HttpStatus.CONFLICT, "Email or phone number already exists");
        var resolved = skills.resolve(r.skillIds());
        d.setName(r.name());
        d.setEmail(r.email());
        d.setPhoneNumber(r.phoneNumber());
        d.setBio(r.bio());
        d.setGitHubURL(r.githubUrl());
        d.setLinkedInURL(r.linkedInUrl());
        d.setSkills(resolved);
        try { return response(repository.saveAndFlush(d)); }
        catch (DataIntegrityViolationException ex) { throw new ResponseStatusException(HttpStatus.CONFLICT, "Developer data conflicts with existing records", ex); }
    }
}
