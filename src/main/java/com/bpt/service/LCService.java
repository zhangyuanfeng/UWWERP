package com.bpt.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Item;
import com.bpt.entity.Letterofcredit;
import com.bpt.repository.LCRepository;

@Service
public class LCService {

	@Autowired
	private LCRepository lcRepository;

	public Letterofcredit findById(Integer id) {
		return lcRepository.findById(id);
	}

	public String findLcReferenceById(Integer id) {
		// return lcRepository.findLcReferenceById(id);
		return lcRepository.findById(id).getLcReference();
	}

	public List<Letterofcredit> findByStatus(Item status) {
		return lcRepository.findByStatus(status);
	}

	public Letterofcredit save(Letterofcredit lc) {
		return lcRepository.save(lc);
	}

	public void delete(Letterofcredit lc) {
		lcRepository.delete(lc);
	}

	public List<Letterofcredit> findAll() {
		return lcRepository.findAll();
	}
}
