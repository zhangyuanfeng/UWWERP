package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Contract;
import com.bpt.entity.Item;
import com.bpt.entity.Loi;
import com.bpt.repository.LoiRepository;

@Service
public class LoiService {
	@Autowired
	private LoiRepository loiRepository;

	public List<Loi> findAll() {
		return loiRepository.findAll();
	}

	public List<Loi> findByStatus(Item status) {
		return loiRepository.findByStatus(status);
	}
	
	public Loi findById(Integer id) {
		return loiRepository.findById(id);
	}

	public Loi save(Loi loi) {
		return loiRepository.save(loi);
	}

	public List<Loi> findByContract(Contract contract) {
		return loiRepository.findByContract(contract);
	}
}
