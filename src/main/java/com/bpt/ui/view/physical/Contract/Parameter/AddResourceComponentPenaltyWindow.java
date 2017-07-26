package com.bpt.ui.view.physical.Contract.Parameter;

import java.math.BigDecimal;
import java.text.DecimalFormat;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.ResourceComponent;
import com.bpt.entity.ResourceComponentPenalty;
import com.bpt.service.ResourceComponentPenaltyService;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.constant.StringConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.TextField;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class AddResourceComponentPenaltyWindow extends Window{
	
	private TextField greaterThanValue;
	private TextField lessThanValue;
	private TextField detailValue;
	private Button saveBtn;
	
	private ResourceComponent resourceComponent;
	private ResourceComponentPenalty resourceComponentPenalty;
	
	@Autowired
	private ResourceComponentPenaltyService  resourceComponentPenaltyService;
	
	@PostConstruct
	public void init(){
		initUI();
		initEvent();
	}

	private void initUI(){
		setCaption(StringConstants.ADD);
		setModal(true);
		center();
		
		Panel panel=new Panel();
		setContent(panel);
		
		//主布局
		VerticalLayout mainlayout=new VerticalLayout();
		mainlayout.setMargin(true);
		mainlayout.setSpacing(true);
		panel.setContent(mainlayout);

		//表格布局
		GridLayout grid=buildGrid();
		mainlayout.addComponent(grid);
		
		//保存按钮
		saveBtn = new Button(StringConstants.SAVE);
		saveBtn.addStyleName("erp-btn erp-primary");
		mainlayout.addComponent(saveBtn);
		mainlayout.setComponentAlignment(saveBtn, Alignment.MIDDLE_CENTER);
		
	}
	
	private void initEvent(){
		
		greaterThanValue.addValueChangeListener(e -> {
			try {
				greaterThanValue.validate();
				saveBtn.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				greaterThanValue.setValidationVisible(true);
				saveBtn.setEnabled(false);
			}
		});
		
		lessThanValue.addValueChangeListener(e -> {
			try {
				lessThanValue.validate();
				saveBtn.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				lessThanValue.setValidationVisible(true);
				saveBtn.setEnabled(false);
			}
		});
		
		saveBtn.addClickListener(e->{
			//判断必输
			if(!judge()){
				return;
			}
						
			//新增
			if(resourceComponentPenalty==null){
				ResourceComponentPenalty resourceComponentPenaltyy=new ResourceComponentPenalty();	
				
				resourceComponentPenaltyy.setResourceComponent(resourceComponent);
				
				if(!greaterThanValue.getValue().equals("")){				
				     resourceComponentPenaltyy.setGreaterThan(new BigDecimal(greaterThanValue.getValue()));
				}
				if(!lessThanValue.getValue().equals("")){
				    resourceComponentPenaltyy.setLessThan(new BigDecimal(lessThanValue.getValue()));
				}
				resourceComponentPenaltyy.setDetail(detailValue.getValue());
				resourceComponentPenaltyService.save(resourceComponentPenaltyy);				
			}else{//编辑
				if(!greaterThanValue.getValue().equals("")){				
				    resourceComponentPenalty.setGreaterThan(new BigDecimal(greaterThanValue.getValue()));
				}else{
					resourceComponentPenalty.setGreaterThan(null);
				}
				if(!lessThanValue.getValue().equals("")){	
				    resourceComponentPenalty.setLessThan(new BigDecimal(lessThanValue.getValue()));
		        }else{
					 resourceComponentPenalty.setLessThan(null);
		        }
				resourceComponentPenalty.setDetail(detailValue.getValue());
				resourceComponentPenaltyService.save(resourceComponentPenalty);				
			}
			saveAfter();			
		});
	}
	
	public void initData(ResourceComponent resourceComponent,ResourceComponentPenalty resourceComponentPenalty){
		this.resourceComponent=resourceComponent;
		this.resourceComponentPenalty=resourceComponentPenalty;
		
		DecimalFormat decimalFormat = new DecimalFormat("##,###,###,##0.00");
		
		//判断是否为空，空为新增，不空为编辑,需带出数值
		if(resourceComponentPenalty!=null){
			
			if(resourceComponentPenalty.getGreaterThan()!=null){
			    greaterThanValue.setValue(decimalFormat.format(resourceComponentPenalty.getGreaterThan()));
			}
			if(resourceComponentPenalty.getLessThan()!=null){
			    lessThanValue.setValue(decimalFormat.format(resourceComponentPenalty.getLessThan()));
			}
			detailValue.setValue(resourceComponentPenalty.getDetail());			
		}
				
	}
	
	//判断输入项
	public boolean judge(){
		//两者至少有一个不能为空
		if(greaterThanValue.getValue().equals("")&&lessThanValue.getValue().equals("")){
			NotificationUtil.error(StringConstants.GREATERTHAN_OR_LESSTHAN_CAN_NOT_BE_NULL_AT_LEAST);
			return false;
		}
		
		//两者都不为空时，判断大小是否合逻辑(greaterthan是否大于LessThan)
		if(!greaterThanValue.getValue().equals("") && !lessThanValue.getValue().equals("")){
			 if(new BigDecimal(greaterThanValue.getValue()).compareTo(new BigDecimal(lessThanValue.getValue()))>0){
				 NotificationUtil.error(StringConstants.GREATERTHAN_VALUE_CAN_NOT_BE_GIGGER_THAN_LESSTHAN_VALUE);
				 return false;
			 }			
		}
				
		if(detailValue.getValue().equals("")){
			NotificationUtil.error(StringConstants.DETAIL_CAN_NOT_BE_NULL);
			return false;
		}
		
		return true;
		
	}
	
	public void saveAfter(){
		close();		
	}
	
	public GridLayout buildGrid(){
		GridLayout grid=new GridLayout(2,3);
		grid.setSpacing(true);
		
		Label greaterThanLabel=new Label(StringConstants.GREATER_THAN);
		greaterThanLabel.addStyleName("erp-form-label");
		greaterThanValue = new TextField();
		greaterThanValue.addStyleName("erp-form-control");
		greaterThanValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The GreaterThan Value is a BigDecimal and has 1-3 decimal places."));
		grid.addComponent(greaterThanLabel, 0, 0);
		grid.addComponent(greaterThanValue, 1, 0);
			
		Label lessThanlabel=new Label(StringConstants.LESS_THAN);
		lessThanlabel.addStyleName("erp-form-label");
		lessThanValue = new TextField(); 
		lessThanValue.addStyleName("erp-form-control");
		lessThanValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The LessThan Value is a BigDecimal and has 1-3 decimal places."));
		grid.addComponent(lessThanlabel, 0, 1);
		grid.addComponent(lessThanValue, 1, 1);
						
		Label detailLabel=new Label(StringConstants.DETAIL);
		detailLabel.addStyleName("erp-form-label");
		detailValue = new TextField();
		detailValue.addStyleName("erp-form-control");
		detailValue.setRequired(true);
		detailValue.setRequiredError(StringConstants.DETAIL_CAN_NOT_BE_NULL);
		detailValue.addValidator(new StringLengthValidator("The Detail must be 1-50 characters.", 1, 20, false));
		detailValue.setImmediate(true);
		grid.addComponent(detailLabel, 0, 2);
		grid.addComponent(detailValue, 1, 2);		
		return grid;
		
	}
	
}
