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
import com.bpt.repositorySHARE.ItemRepository;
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

	
	public PriceComponentDetail findByComponentNameAndType(String name,Item item) {
		return priceComponentDetailRepository.findByComponentNameAndComponentType(name,item);
	}
	
	public List<PriceComponentDetail> findAll() {
		return priceComponentDetailRepository.findAll();
	}
	
	public List<PriceComponentDetail> findByComponentType(Item priceType){
		return priceComponentDetailRepository.findByComponentType(priceType);
	}
	
	public List<PriceComponentDetail> findByPriceType(Item priceType){
		return priceComponentDetailRepository.findByComponentType(priceType);
	}
	public List<PriceComponentDetail> findByComponentDetail(String componentDetail){
		return priceComponentDetailRepository.findByComponentDetail(componentDetail);
	}

	public PriceComponentDetail save(PriceComponentDetail contract) {
		return priceComponentDetailRepository.save(contract);
	}

	public void delete(PriceComponentDetail contract) {
		priceComponentDetailRepository.delete(contract);
	}
	
	public List<PriceComponentDetail> queryByCondition(List<Condition> conditionList) {
        return priceComponentDetailRepository.findAll(new Specification<PriceComponentDetail>(){

           @Override
           public Predicate toPredicate(Root<PriceComponentDetail> root, CriteriaQuery<?> query, CriteriaBuilder cb) {

               // 条件集合
               List<Predicate> predicateList = new ArrayList<Predicate>();
               // 其他条件
               for (Condition condition : conditionList) {
                   // 获取范围类型
                   int scopeType = condition.getScopeType();
                   if (scopeType == 4)  {// 4：等于（整形、浮点型）或者包含于（字符型）
                       int dataType = condition.getDataType();
                       String str = condition.getStrList().get(0);
                       if(dataType==1){
                           Predicate codePredicate = cb.like(root.get("id"), "%" + new Integer(str) + "%");
                           predicateList.add(codePredicate);
                       }
                       if(dataType==3){// 3 字符
                           Predicate componentNamePredicate = cb.like(cb.lower(root.get("componentName")),
                                   "%" + StringUtils.trimSpaces(str).toLowerCase()+ "%");
                           Predicate componentDetailPredicate = cb.like(cb.lower(root.get("componentDetail")),
                                   "%" + StringUtils.trimSpaces(str).toLowerCase()+ "%");
                           
                           predicateList.add(cb.or(componentNamePredicate,componentDetailPredicate));
                       }

                   }
               }    
               // 返回特殊条件组合
               Predicate[] pre = new Predicate[predicateList.size()];
               // 排序
               //Order order = cb.desc(root.get("id"));
               
               return query.where(predicateList.toArray(pre)).getRestriction();
           }
            
        });
   }
       
    public PriceComponentDetail findOne(Integer id){
        return priceComponentDetailRepository.findOne(id);
    }
    
    public List<Item> find(Integer gourpid){
        return  itemRepository.findByGroup(gourpid);
    }	
    
    public Integer countByComponentType(Item priceType){
		return priceComponentDetailRepository.countByComponentType(priceType);
	}
}
