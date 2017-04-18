package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.ResourcePriceQpAmend;
import com.bpt.repository.ResourcePriceQpAmendRepository;

/**
 * 
 * @author zhangxiuzhi
 *
 */
@Service
public class ResourcePriceQpAmendService {
	
	@Autowired
	private ResourcePriceQpAmendRepository resourcePriceQpAmendRepository;
	
	public ResourcePriceQpAmend save(ResourcePriceQpAmend resourcePriceQpAmend){
		return this.resourcePriceQpAmendRepository.saveAndFlush(resourcePriceQpAmend);
	}
	
	/**
	 * 批量存储price QP信息
	 * @param entitis
	 * @return
	 */
	public List<ResourcePriceQpAmend> save(Iterable<ResourcePriceQpAmend> entities){
		return this.resourcePriceQpAmendRepository.save(entities);
	}
	
	public void delete(int id){
		this.resourcePriceQpAmendRepository.delete(id);
	}
	
	public void delete(Iterable<ResourcePriceQpAmend> entities){
		this.resourcePriceQpAmendRepository.delete(entities);
	}
	
	public ResourcePriceQpAmend findOne(int id){
		return this.resourcePriceQpAmendRepository.findOne(id);
	}
	
	/**
	 * 根据id查询所有的qp信息
	 * @param priceId
	 * @return
	 */
	public List<ResourcePriceQpAmend> findByPriceId(int priceId){
		return resourcePriceQpAmendRepository.findByPriceId(priceId);
	}
	
	/**
	 * 根据resourceId 删除所有的price QP信息
	 * @param contractid
	 */
	public void deleteByResourceId(int resourceId){
		resourcePriceQpAmendRepository.deleteByResourceId(resourceId);
	}
	

}
