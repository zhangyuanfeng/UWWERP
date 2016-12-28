package com.bpt.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.User;
import com.bpt.repository.UserRepository;

@Service
public class UserService {

	@Autowired
	private UserRepository userRepository;


	public User findById(Integer id) {
		return userRepository.findById(id);
	}

	public User findByNameAndPassword(String usrid, String password) {
		return userRepository.findByUseridAndPassword(usrid, password);
	}

	public List<User> findAll() {
		return userRepository.findAll();
	}

	public User save(User user) {
		return userRepository.save(user);
	}
	
	public void delete(User user) {
		userRepository.delete(user);
	}
}
