package com.vs.customer.controller;


import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.time.ZonedDateTime;

@RestController
class HealthcheckController {

    // Your solution

    @GetMapping(value = "/healthcheck")
    public void healthcheck() {
        return;
    }

    @PutMapping(value = "/healthcheck")
    @ResponseStatus(code= HttpStatus.NOT_FOUND)
    public int healthcheckPut() {
        return 405;
    }

    @PostMapping(value = "/healthcheck")
    public int healthcheckPost() {
        return 405;
    }


    @DeleteMapping(value = "/healthcheck")
    public int healthcheckDelete() {
        return 405;
    }

}
