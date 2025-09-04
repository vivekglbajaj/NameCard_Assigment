package com.vivek.Assignement.controller;


import com.vivek.Assignement.Entity.Note;
import com.vivek.Assignement.repository.NoteRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*") // adjust in production
public class NoteController {

    private final NoteRepository repo;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    public NoteController(NoteRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of("ok", true);
    }

    @GetMapping("/notes")
    public List<Note> all() {
        return repo.findAll();
    }

    @PostMapping("/notes")
    public Note create(@RequestBody Note note) {
        note.setId(null);
        note.setShareId(null);
        return repo.save(note);
    }

    @GetMapping("/notes/{id}")
    public Note one(@PathVariable Long id) {
        return repo.findById(id).orElseThrow();
    }

    @PutMapping("/notes/{id}")
    public Note update(@PathVariable Long id, @RequestBody Note payload) {
        Note note = repo.findById(id).orElseThrow();
        if (payload.getTitle() != null) note.setTitle(payload.getTitle());
        if (payload.getContent() != null) note.setContent(payload.getContent());
        return repo.save(note);
    }

    @DeleteMapping("/notes/{id}")
    public void delete(@PathVariable Long id) {
        repo.deleteById(id);
    }

    @PostMapping("/notes/{id}/share")
    public Map<String, Object> share(@PathVariable Long id) {
        Note note = repo.findById(id).orElseThrow();
        if (note.getShareId() == null) {
            note.setShareId(UUID.randomUUID().toString());
            repo.save(note);
        }
        String url = baseUrl + "/api/share/" + note.getShareId();
        return Map.of("shareUrl", url);
    }

    @DeleteMapping("/notes/{id}/share")
    public void revoke(@PathVariable Long id) {
        Note note = repo.findById(id).orElseThrow();
        note.setShareId(null);
        repo.save(note);
    }

    @GetMapping("/share/{shareId}")
    public Note getShared(@PathVariable String shareId) {
        return repo.findByShareId(shareId).orElseThrow();
    }
}

