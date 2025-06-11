package com.example.chatappback.rest;

import com.example.chatappback.model.Canal;
import com.example.chatappback.model.User;
import com.example.chatappback.service.CanalService;
import com.example.chatappback.service.InvitationService;
import com.example.chatappback.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/canaux")
@CrossOrigin(origins = "http://172.20.10.4:5173")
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
    public ResponseEntity<Canal> create(@RequestParam Long adminId, @RequestBody Canal canal) {
        User programmateur = userService.getUserById(adminId).orElseThrow();
        canal.setProgrammateur(programmateur);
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


    @GetMapping("/programmateur/{userId}")
    public ResponseEntity<List<Canal>> getCanauxProgrammesParUser(@PathVariable Long userId) {
        User user = userService.getUserById(userId).orElseThrow();
        List<Canal> canaux = canalService.getCanauxProgrammesPar(user);
        return ResponseEntity.ok(canaux);
    }
    @GetMapping("/{id}/expediteur")
    public ResponseEntity<User> getExpediteurCanal(@PathVariable Long id) {
        Optional<Canal> canalOpt = canalService.getCanalById(id); // À adapter selon ton service
        if (canalOpt.isEmpty() || canalOpt.get().getProgrammateur() == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(canalOpt.get().getProgrammateur());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Canal> updateCanal(@PathVariable Long id,
                                             @RequestParam Long adminId,
                                             @RequestBody Canal canalDetails) {
        User programmateur = userService.getUserById(adminId).orElseThrow();
        Optional<Canal> canalOpt = canalService.getCanalById(id);
        if (canalOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Canal existingCanal = canalOpt.get();
        existingCanal.setTitre(canalDetails.getTitre());
        existingCanal.setDescription(canalDetails.getDescription());
        existingCanal.setDateCreation(canalDetails.getDateCreation());
        existingCanal.setHoraire(canalDetails.getHoraire());
        existingCanal.setDuree(canalDetails.getDuree());
        existingCanal.setProgrammateur(programmateur);

        Canal updated = canalService.createCanal(existingCanal); // save() = update ici
        return ResponseEntity.ok(updated);
    }


}
