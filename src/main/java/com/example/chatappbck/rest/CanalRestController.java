package com.example.chatappbck.rest;

import com.example.chatappbck.model.Canal;
import com.example.chatappbck.model.User;
import com.example.chatappbck.service.CanalService;
import com.example.chatappbck.service.InvitationService;
import com.example.chatappbck.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/canaux")
@CrossOrigin(origins = "http://localhost:5173")
public class CanalRestController {

    @Autowired
    private CanalService canalService;

    @Autowired
    private InvitationService invitationService;

    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<List<Canal>> getAll() {
        return ResponseEntity.ok(canalService.getAllCanaux());
    }

    @PostMapping
    public ResponseEntity<Canal> create(@RequestBody Canal canal) {
        return ResponseEntity.ok(canalService.createCanal(canal));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        canalService.deleteCanal(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Canal> getCanal(@PathVariable Long id) {
        return canalService.getCanalById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/participant/{userId}")
    public ResponseEntity<List<Canal>> getCanauxAcceptes(@PathVariable Long userId) {
        User user = userService.getUserById(userId).orElseThrow();
        List<Canal> canaux = invitationService.getCanauxAcceptesParUser(user);
        return ResponseEntity.ok(canaux);
    }
}
