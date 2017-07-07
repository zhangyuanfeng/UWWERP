package com.bpt.ui;

import org.activiti.engine.RepositoryService;
import org.activiti.engine.repository.ProcessDefinition;
import org.springframework.beans.factory.annotation.Autowired;

import com.bpt.service.ItemService;
import com.constant.ItemEnum;
import com.mysql.jdbc.exceptions.jdbc4.MySQLIntegrityConstraintViolationException;
import com.vaadin.annotations.Theme;
import com.vaadin.server.VaadinRequest;
import com.vaadin.spring.annotation.SpringUI;
import com.vaadin.ui.Button;
import com.vaadin.ui.Label;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
@SuppressWarnings("serial")
@Theme("steward")
@SpringUI(path = "Test")
public class TestOutputUI extends UI {

	@Autowired
	private ItemService itemSerice;
	@Autowired
	private RepositoryService rs;
	
	protected void init(VaadinRequest request) {
		// TODO Auto-generated method stub
		
		VerticalLayout vl = new VerticalLayout();
		vl.addComponent(new Label("Test Show"));
		Button b = new Button("List");
		b.addClickListener(e->click());
	
		
		TextField tf = new TextField();
		
		Button c = new Button("Cancel");
		c.addClickListener(e->Cancel(tf.getValue()));
	
		vl.addComponent(tf);
		vl.addComponent(c);
		
		vl.addComponent(b);
		
		setContent(vl);
		
	}
	public void click(){

		System.out.println(ItemEnum.getInstance().COST_TYPE_PROVISIONAL.getId());
		System.out.println(ItemEnum.getInstance().COST_TYPE_FINAL.getId());
		System.out.println(ItemEnum.getInstance().COST_TYPE_PROVISIONAL.getId());
//		String latestDeploymentId = rs.createDeploymentQuery().orderByDeploymenTime().desc().list().get(0).getId();
//		
//		for(ProcessDefinition d :rs.createProcessDefinitionQuery().list()){
//			System.out.println(d.getName()+"|"+d.getVersion()+"|"+d.getDeploymentId());
//			if(!d.getDeploymentId().equals(latestDeploymentId)){
//				try{
//					Cancel(d.getDeploymentId());
//				}catch(Exception e){
//					System.out.println("Deployment Not cancelled "+d.getDeploymentId());
//				}
//			}
//		}
//		
	}
	private void Cancel(String deploymentId){
//		rs.deleteDeployment(deploymentId);
	}

}
