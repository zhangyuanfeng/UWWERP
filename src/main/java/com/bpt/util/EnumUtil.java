package com.bpt.util;

import javax.annotation.PostConstruct;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Service;

import com.bpt.entity.ItemGroup;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.constant.LCStatus;
import com.constant.TRStatus;
@Service
public class EnumUtil implements ApplicationContextAware{

	@Autowired
	private ItemService is;
	@Autowired
	private ItemGroupService igs;
	@Autowired
	private ApplicationContext context;
	
	public int getId(Object val){
		int ret = -1;
		if(val instanceof LCStatus){
			ItemGroup ig = igs.findByName("L/C Status");
			ret = is.findByItemGroupAndName(ig, ((LCStatus) val).getName()).getId();
		}
		if(val instanceof TRStatus){
			ItemGroup ig = igs.findByName("TR Status");
			ret = is.findByItemGroupAndName(ig, ((TRStatus) val).getName()).getId();
		}
		
		return ret;
	}

	@Override
	public void setApplicationContext(ApplicationContext arg0) throws BeansException {
		// TODO Auto-generated method stub
		
	}

	@PostConstruct
	public void post(){
		setApplicationContext(context);
	}
}
