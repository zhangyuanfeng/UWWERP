package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.PriceIndex;
import com.bpt.entity.PriceIndexUser;
import com.bpt.entity.User;
import com.bpt.repository.PriceIndexUserRepository;

@Service
public class PriceIndexUserService {
	
	@Autowired
	private PriceIndexUserRepository priceIndexUserRepository;
	
	public List<PriceIndex> getPriceIndexByUser(User user){
		return priceIndexUserRepository.getPriceIndexByUser(user);
	}
	
	public void replacePriceIndexByUser(User user,List<PriceIndex> indexList) {
		
		priceIndexUserRepository.deleteByUser(user);
		
		for(PriceIndex index:indexList) {
			PriceIndexUser usrIndex = new PriceIndexUser();
			usrIndex.setUser(user);
			usrIndex.setPriceIndex(index);
			priceIndexUserRepository.save(usrIndex);
		}
	}

}
