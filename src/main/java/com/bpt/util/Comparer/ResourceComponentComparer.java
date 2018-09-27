package com.bpt.util.Comparer;

import java.util.Comparator;

import com.bpt.entity.ResourceComponent;

public class ResourceComponentComparer implements Comparator<ResourceComponent>{

	@Override
	public int compare(ResourceComponent arg0, ResourceComponent arg1) {
		// TODO Auto-generated method stub
		int arg0Type = arg0.getPriceComponent().getComponentType().getId().intValue();
		int arg1Type = arg1.getPriceComponent().getComponentType().getId().intValue();
		if(arg0Type > arg1Type){
			return 1;
		}
		if(arg0Type < arg1Type){
			return -1;
		}
		Integer arg0sort = arg0.getPriceComponent().getSort();
		Integer arg1sort = arg1.getPriceComponent().getSort();
		if(arg0sort!=null&&arg1sort!=null){
			if(arg0sort.intValue() >= arg1sort.intValue()){
				return 1;
			}else{
				return -1;
			}
		}
		if(arg0sort == null && arg1sort!=null){
			return -1;
		}else{
			return 1;
		}
	}

}
