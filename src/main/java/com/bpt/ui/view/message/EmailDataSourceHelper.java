package com.bpt.ui.view.message;

import java.io.ByteArrayOutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.configuration.ApplicationConfiguration;
import com.bpt.entity.Commodity;
import com.bpt.entity.CommodityTypicalValue;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.DisportDeclaration;
import com.bpt.entity.EmailLog;
import com.bpt.entity.Item;
import com.bpt.entity.Port;
import com.bpt.entity.ResourceComponent;
import com.bpt.service.CommodityService;
import com.bpt.service.CommodityTypicalValueService;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.DisportDeclarationService;
import com.bpt.service.EmailLogService;
import com.bpt.service.FtpService;
import com.bpt.ui.view.message.SendEmailWindow.EmailDataSource;
import com.bpt.util.FormatUtil;
import com.bpt.util.NotificationUtil;
import com.constant.ItemEnum;

@Component
public class EmailDataSourceHelper {

	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private CommodityTypicalValueService commodityTypicalValueService;
	@Autowired
	private ContractEventFileService contractEventFileService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private DisportDeclarationService disportDeclarationService;
	@Autowired
	private EmailLogService emailLogService;
	@Autowired
	private FtpService ftpService;
	@Autowired
	private ApplicationConfiguration applicationConfiguration;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private CommodityService commodityService;
	@Autowired	
	private ContractPaymentDetailService contractPaymentDetailService;
	@Autowired	
	private ContractInvoiceService contractInvoiceService;
	
	
	private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

	// 用于意向、合同中的资源，同船的放到一起
	public EmailDataSource buildEmailDataSource(Contractresource resource) {
		
		List<ContractShipmentEvent> events = contractShipmentEventService.findByContractresourceAndEventId(resource,
				ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem());
		String vessel = events.size() == 0 ? "" : events.get(0).getVessel().getName();

		//
		List<Contractresource> sameShipResources = contractresourceService.findSameVesselResourceByResource(resource);

		return new EmailDataSource() {

			@Override
			public String getSubjetct() {
				StringBuffer buffer = new StringBuffer();
				// 标题
				buffer.append("【资源邮件】 新增资源：");
				// 船名，如果有
				if (!vessel.equals("")) {
					buffer.append(vessel);
					buffer.append("	");
				}

				for (Contractresource sameShipResource : sameShipResources) {
					Commodity commodity = commodityService.findById(sameShipResource.getCommodityId());
					// 商品
					buffer.append(commodity.getCnName());
					// 资源号
					buffer.append("/");
					buffer.append(sameShipResource.getResourceRef());
					buffer.append("; ");
				}

				int index = buffer.lastIndexOf(";");
				buffer.replace(index, index + 1, "");

				return buffer.toString();
			}

			@Override
			public List<String> getContent() {

				List<String> content = new ArrayList<>();

				for (Contractresource sameShipResource : sameShipResources) {
					Commodity commodity = commodityService.findById(sameShipResource.getCommodityId());
					// 资源号
					content.add("1.资源编号：" + sameShipResource.getResourceRef());
					// 船舶名称
					content.add("2.船舶名称：" + vessel);
					// 货物名称
					content.add("3.货物名称：" + commodity.getName() + "	"
							+ commodity.getCnName());
					// 典型值
					List<CommodityTypicalValue> typicalValues = commodityTypicalValueService
							.findByCommodity(commodity);
					StringBuffer typicalValueBuffer = new StringBuffer();
					for (CommodityTypicalValue typicalValue : typicalValues) {
						typicalValueBuffer.append(typicalValue.getPriceComponent().getComponentName());
						typicalValueBuffer.append(": ");
						typicalValueBuffer.append(typicalValue.getStandardValue());
						typicalValueBuffer.append("; ");
					}
					content.add("4.典型数值：" + typicalValueBuffer.toString());
					// 货物重量
					StringBuffer weight = new StringBuffer();
					weight.append("5.货物重量：");
					weight.append(FormatUtil.formatBigDecimal(sameShipResource.getQuantity()));
					weight.append(sameShipResource.getUint().getName());
					weight.append("(");
					// 如果相等
					if (resource.getToleranceMinus().compareTo(sameShipResource.getTolerancePlus()) == 0) {
						weight.append("+/-");
						weight.append(sameShipResource.getTolerancePlus().toString());
					} else {
						weight.append("+");
						weight.append(sameShipResource.getTolerancePlus().toString());
						weight.append("%/-");
						weight.append(sameShipResource.getToleranceMinus().toString());
					}

					weight.append("%)");
					content.add(weight.toString());
					// 装货港口
					content.add("6.装货港口：" + sameShipResource.getLoadPort().getName());
					// 卸货港口
					content.add("7.卸货港口：" + sameShipResource.getDischargingPort().getName());
					// 预计船期
					SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
					StringBuffer vesselDate = new StringBuffer("8.预计船期：");

					if (sameShipResource.getLaycanStartDate() != null && sameShipResource.getLaycanEndDate() != null) {
						// 优先取Laycan
						vesselDate.append("Laycan ");
						vesselDate.append(dateFormat.format(sameShipResource.getLaycanStartDate()) + "	to	"
								+ dateFormat.format(sameShipResource.getLaycanEndDate()));
					} else if (sameShipResource.getLatestShipmentDate() != null) {
						// 最晚装期
						vesselDate.append("Latest Shipment ");
						vesselDate.append(dateFormat.format(sameShipResource.getLatestShipmentDate()));
					}else if (sameShipResource.getLatestArrivalPeriodDate() != null) {
						// 最晚装期
						vesselDate.append("Latest Arrival ");
						vesselDate.append(dateFormat.format(sameShipResource.getLatestArrivalPeriodDate()));
					}
					
					content.add(vesselDate.toString());
					// 卸货条款
					String dem = sameShipResource.getDemurrageRate() == null ? ""
							: "dem=" + sameShipResource.getDemurrageRate() + "; ";
					String tt = sameShipResource.getTurntime() == null ? ""
							: "tt=" + sameShipResource.getTurntime() + "; ";
					content.add("9.卸货条款：" + dem + tt);
					// 上家
					if (sameShipResource.getContract().getRegardCounterpartyId() != null)
						content.add(
								"10.上家单位：" + sameShipResource.getContract().getRegardCounterpartyId().getCompanyCode());
					else
						content.add("10.上家单位：" + sameShipResource.getContract().getOfferCounterparty().getCompanyCode());
					// 结算
					String settlement = sameShipResource.getSettlement() == null ? ""
							: sameShipResource.getSettlement().getName();
					content.add("11.结算方式：" + settlement);
					
					if(sameShipResource.getContract().getProfitCenter()!=null&&!sameShipResource.getContract().getProfitCenter().getName().equalsIgnoreCase("Biz PSU Iron")){
						content.add("12.销售团队：" + sameShipResource.getContract().getProfitCenter().getName());
					}

					content.add(" ");
				}
				return content;
			}

			@Override
			public Integer getLinkId() {
				return resource.getId();
			}

			@Override
			public String getLinkType() {
				return "Resource";
			}

		};

	}

	
	// 用于意向、合同中的资源，同船的放到一起
	public EmailDataSource buildPaymentEmailDataSource(ContractPayment contractPayment) {
		

		return new EmailDataSource() {
					
			@Override
			public String getSubjetct() {
				
				ContractInvoice invoice=new ContractInvoice();
				
				String invoiceRef = "";
				
				for (ContractPaymentDetail cpd : contractPaymentDetailService.findByPayment(contractPayment)) {
					invoice = cpd.getContractInvoice();
					
					invoiceRef = invoiceRef+" "+invoice.getInvoiceRef();
				}
				
				
				StringBuffer buffer = new StringBuffer();
				// 标题
				buffer.append("【付款信息】 付款发票号:"+invoiceRef);

				return buffer.toString();
			}

			@Override
			public List<String> getContent() {
				
				ContractInvoice invoice=new ContractInvoice();
				
				List<String> content = new ArrayList<>();

				for (ContractPaymentDetail cpd : contractPaymentDetailService.findByPayment(contractPayment)) {
					
					Contractresource resource = contractInvoiceService.findContractresourceByInvoice(cpd.getContractInvoice());
					
					if(resource!=null) {
					
						Commodity commodity = commodityService.findById(resource.getCommodityId());
						// 资源号
						content.add("1.资源编号：" + resource.getResourceRef());
						// 船舶名称
						content.add("2.船舶名称：" + resource.getShipName());
						// 货物名称
						content.add("3.货物名称：" + commodity.getName() );
	
						content.add("4.发票号：" + cpd.getContractInvoice().getInvoiceRef());
	
						// 装货港口
						content.add("5.收款公司：" + cpd.getContractInvoice().getCounterpartyId().getCompanyName());
						// 卸货港口
						content.add("6.付款金额：" + cpd.getAmount());
						
						// 卸货港口
						content.add("7.付款日期：" + contractPayment.getPaymentDate());
						
						content.add(" ");
					}else {
						content.add("1.发票号：" + cpd.getContractInvoice().getInvoiceRef());
						
						// 装货港口
						content.add("2.收款公司：" + cpd.getContractInvoice().getCounterpartyId().getCompanyName());
						// 卸货港口
						content.add("3.付款金额：" + cpd.getAmount());
						
						// 卸货港口
						content.add("4.付款日期：" + contractPayment.getPaymentDate());
						content.add(" ");
					}
				}
				return content;
			}

			@Override
			public Integer getLinkId() {
				return contractPayment.getId();
			}

			@Override
			public String getLinkType() {
				return "Payment";
			}

		};

	}
	
	// 使用于报船，换船事件
	public EmailDataSource buildNominationEventEmailDataSource(ContractShipmentEvent event) {
		Contractresource resource = event.getContractresource();
		String vesselName = event.getVessel() == null ? "" : event.getVessel().getName();
		return new EmailDataSource() {

			@Override
			public String getSubjetct() {

				StringBuffer buffer = new StringBuffer();

				// 默认换船
				boolean isChangeVessel = false;
				List<EmailLog> emailLogs = emailLogService.findByLinkIdAndLinkType(resource.getId(), "Nomination");
				if (emailLogs.size() > 0) {
					// 取最新的一条记录，进行比较
					EmailLog emailLog = emailLogs.get(0);
					if (!emailLog.getSubject().contains(event.getVessel().getName())) {
						isChangeVessel = true;
					}
				}

				if (isChangeVessel) {
					buffer.append("【资源邮件】 换船：");
				} else {
					// 贸易条款属于为CIR无需预保，无法发送保险公司
					Item incorterms = event.getContractresource().getContract().getIncorterms();
					if (incorterms != null && incorterms.equals(ItemEnum.getInstance().INCORTERM_TYPE_CIF.getItem()))
						buffer.append("【资源邮件】 船资料：");
					else
						buffer.append("【资源邮件】 船资料+预保：");
				}
				Commodity commodity = commodityService.findById(resource.getCommodityId());
				// 船名
				buffer.append(vesselName);
				// 商品
				buffer.append("/");
				buffer.append(commodity.getName());
				// 数量
				buffer.append("/");
				buffer.append(FormatUtil.formatBigDecimal(resource.getQuantity()));
				// 单位
				buffer.append(resource.getUint().getName());
				// 资源号
				buffer.append("/");
				buffer.append(resource.getResourceRef());
				return buffer.toString();
			}

			@Override
			public List<String> getContent() {
				List<String> content = new ArrayList<>();
				StringBuffer insuredAmountBuffer = new StringBuffer();
				insuredAmountBuffer.append("请预保，金额：USD ");
				insuredAmountBuffer.append(FormatUtil.formatBigDecimal(event.getInsuredAmount()));

				insuredAmountBuffer.append("(+");
				insuredAmountBuffer.append("10");
				insuredAmountBuffer.append("%)");
				Commodity commodity = commodityService.findById(resource.getCommodityId());
				content.add(insuredAmountBuffer.toString());
				// 资源编号
				content.add("1.资源编号：" + resource.getResourceRef());
				// 船舶名称
				content.add("2.船舶名称：" + vesselName);
				// 货物名称
				content.add("3.货物名称：" + commodity.getName() + " " + commodity.getCnName());
				// 典型值
				List<CommodityTypicalValue> typicalValues = commodityTypicalValueService
						.findByCommodity(commodity);
				StringBuffer typicalValueBuffer = new StringBuffer();
				for (CommodityTypicalValue typicalValue : typicalValues) {
					typicalValueBuffer.append(typicalValue.getPriceComponent().getComponentName());
					typicalValueBuffer.append(": ");
					typicalValueBuffer.append(typicalValue.getStandardValue());
					typicalValueBuffer.append("; ");
				}
				content.add("4.典型数值：" + typicalValueBuffer.toString());
				// 货物重量
				StringBuffer weight = new StringBuffer();
				weight.append("5.货物重量：");
				weight.append(FormatUtil.formatBigDecimal(resource.getQuantity()));
				weight.append(resource.getUint().getName());
				weight.append("(");
				// 如果相等
				if (resource.getToleranceMinus().compareTo(resource.getTolerancePlus()) == 0) {
					weight.append("+/-");
					weight.append(resource.getTolerancePlus().toString());
				} else {
					weight.append("+");
					weight.append(resource.getTolerancePlus().toString());
					weight.append("%/-");
					weight.append(resource.getToleranceMinus().toString());
				}

				weight.append("%)");
				content.add(weight.toString());
				// 装货港口
				StringBuffer loadPort = new StringBuffer("6.装货港口：");
				if (resource.getLoadPort() != null) {
					loadPort.append(resource.getLoadPort().getName());
				}
				content.add(loadPort.toString());
				// 卸货港口
				StringBuffer unloadPort = new StringBuffer("7.卸货港口：");
				if (resource.getDischargingPort() != null) {
					unloadPort.append(resource.getDischargingPort().getName());
				}
				content.add(unloadPort.toString());
				// 预计船期
				SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
				StringBuffer vesselDate = new StringBuffer("8.预计船期：");

				if (resource.getLaycanStartDate() != null && resource.getLaycanEndDate() != null) {
					// 优先取Laycan
					vesselDate.append("Laycan ");
					vesselDate.append(dateFormat.format(resource.getLaycanStartDate()) + "	to	"
							+ dateFormat.format(resource.getLaycanEndDate()));
				} else if (resource.getLatestShipmentDate() != null) {
					// 最晚装期
					vesselDate.append("Latest Shipment ");
					vesselDate.append(dateFormat.format(resource.getLatestShipmentDate()));
				}
				content.add(vesselDate.toString());
				// 船只动态
				content.add("9.船只动态：" + getVesselMoveInfo(resource));

				// 卸货条款
				String dem = resource.getDemurrageRate() == null ? "" : "dem=" + resource.getDemurrageRate() + "; ";
				String tt = resource.getTurntime() == null ? "" : "tt=" + resource.getTurntime() + "; ";
				content.add("10.卸货条款：" + dem + tt);
				// 上家
				content.add("11.上家单位：" + resource.getContract().getRegardCounterpartyId().getCompanyCode());
				// 结算
				String settlement = resource.getSettlement() == null ? "" : resource.getSettlement().getName();
				content.add("12.结算方式：" + settlement);
				// 是否Oldendorff船
				String isOldendorff = "未知";
				// OLDENDORFF
				Company oldendorffCompany = companyService.findByCodeAndCompanyType("OLDENDORFF",ItemEnum.getInstance().COMPANY_TYPE_SHIPMENT_OWNER.getItem());
				if (event.getVessel() != null && event.getVessel().getOwnerId() != null && oldendorffCompany != null) {
					isOldendorff = event.getVessel().getOwnerId()
							.equals(companyService.findByCodeAndCompanyType("OLDENDORFF",ItemEnum.getInstance().COMPANY_TYPE_SHIPMENT_OWNER.getItem()).getId()) ? "是" : "否";
				}
				content.add("13.是否Oldendorff船：" + isOldendorff);
				return content;
			}

			@Override
			public List<Attachment> getAttachments() {
				List<Attachment> attachments = new ArrayList<>();
				List<ContractEventFile> files = contractEventFileService.findByContractShipmentEventAndAttachmentType(
						event, ItemEnum.getInstance().ATTACHMENT_TYPE_VESSEL_INFO.getItem());

				for (ContractEventFile file : files) {
					Attachment attachment = new Attachment();
					attachment.setFileName(file.getFileName());
					ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
					try {
						ftpService.retrieveFile("EventFile", file.getFileLocation(), outputStream);
						
						attachment.setData(outputStream.toByteArray());
						attachments.add(attachment);
					} catch (Exception e) {
						NotificationUtil.error(e.getMessage());
					}
					
				}

				return attachments;
			}

			@Override
			public Integer getLinkId() {
				return resource.getId();
			}

			@Override
			public String getLinkType() {
				return "Nomination";
			}

		};
	}

	// 船移动事件
	public EmailDataSource buildMovementEventEmailDataSource(ContractShipmentEvent event) {
		Contractresource resource = event.getContractresource();

		return new EmailDataSource() {
			SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");

			@Override
			public String getSubjetct() {
				// 贸易条款属于为CIR无需预保，无法发送保险公司

				StringBuffer buffer = new StringBuffer();
				buffer.append("【资源邮件】 船只动态更新：");

				// 船名
				List<ContractShipmentEvent> events = contractShipmentEventService.findByContractresourceAndEventId(
						resource, ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem());
				if (events.size() != 0) {
					buffer.append(events.get(0).getVessel().getName());
					buffer.append("/");
				}
				Commodity commodity = commodityService.findById(resource.getCommodityId());
				// 商品
				buffer.append(commodity.getName());
				// 数量
				buffer.append("/");
				buffer.append(FormatUtil.formatBigDecimal(resource.getQuantity()));
				// 单位
				buffer.append(resource.getUint().getName());
				// 资源号
				buffer.append("/");
				buffer.append(resource.getResourceRef());
				buffer.append(resource.getUint().getName());
				return buffer.toString();
			}

			@Override
			public List<String> getContent() {
				List<String> content = new ArrayList<>();
				StringBuffer mvBuffer = new StringBuffer();
				mvBuffer.append("船只动态：");
				mvBuffer.append(event.getSubeventType().getName());
				mvBuffer.append(", ");
				mvBuffer.append(format.format(event.getEventTime()));
				content.add(mvBuffer.toString());
				return content;
			}

			@Override
			public Integer getLinkId() {
				return resource.getId();
			}

			@Override
			public String getLinkType() {
				return "Movement";
			}

		};
	}

	// 装港指标
	public EmailDataSource buildLoadParameterEmailDataSource(Contractresource resource,
			List<ResourceComponent> resourceComponents, Port loadPort) {
		List<ContractShipmentEvent> events = contractShipmentEventService.findByContractresourceAndEventId(resource,
				ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem());
		String vessel = events.size() == 0 ? "" : events.get(0).getVessel().getName();

		return new EmailDataSource() {

			@Override
			public String getSubjetct() {
				// 贸易条款属于为CIR无需预保，无法发送保险公司

				StringBuffer buffer = new StringBuffer();

				buffer.append("【资源邮件】 装港指标：");

				// 船名
				buffer.append(vessel);
				// 商品
				Commodity commodity = commodityService.findById(resource.getCommodityId());
				buffer.append("/");
				buffer.append(commodity.getName());
				// 数量
				buffer.append("/");
				buffer.append(FormatUtil.formatBigDecimal(resource.getQuantity()));
				// 单位
				buffer.append(resource.getUint().getName());
				// 资源号
				buffer.append("/");
				buffer.append(resource.getResourceRef());
				return buffer.toString();
			}

			@Override
			public List<String> getContent() {
				List<String> content = new ArrayList<>();
				// 资源号
				content.add("1.资源编号：" + resource.getResourceRef());
				// 船舶名称

				Commodity commodity = commodityService.findById(resource.getCommodityId());
				content.add("2.船舶名称：" + vessel);
				// 货物名称
				content.add("3.货物名称：" + commodity.getName() + " " + commodity.getCnName());
				// 典型值

				StringBuffer loadValueBuffer = new StringBuffer();
				for (ResourceComponent resourceComponent : resourceComponents) {
					loadValueBuffer.append(resourceComponent.getPriceComponent().getComponentName());
					loadValueBuffer.append(": ");
					if (resourceComponent.getValue() != null)
						loadValueBuffer.append(resourceComponent.getValue().toString());
					loadValueBuffer.append("; ");
				}
				content.add("4.装港数值：" + loadValueBuffer.toString());
				// 货物重量
				StringBuffer weight = new StringBuffer();
				weight.append("5.货物重量：");
				weight.append(FormatUtil.formatBigDecimal(resource.getQuantity()));
				weight.append(resource.getUint().getName());
				weight.append("(");
				// 如果相等
				if (resource.getToleranceMinus().compareTo(resource.getTolerancePlus()) == 0) {
					weight.append("+/-");
					weight.append(resource.getTolerancePlus().toString());
				} else {
					weight.append("+");
					weight.append(resource.getTolerancePlus().toString());
					weight.append("%/-");
					weight.append(resource.getToleranceMinus().toString());
				}

				weight.append("%)");
				content.add(weight.toString());
				// 装货港口
				content.add("6.装货港口：" + loadPort.getName());
				// 卸货港口
				content.add("7.卸货港口：未定");
				// 预计船期
				SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
				StringBuffer vesselDate = new StringBuffer("8.预计船期：");

				if (resource.getLaycanStartDate() != null && resource.getLaycanEndDate() != null) {
					// 优先取Laycan
					vesselDate.append("Laycan ");
					vesselDate.append(dateFormat.format(resource.getLaycanStartDate()) + "		"
							+ dateFormat.format(resource.getLaycanEndDate()));
				} else if (resource.getLatestShipmentDate() != null) {
					// 最晚装期
					vesselDate.append("Latest Shipment ");
					vesselDate.append(dateFormat.format(resource.getLatestShipmentDate()));
				}
				content.add(vesselDate.toString());

				// 船只动态
				content.add("8.船只动态：" + getVesselMoveInfo(resource));

				return content;
			}

			@Override
			public Integer getLinkId() {
				return resource.getId();
			}

			@Override
			public String getLinkType() {
				return "LoadParameter";
			}
		};
	}

	// 卸港CIQ指标
	// 装港指标
	public EmailDataSource buildCIQParameterEmailDataSource(Contractresource resource,
			List<ResourceComponent> resourceComponents, Port loadPort, Port disport) {
		List<ContractShipmentEvent> events = contractShipmentEventService.findByContractresourceAndEventId(resource,
				ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem());
		String vessel = events.size() == 0 ? "" : events.get(0).getVessel().getName();

		return new EmailDataSource() {

			@Override
			public String getSubjetct() {
				// 贸易条款属于为CIR无需预保，无法发送保险公司

				StringBuffer buffer = new StringBuffer();

				buffer.append("【资源邮件】 CIQ更新：");
				Commodity commodity = commodityService.findById(resource.getCommodityId());
				// 船名
				buffer.append(vessel);
				// 商品
				buffer.append("/");
				buffer.append(commodity.getName());
				// 数量
				buffer.append("/");
				buffer.append(FormatUtil.formatBigDecimal(resource.getQuantity()));
				// 单位
				buffer.append(resource.getUint().getName());
				// 资源号
				buffer.append("/");
				buffer.append(resource.getResourceRef());
				return buffer.toString();
			}

			@Override
			public List<String> getContent() {
				List<String> content = new ArrayList<>();
				// 资源号
				content.add("1.资源编号：" + resource.getResourceRef());
				// 船舶名称
				Commodity commodity = commodityService.findById(resource.getCommodityId());
				content.add("2.船舶名称：" + vessel);
				// 货物名称
				content.add("3.货物名称：" + commodity.getName() + " " + commodity.getCnName());
				// 典型值

				StringBuffer loadValueBuffer = new StringBuffer();
				for (ResourceComponent resourceComponent : resourceComponents) {
					loadValueBuffer.append(resourceComponent.getPriceComponent().getComponentName());
					loadValueBuffer.append(": ");
					loadValueBuffer.append(resourceComponent.getValue().toString());
					loadValueBuffer.append("; ");
				}
				content.add("4.装港数值：" + loadValueBuffer.toString());
				// 货物重量
				StringBuffer weight = new StringBuffer();
				weight.append("5.货物重量：");
				weight.append(FormatUtil.formatBigDecimal(resource.getQuantity()));
				weight.append(resource.getUint().getName());
				weight.append("(");
				// 如果相等
				if (resource.getToleranceMinus().compareTo(resource.getTolerancePlus()) == 0) {
					weight.append("+/-");
					weight.append(resource.getTolerancePlus().toString());
				} else {
					weight.append("+");
					weight.append(resource.getTolerancePlus().toString());
					weight.append("%/-");
					weight.append(resource.getToleranceMinus().toString());
				}

				weight.append("%)");
				content.add(weight.toString());
				// 装货港口
				content.add("6.装货港口：" + loadPort.getName());
				// 卸货港口
				content.add("7.卸货港口：" + disport.getName());
				// 预计船期
				SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
				StringBuffer vesselDate = new StringBuffer("8.预计船期：");

				if (resource.getLaycanStartDate() != null && resource.getLaycanEndDate() != null) {
					// 优先取Laycan
					vesselDate.append("Laycan ");
					vesselDate.append(dateFormat.format(resource.getLaycanStartDate()) + "		"
							+ dateFormat.format(resource.getLaycanEndDate()));
				} else if (resource.getLatestShipmentDate() != null) {
					// 最晚装期
					vesselDate.append("Latest Shipment ");
					vesselDate.append(dateFormat.format(resource.getLatestShipmentDate()));
				}
				content.add(vesselDate.toString());

				// 船只动态
				content.add("8.船只动态：" + getVesselMoveInfo(resource));

				return content;
			}

			@Override
			public Integer getLinkId() {
				return resource.getId();
			}

			@Override
			public String getLinkType() {
				return "CIQParameter";
			}

		};
	}

	public EmailDataSource buidlDisportDeclarationEventEmailDataSource(ContractShipmentEvent event) {
		Contractresource resource = event.getContractresource();
		List<ContractShipmentEvent> events = contractShipmentEventService.findByContractresourceAndEventId(resource,
				ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem());
		String vessel = events.size() == 0 ? "" : events.get(0).getVessel().getName();
		return new EmailDataSource() {

			@Override
			public String getSubjetct() {
				StringBuffer buffer = new StringBuffer();
				buffer.append("【资源邮件】 卸港+船代：");
				// 船名
				buffer.append(vessel);
				// 商品
				buffer.append("/");
				Commodity commodity = commodityService.findById(resource.getCommodityId());
				buffer.append(commodity.getName());
				// 数量
				buffer.append("/");
				buffer.append(FormatUtil.formatBigDecimal(resource.getQuantity()));
				// 单位
				buffer.append(resource.getUint().getName());
				// 资源号
				buffer.append("/");
				buffer.append(resource.getResourceRef());
				return buffer.toString();
			}

			@Override
			public List<String> getContent() {
				List<String> content = new ArrayList<>();
				// 销售
				content.add("1.销售：" + resource.getContract().getCounterpartyId().getCompanyCode());

				// 卸港// 代理
				StringBuffer disportBuffer = new StringBuffer();
				StringBuffer agentBuffer = new StringBuffer();
				List<DisportDeclaration> disportDeclarations = disportDeclarationService.findByResource(resource);
				for (DisportDeclaration disportDeclaration : disportDeclarations) {
					disportBuffer.append(disportDeclaration.getPort().getName());
					disportBuffer.append(" ");

					agentBuffer.append(disportDeclaration.getAgentNominator());
					agentBuffer.append(" ");
				}

				content.add("2.卸港：" + disportBuffer);
				content.add("3.代理：" + agentBuffer);
				// 船只动态
				content.add("4.船只动态：" + getVesselMoveInfo(resource));
				return content;
			}

			@Override
			public Integer getLinkId() {
				return resource.getId();
			}

			@Override
			public String getLinkType() {

				return "DisportDeclaration";
			}

		};
	}

	private String getVesselMoveInfo(Contractresource resource) {
		StringBuffer mvBuffer = new StringBuffer();
		List<ContractShipmentEvent> moventEvents = contractShipmentEventService.findByContractresourceAndEventId(
				resource.getCounterpartyResource() == null ? resource : resource.getCounterpartyResource(),
				ItemEnum.getInstance().CONTRACT_EVENT_MOVEMENT.getItem());
		if (moventEvents.size() != 0) {
			ContractShipmentEvent moventEvent = moventEvents.get(0);
			if (moventEvent.getSubeventType() != null) {
				mvBuffer.append(moventEvent.getSubeventType().getName());
				mvBuffer.append(", ");
				mvBuffer.append(dateFormat.format(moventEvent.getEventTime()));
			}
		}
		return mvBuffer.toString();
	}

	public EmailDataSource buildInsuranceEmailDataSource(ContractShipmentEvent event) {
		Contractresource resource = event.getContractresource();
		String vessel = event.getVessel() == null ? "" : event.getVessel().getName();
		EmailDataSource email = new EmailDataSource() {

			@Override
			public String getSubjetct() {
				StringBuffer buffer = new StringBuffer();
				// 公司
				buffer.append(applicationConfiguration.getDefaultIntLE().getCompanyCode());
				// 船名
				buffer.append(" ");
				buffer.append(vessel);
				// 资源号
				buffer.append("-");
				buffer.append(resource.getResourceRef());
				return buffer.toString();
			}

			@Override
			public List<String> getContent() {
				List<String> content = new ArrayList<>();
				// 船舶名称
				content.add("1.Vessel Name：" + vessel);

				Commodity commodity = commodityService.findById(resource.getCommodityId());
				// 货物名称
				content.add("2.Commodity Name：" + commodity.getName() + " "
						+ commodity.getCnName());
				// 货物重量
				StringBuffer weight = new StringBuffer();
				weight.append("3.Commodity Quantity：");
				weight.append(FormatUtil.formatBigDecimal(resource.getQuantity()));
				weight.append(resource.getUint().getName());
				weight.append("(");
				// 如果相等
				if (resource.getToleranceMinus().compareTo(resource.getTolerancePlus()) == 0) {
					weight.append("+/-");
					weight.append(resource.getTolerancePlus().toString());
				} else {
					weight.append("+");
					weight.append(resource.getTolerancePlus().toString());
					weight.append("%/-");
					weight.append(resource.getToleranceMinus().toString());
				}

				weight.append("%)");
				content.add(weight.toString());
				// 装货港口
				StringBuffer loadPort = new StringBuffer("4.Load Port：");
				if (resource.getLoadPort() != null) {
					loadPort.append(resource.getLoadPort().getName());
				}
				content.add(loadPort.toString());
				// 卸货港口
				StringBuffer unloadPort = new StringBuffer("5.Discharge Port：");
				if (resource.getDischargingPort() != null) {
					unloadPort.append(resource.getDischargingPort().getName());
				}
				content.add(unloadPort.toString());
				//
				content.add("6.Vessel MoveInfo：" + getVesselMoveInfo(resource));

				// 预保金额
				StringBuffer insuredAmountBuffer = new StringBuffer();
				insuredAmountBuffer.append("7.Insurance Amount： USD ");
				insuredAmountBuffer.append(FormatUtil.formatBigDecimal(event.getInsuredAmount()));
				insuredAmountBuffer.append("(+");
				insuredAmountBuffer.append("10%)");
				content.add(insuredAmountBuffer.toString());
				return content;
			}

			@Override
			public Integer getLinkId() {
				return resource.getId();
			}

			@Override
			public String getLinkType() {
				return "Insurance";
			}
		};

		return email;
	}
}
