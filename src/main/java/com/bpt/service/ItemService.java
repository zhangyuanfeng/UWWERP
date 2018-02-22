package com.bpt.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.repository.ItemLocalRepository;
import com.bpt.repositorySHARE.ItemRepository;
import com.bpt.util.StringUtils;

@Service
public class ItemService {

	@Autowired
	private ItemRepository itemRepository;
	
	@Autowired
	private ItemLocalRepository itemLocalRepository;

	public List<Item> findAll() {
		return itemRepository.findAll();
	}
	
	public List<Item> findByItemGroup(ItemGroup gourpid) {
		return itemRepository.findByItemGroupOrderBySortDesc(gourpid);
	}
	
	public Item findOne(Integer id) {
		return itemRepository.findOne(id);
	}
	
	public Item findById(Integer id) {
		return itemRepository.findById(id);
	}
	
	public Item findByCommodityName(String name){
		return itemRepository.findByCommodityName(name);
		
	}
	
	public Item findByItemGroupAndName(ItemGroup gourpid, String name) {
		return itemRepository.findByItemGroupAndName(gourpid,name);
	}
	
	public List<Item> findByItemGroupAndNames(ItemGroup gourpid, String ... names) {
		
		return itemRepository.findByItemGroupAndNames(gourpid,names);
		
	}
	
	public List<Item> findByName(String name){
		if (StringUtils.isEmpty(name)) {
			return null;
		}
		
		return itemRepository.findByName(StringUtils.trimSpaces(name).toLowerCase());
	}

	public Item findByItemName(String name,Integer groupId){
		if (StringUtils.isEmpty(name)) {
			return null;
		}
		
		return itemRepository.findByItemName(StringUtils.trimSpaces(name).toLowerCase(),groupId);
	}
	
	public Item save(Item contract) {
		itemLocalRepository.save(contract);
		return itemRepository.save(contract);
	}

	public void delete(Item contract) {
		itemLocalRepository.delete(contract);
		itemRepository.delete(contract);
	}
	
	public List<Item> queryByCondition(String condition) {
		if (StringUtils.isEmpty(condition)) {
			return new ArrayList<Item>();
		}

		return itemRepository.queryByCondition(condition.toLowerCase());
	}
	
	public List<Item> queryByGroupAndCondition(Integer itemGroupId, String condition) {
		if (StringUtils.isEmpty(condition)) {
			return new ArrayList<Item>();
		}

		return itemRepository.queryByGroupAndCondition(itemGroupId, condition.toLowerCase());
	}
	
	public List<Item>  findByGroup(Integer groupId){
		return itemRepository.findByGroup(groupId);
	}
	
}
