package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.ItemGroup;
import com.bpt.repository.ItemGroupRepository;

@Service
public class ItemGroupService {
	
	@Autowired
	private ItemGroupRepository itemGroupRepository;
	
	public List<ItemGroup> findAll() {
		return itemGroupRepository.findAll();
	}
   
	public List<ItemGroup> queryByCondition(String condition){
		return itemGroupRepository.queryByCondition(condition);
	}
	
	public void save(ItemGroup itemGroup){
		itemGroupRepository.save(itemGroup);
	}
	
	public ItemGroup findByName(String groupName){
		return itemGroupRepository.findByGroupName(groupName);		
	}
   
	public ItemGroup findById(Integer id){
		return itemGroupRepository.findOne(id);
	}
	
	public void delete(ItemGroup itemGroup){
		itemGroupRepository.delete(itemGroup);
	}
} 
