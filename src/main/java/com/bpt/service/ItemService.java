package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.repository.ItemRepository;

@Service
public class ItemService {

	@Autowired
	private ItemRepository itemRepository;

	public List<Item> findAll() {
		return itemRepository.findAll();
	}
	
	public List<Item> findAll() {
		return itemRepository.findAll();
	}

	public List<Item> findByItemGroup(ItemGroup gourpid) {
		return itemRepository.findByItemGroup(gourpid);
	}
	
	public Item findOne(Integer id) {
		return itemRepository.findOne(id);
	}
	
	public Item findById(Integer id) {
		return itemRepository.findById(id);
	}
	
	public Item findByName(String name){
		return itemRepository.findByName(name);
	}

	public Item save(Item contract) {
		return itemRepository.save(contract);
	}

	public void delete(Item contract) {
		itemRepository.delete(contract);
	}
	
	public List<Item> queryByCondition(String condition) {
		return itemRepository.queryByCondition(condition);
	}
}
