package com.duocholmes.controller;

import com.duocholmes.entity.Blog;
import com.duocholmes.service.BlogService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/blogs")
@RequiredArgsConstructor
public class BlogController {

	private final BlogService blogService;

	@GetMapping
	public List<Blog> listar() {
		return blogService.listar();
	}

	@GetMapping("/{id}")
	public Blog obtener(@PathVariable Long id) {
		return blogService.buscarPorId(id);
	}
}
