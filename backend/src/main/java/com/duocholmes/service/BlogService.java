package com.duocholmes.service;

import com.duocholmes.entity.Blog;
import com.duocholmes.exception.RecursoNoEncontradoException;
import com.duocholmes.repository.BlogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BlogService {

	private final BlogRepository blogRepository;

	@Transactional(readOnly = true)
	public List<Blog> listar() {
		return blogRepository.findAll(Sort.by("fechaPublicacion").and(Sort.by("id")));
	}

	@Transactional(readOnly = true)
	public Blog buscarPorId(Long id) {
		return blogRepository.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException("Blog", id));
	}
}
