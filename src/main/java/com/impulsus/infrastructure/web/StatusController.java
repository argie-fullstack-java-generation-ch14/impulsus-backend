package com.impulsus.infrastructure.web;

import com.impulsus.infrastructure.web.dto.StatusResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/statuses")
public class StatusController {

    @GetMapping
    public List<StatusResponse> list() {
        return StatusCatalog.all();
    }
}
