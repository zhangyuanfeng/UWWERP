package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.FileTemplate;
import com.bpt.repository.FileTemplateRepository;

@Service
public class FileTemplateService {
	@Autowired
	private FileTemplateRepository fileTemplateRepository;

	public List<FileTemplate> findAll() {
		return fileTemplateRepository.findAll();
	}
}
