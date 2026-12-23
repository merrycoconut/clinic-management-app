package com.src.main.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.src.main.model.Admin;
import com.src.main.service.Service;

import jakarta.validation.Valid;

@RestController
@RequestMapping("${api.path}" + "admin")
public class AdminController {

    @Autowired
    private  Service service;

    @PostMapping
    public ResponseEntity<Map<String, String>> adminLogin(@Valid @RequestBody Admin admin) {
        return service.validateAdmin(admin);
    }
}
