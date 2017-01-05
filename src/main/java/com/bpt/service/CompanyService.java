package com.bpt.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Company;
import com.bpt.repository.CompanyRepository;

@Service
public class CompanyService {

	@Autowired
	private CompanyRepository companyRepository;


	public Company findById(int id) {
		return companyRepository.findById(id);
	}

	public List<Company> findByCompanyTypeId(int gourpid){
		return companyRepository.findByCompanyTypeId(gourpid);
	}
	
	public List<Company> findAll(){
		return companyRepository.findAll();
	}

	public Company save(Company contract) {
		return companyRepository.save(contract);
	}
	
	public void delete(Company contract) {
		companyRepository.delete(contract);
	}
}
