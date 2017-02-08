package com.bpt.service;
 
import java.util.ArrayList;
import java.util.List;
 
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
 
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
 
import com.bpt.entity.Item;
import com.bpt.entity.PriceComponentDetail;
import com.bpt.repository.ItemRepository;
import com.bpt.repository.PriceComponentDetailRepository;
import com.bpt.util.Condition;
import com.bpt.util.StringUtils;

@Service
public class PriceComponentDetailService {

	@Autowired
	private PriceComponentDetailRepository priceComponentDetailRepository;
	
    @Autowired
    private ItemRepository itemRepository;

	public PriceComponentDetail findById(Integer id) {
		return priceComponentDetailRepository.findById(id);
	}
	
	public PriceComponentDetail findByComponentName(String name) {
		return priceComponentDetailRepository.findByComponentName(name);
	}
	
	public List<PriceComponentDetail> findAll() {
		return priceComponentDetailRepository.findAll();
	}
	
	public List<PriceComponentDetail> findByComponentType(Item priceType){
		return priceComponentDetailRepository.findByComponentType(priceType);
	}

	public PriceComponentDetail save(PriceComponentDetail contract) {
		return priceComponentDetailRepository.save(contract);
	}

	public void delete(PriceComponentDetail contract) {
		priceComponentDetailRepository.delete(contract);
	}
	
	public List<PriceComponentDetail> queryByCondition(List<Condition> conditionList) {
        return priceComponentDetailRepository.findAll();
	}
       
        public PriceComponentDetail findOne(Integer id){
            return priceComponentDetailRepository.findOne(id);
        }
        
        public List<Item> find(Integer gourpid){
            return  itemRepository.findByGroup(gourpid);
        }	
}
