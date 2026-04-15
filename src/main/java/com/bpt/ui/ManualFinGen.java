package com.bpt.ui;

import java.util.Calendar;
import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;

import com.bpt.fin.integration.InvPostingGenerator;
import com.bpt.fin.integration.PayRecPostingGenerator;
import com.bpt.service.IMOSFinaceDataService;
import com.bpt.service.PlattsFinaceDataService;
import com.vaadin.annotations.Widgetset;
import com.vaadin.server.VaadinRequest;
import com.vaadin.spring.annotation.SpringUI;
import com.vaadin.ui.Button;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.VerticalLayout;
@SuppressWarnings("serial")
@SpringUI(path = "ManualFinGen")
@Widgetset("com.vaadin.v7.Vaadin7WidgetSet")
public class ManualFinGen extends UI {

	@Autowired
	private InvPostingGenerator arapGen;
	@Autowired
	private PayRecPostingGenerator payRecGen;
	@Autowired
	private IMOSFinaceDataService iMOSFinaceDataService;
	@Autowired
	private PlattsFinaceDataService plattsFinaceDataService;
	@Override
	protected void init(VaadinRequest request) {
		// TODO Auto-generated method stub

		VerticalLayout vl = new VerticalLayout();
		
		DateField startDate = new DateField("Start");
		
		DateField endDate = new DateField("End");

		Button arapButton = new Button("Gen ArAp");
		
		Button payRecButton = new Button ("Gen PayRec");
		
		Button genBothDaily = new Button ("Gen Both Daily");
		
		Button imosDaily = new Button ("Gen IMOS Data");
		
		Button plattsDaily = new Button ("Gen platts Data");
		
		arapButton.addClickListener(e->arapGen.process(startDate.getValue(), endDate.getValue()));
		
		payRecButton.addClickListener(e->payRecGen.process(startDate.getValue(), endDate.getValue()));
		
		imosDaily.addClickListener(e->iMOSFinaceDataService.exportIMOSData(startDate.getValue(), endDate.getValue()));
		
		plattsDaily.addClickListener(e->plattsFinaceDataService.getPlattsDate());
		
		genBothDaily.addClickListener(e->{
			
			//selected start date
			Date startSel = startDate.getValue();
			//selected end date
			Date endSel = endDate.getValue();
			
			Date tracer = startSel;
			tracer.setHours(0);
			tracer.setMinutes(0);
			tracer.setSeconds(0);
			
			Calendar cal = Calendar.getInstance();
			cal.setTime(tracer);
			
			while(tracer.compareTo(endSel)<=0) {
				cal.setTime(tracer);
				cal.add(Calendar.DATE, 1);
				
				arapGen.process(tracer, cal.getTime());
				payRecGen.process(tracer, cal.getTime());
				
				tracer = cal.getTime();//increase tracer by 1 day
			}
			
		});
		
		vl.addComponent(startDate);
		vl.addComponent(endDate);
		vl.addComponent(arapButton);
		vl.addComponent(payRecButton);
		vl.addComponent(genBothDaily);
		vl.addComponent(imosDaily);
		vl.addComponent(plattsDaily);
		
		vl.setMargin(true);
		vl.setSpacing(true);
		
		setContent(vl);
	}

}
