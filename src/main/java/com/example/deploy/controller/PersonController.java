package com.example.deploy.controller;

import com.example.deploy.dto.PersonRequestDto;
import com.example.deploy.model.PersonDynamo;
import com.example.deploy.service.PersonServiceDynamo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;


@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PersonController {
    private final PersonServiceDynamo personServiceDynamo;

    @PutMapping
    public ResponseEntity<Map<String, Object> > updatePerson(@Valid @RequestBody PersonRequestDto request) {
        PersonDynamo person = new PersonDynamo();
        person.setId(request.getId());
        person.setName(request.getName());
        person.setEmail(request.getEmail());

        PersonDynamo updated = personServiceDynamo.update(person);
        return ResponseEntity.ok(Map.of(
                "message", "Usuario actualizado con éxito (Spring Boot)",
                "technology", "Java",
                "data", updated
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object> > deletePerson(@PathVariable String id) {
        personServiceDynamo.delete(id);

        return ResponseEntity.ok(Map.of(
                "message", "Usuario eliminado con éxito",
                "id_eliminado", id
        ));
    }
}
