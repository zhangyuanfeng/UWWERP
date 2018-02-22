package com.bpt.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.ItemGroup;
import com.bpt.repository.ItemGroupLocalRepository;
import com.bpt.repositorySHARE.ItemGroupRepository;
import com.bpt.util.StringUtils;

@Service
public class ItemGroupService {
	
	@Autowired
	private ItemGroupRepository itemGroupRepository;
	
	@Autowired
	private ItemGroupLocalRepository itemGroupLocalRepository;
	
	public List<ItemGroup> findAll() {
		return itemGroupRepository.findAll();
	}
   
	public List<ItemGroup> queryByCondition(String condition){
		if (StringUtils.isEmpty(condition)) {
			return new ArrayList<ItemGroup>();
		}
		
		return itemGroupRepository.queryByCondition(condition);
	}
	
	public void save(ItemGroup itemGroup){
		itemGroupLocalRepository.save(itemGroup);
		itemGroupRepository.save(itemGroup);
	}
	
	public ItemGroup findByName(String groupName){
		if (StringUtils.isEmpty(groupName)) {
			return null;
		}
		
		return itemGroupRepository.findByGroupName(StringUtils.trimSpaces(groupName));		
	}
   
	public ItemGroup findById(Integer id){
		return itemGroupRepository.findOne(id);
	}
	
	public void delete(ItemGroup itemGroup){
		itemGroupLocalRepository.delete(itemGroup);
		itemGroupRepository.delete(itemGroup);
	}
} 
