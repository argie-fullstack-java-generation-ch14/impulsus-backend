package com.impulsus.infrastructure.web;

import com.impulsus.infrastructure.web.dto.CategoryResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    @GetMapping
    public List<CategoryResponse> list() {
        return CategoryCatalog.all();
    }
}
