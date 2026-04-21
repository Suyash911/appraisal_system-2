package com.example.appraisal_system.controller;

import com.example.appraisal_system.dto.HrAssignUserRequest;
import com.example.appraisal_system.dto.HrAssignUserResponse;
import com.example.appraisal_system.dto.HrBootstrapRequest;
import com.example.appraisal_system.service.HrService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/hr")
@CrossOrigin
public class HrController {

    @Autowired
    private HrService hrService;

    @PostMapping("/assign-user")
    public ResponseEntity<?> assignUser(@RequestBody HrAssignUserRequest request) {
        try {
            HrAssignUserResponse response = hrService.assignUser(request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @PostMapping("/bootstrap")
    public ResponseEntity<?> bootstrapHr(@RequestBody HrBootstrapRequest request) {
        try {
            HrAssignUserResponse response = hrService.bootstrapHr(request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }
}
