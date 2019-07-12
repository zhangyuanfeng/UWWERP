package com.bpt.ui.view.physical.Contract.LC;

import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.BLPool;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.User;
import com.bpt.service.BLMappingService;
import com.bpt.service.BLPoolService;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.LCResourceService;
import com.bpt.service.LCService;
import com.bpt.ui.view.report.LCforcast.ExportLCPresentView;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.TextField;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
public class UpdateLCPresent extends Window{

	private LCService lcService;
	
	private LCResourceService lcResourceService;
	
	private BLResourceMappingService bLResourceMappingService;
	
	private BLMappingService blMappingService;
	
	private BLPoolService blPoolService;
	
	private ApplicationContext context;
	
	private Label lcNoValue;
	
	private ComboBox<String> presentationStageValue;
	
	private TextField dhlValue;
	
	private DateField presentationDate;
	
	private TextField presentationCommentValue;
	
	private Button submit;

	private Letterofcredit lc;
	
	private ExportLCPresentView reportView;
	
	public UpdateLCPresent(@Autowired ApplicationContext context){
		super(); // Set window caption
		center();
		
		this.context = context;
		
		lcService = context.getBean(LCService.class);
		
		lcResourceService = context.getBean(LCResourceService.class);
		
		blMappingService = context.getBean(BLMappingService.class);
		
		blPoolService = context.getBean(BLPoolService.class);
		
		bLResourceMappingService = context.getBean(BLResourceMappingService.class);
				
		setCaption(StringConstants.Browse_view);
		setModal(true);
		setWidth("600px");
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-p-15  erp-componentAutoHeight erp-scrollable-y");
		mainLayout.setSpacing(true);
		// mainLayout.setMargin(true);
		setContent(mainLayout);
		
		// 表单布局
		GridLayout gridLayout = new GridLayout(3, 4);
		gridLayout.addStyleName("erp-form");
		mainLayout.addComponents(gridLayout);
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");
		
		Label lcNo = new Label("LC No.");
		lcNo.addStyleName("erp-form-label");
		gridLayout.addComponent(lcNo,0,0);
		
		lcNoValue = new Label();
		lcNoValue.addStyleName("erp-control-label");
		gridLayout.addComponent(lcNoValue,1,0);
		
		Label presentationStage = new Label("Presentation Stage");
		presentationStage.addStyleName("erp-form-label");
		gridLayout.addComponent(presentationStage,0,1);
		
		presentationStageValue = new ComboBox<String>();
		presentationStageValue.addStyleName("erp-control-label");
		presentationStageValue.isEmptySelectionAllowed();
		List<String> presentationStageItems = new ArrayList<>();
		presentationStageItems.add("Submitted at");
		presentationStageItems.add("Clean at");
		presentationStageItems.add("Courier Out");
		presentationStageItems.add("Est submit to bank at");
		presentationStageItems.add("Unable to submit due to import docs unavailable as yet");
		presentationStageItems.add("Others");
		presentationStageValue.setItems(presentationStageItems);
		gridLayout.addComponent(presentationStageValue,1,1);
		
		presentationStageValue.addValueChangeListener(e->{
			if(presentationStageValue.getValue()!=null&&(presentationStageValue.getValue().equals("Est submit to bank at")
					||presentationStageValue.getValue().equals("Submitted at")||
					presentationStageValue.getValue().equals("Clean at"))){
				presentationDate.setVisible(true);
			}else{
				presentationDate.setVisible(false);
			}
		});
		
		presentationDate = new DateField();
		presentationDate.setDateFormat("yyyy-MM-dd");
		gridLayout.addComponent(presentationDate,2,1);
		presentationDate.setVisible(false);
		
		Label dhl = new Label("DHL No");
		dhl.addStyleName("erp-form-label");
		gridLayout.addComponent(dhl,0,2);
		
		dhlValue = new TextField();
		dhlValue.addStyleName("erp-control-label");
		gridLayout.addComponent(dhlValue,1,2);
		
		Label presentationComment = new Label("Comment");
		presentationComment.addStyleName("erp-form-label");
		gridLayout.addComponent(presentationComment,0,3);
		
		presentationCommentValue = new TextField();
		presentationCommentValue.addStyleName("erp-control-label");
		gridLayout.addComponent(presentationCommentValue,1,3);
				
		// 操作Layout
		HorizontalLayout actionLayout = new HorizontalLayout();
		actionLayout.addStyleName("erp-mb-15");
		
		// 提交
		submit = new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-dark");
		
		actionLayout.addComponents(submit);
		
		submit.addClickListener(e -> {
			
			lc.setPresentationStage(presentationStageValue.getValue());
			lc.setDhlNo(dhlValue.getValue());
			
//			if(dhlValue.getValue()!=null) {
//				List<LcResourceMapping> lcResourceMappingList = lcResourceService.findByLetterofcredit(lc);
//				for(LcResourceMapping lcMapping:lcResourceMappingList) {
//					Contractresource resource = lcMapping.getResource();
//					List<Ladingbill> blList = bLResourceMappingService.findBLByResource(resource);
//					for(Ladingbill cbill:blList) {
//						Ladingbill pbill = blMappingService.findParentByChildBL(cbill);
//						if(pbill!=null) {
//							BLPool blPool = blPoolService.findByLadingbill(pbill);
//							if(blPool!=null) {
//								String dhlNo = blPool.getDhlNo();
//								if(dhlNo!=null && dhlNo.equalsIgnoreCase(dhlValue.getValue())) {
//									continue;
//								}else {
//									blPool.setDhlNo(dhlValue.getValue());
//									blPoolService.save(blPool);
//								}
//							}else {
//								blPool = new BLPool();
//								blPool.setLadingbill(pbill);
//								blPool.setOperator(getCurrentUser());
//								blPool.setCreateDate(new Date());
//								blPool.setStatus(ItemEnum.getInstance().BL_LC.getItem());
//								blPool.setDhlNo(dhlValue.getValue());
//								blPoolService.save(blPool);
//							}
//						}
//					}
//				}
//			}
			
			lc.setPresentationComment(presentationCommentValue.getValue());
			if(presentationDate.getValue()!=null){
				lc.setPresentationDate(Date.from(presentationDate.getValue().atStartOfDay().atZone(ZoneId.systemDefault()).toInstant()));
			}
			lc.setUpdateTime(new Date());
			lc.setUpdateBy(getCurrentUser());
			
			lcService.save(lc);
			
			if(reportView!=null){
				reportView.refresh();
			}
			
			close();
		});
		
		mainLayout.addComponents(gridLayout);
		mainLayout.addComponents(actionLayout);
		mainLayout.setComponentAlignment(actionLayout, Alignment.MIDDLE_CENTER);

		setModal(true);
	}
	
	public void initDate(Letterofcredit lc){
		this.lc = lc;
		lcNoValue.setValue(lc.getLcReference());
		if(lc.getPresentationStage()!=null){
			presentationStageValue.setValue(lc.getPresentationStage());
			if(lc.getPresentationStage().equals("Est submit to bank at")||lc.getPresentationStage().equals("Submitted at")||
					lc.getPresentationStage().equals("Clean at")){
				presentationDate.setVisible(true);
				if(lc.getPresentationDate()!=null){
					presentationDate.setValue(lc.getPresentationDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate());
				}
			}
		}
		if(lc.getPresentationComment()!=null){
			presentationCommentValue.setValue(lc.getPresentationComment());
		}
		if(lc.getDhlNo()!=null){
			dhlValue.setValue(lc.getDhlNo());
		}
		
	}
	
	public void intiReport(ExportLCPresentView reportView){
		this.reportView = reportView;
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}