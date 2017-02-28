package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.FileTemplate;

@Repository
public interface FileTemplateRepository extends CrudRepository<FileTemplate, Integer> {

	public List<FileTemplate> findAll();
}
