package com.bpt.ui.view.message;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.configure.FtpHelper;
import com.bpt.entity.CommodityTypicalValue;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.service.CommodityTypicalValueService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.ui.view.message.SendEmailWindow.EmailDataSource;
import com.bpt.util.FormatUtil;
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

	// 用于意向、合同中的资源
	public EmailDataSource buildEmailDataSource(Contractresource resource) {
		List<ContractShipmentEvent> events = contractShipmentEventService.findByContractresourceAndEventId(resource,
				ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem());
		String vessel = events.size() == 0 ? "" : events.get(0).getVessel().getName();

		return new EmailDataSource() {

			@Override
			public String getSubjetct() {
				StringBuffer buffer = new StringBuffer();
				// 标题
				buffer.append("新增资源：");
				// 船名，如果有
				buffer.append(vessel);
				// 商品
				buffer.append("	");
				buffer.append(resource.getCommodity().getName());
				// 数量
				buffer.append("	");
				buffer.append(FormatUtil.formatBigDecimal(resource.getQuantity()));
				// 单位
				buffer.append(resource.getUint().getName());
				// 资源号
				buffer.append("	");
				buffer.append(resource.getResourceRef());
				return buffer.toString();
			}

			@Override
			public List<String> getContent() {

				List<String> content = new ArrayList<>();
				// 资源号
				content.add("1.资源编号：" + resource.getResourceRef());
				// 船舶名称

				content.add("2.船舶名称：" + vessel);
				// 货物名称
				content.add("3.货物名称：" + resource.getCommodity().getName() + " " + resource.getCommodity().getCnName());
				// 典型值
				List<CommodityTypicalValue> typicalValues = commodityTypicalValueService
						.findByCommodity(resource.getCommodity());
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
				content.add("6.装货港口：" + resource.getLoadPort().getName());
				// 卸货港口
				content.add("7.卸货港口：" + resource.getDischargingPort().getName());
				// 预计船期
				SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
				StringBuffer vesselDate = new StringBuffer("8.预计船期：");

				if (resource.getLaycanStartDate() != null && resource.getLaycanStartDate() != null) {
					// 优先取Laycan
					vesselDate.append("Laycan ");
					vesselDate.append(dateFormat.format(resource.getLaycanStartDate()) + "		"
							+ dateFormat.format(resource.getLaycanStartDate()));
				} else if (resource.getLatestShipmentDate() != null) {
					// 最晚装期
					vesselDate.append("Latest Shipment ");
					vesselDate.append(dateFormat.format(resource.getLatestShipmentDate()));
				}
				content.add(vesselDate.toString());
				// 卸货条款
				String dem = resource.getDemurrageRate() == null ? "" : "dem=" + resource.getDemurrageRate() + "; ";
				String tt = resource.getTurntime() == null ? "" : "tt=" + resource.getTurntime() + "; ";
				content.add("9.卸货条款：" + dem + tt);
				// 上家
				content.add("10.上家单位：" + resource.getContract().getOfferCounterparty().getCompanyCode());
				// 结算
				String settlement = resource.getSettlement() == null ? "" : resource.getSettlement().getName();
				content.add("11.结算方式：" + settlement);

				return content;
			}

		};

	}

	// 使用于报船事件
	public EmailDataSource buildNominationEventEmailDataSource(ContractShipmentEvent event) {
		Contractresource resource = event.getContractresource();
		return new EmailDataSource() {

			@Override
			public String getSubjetct() {
				// 贸易条款属于为CIR无需预保，无法发送保险公司

				StringBuffer buffer = new StringBuffer();
				Item incorterms = event.getContractresource().getContract().getIncorterms();
				if (incorterms != null && incorterms.equals(ItemEnum.getInstance().INCORTERM_TYPE_CIF.getItem()))
					buffer.append("船资料：");
				else
					buffer.append("船资料+预保：");

				// 船名
				buffer.append(event.getVessel().getName());
				// 商品
				buffer.append("	");
				buffer.append(resource.getCommodity().getName());
				// 数量
				buffer.append("	");
				buffer.append(FormatUtil.formatBigDecimal(resource.getQuantity()));
				// 单位
				buffer.append(resource.getUint().getName());
				// 资源号
				buffer.append("		");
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
				insuredAmountBuffer.append(event.getDemurrageRate().toString());
				insuredAmountBuffer.append("%)");
				content.add(insuredAmountBuffer.toString());
				// 船舶名称
				content.add("1.船舶名称：" + event.getVessel().getName());
				// 资源编号
				content.add("2.资源编号：" + resource.getResourceRef());
				// 货物名称
				content.add("3.货物名称：" + resource.getCommodity().getName() + " " + resource.getCommodity().getCnName());
				// 典型值
				List<CommodityTypicalValue> typicalValues = commodityTypicalValueService
						.findByCommodity(resource.getCommodity());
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
				if (event.getLoadingPort() != null) {
					loadPort.append(event.getLoadingPort().getName());
				}
				content.add(loadPort.toString());
				// 卸货港口
				StringBuffer unloadPort = new StringBuffer("7.卸货港口：");
				if (event.getUnloadingPort() != null) {
					unloadPort.append(event.getUnloadingPort().getName());
				}
				content.add(unloadPort.toString());
				// 预计船期
				SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
				StringBuffer vesselDate = new StringBuffer("8.预计船期：");

				if (resource.getLaycanStartDate() != null && resource.getLaycanStartDate() != null) {
					// 优先取Laycan
					vesselDate.append("Laycan ");
					vesselDate.append(dateFormat.format(resource.getLaycanStartDate()) + "		"
							+ dateFormat.format(resource.getLaycanStartDate()));
				} else if (resource.getLatestShipmentDate() != null) {
					// 最晚装期
					vesselDate.append("Latest Shipment ");
					vesselDate.append(dateFormat.format(resource.getLatestShipmentDate()));
				}
				content.add(vesselDate.toString());
				// 船动态
				content.add("9.船动态：");
				// 卸货条款
				String dem = resource.getDemurrageRate() == null ? "" : "dem=" + resource.getDemurrageRate() + "; ";
				String tt = resource.getTurntime() == null ? "" : "tt=" + resource.getTurntime() + "; ";
				content.add("10.卸货条款：" + dem + tt);
				// 上家
				content.add("11.上家单位：" + resource.getContract().getOfferCounterparty().getCompanyCode());
				// 结算
				String settlement = resource.getSettlement() == null ? "" : resource.getSettlement().getName();
				content.add("12.结算方式：" + settlement);

				return content;
			}

			@Override
			public List<Attachment> getAttachments() {
				List<Attachment> attachments = new ArrayList<>();
				List<ContractEventFile> files = contractEventFileService.findByContractShipmentEventAndAttachmentType(
						event, ItemEnum.getInstance().ATTACHMENT_TYPE_VESSEL_INFO.getItem());
				FtpHelper ftpHelper = context.getBean(FtpHelper.class, "/ERP/EventFile/");
				for (ContractEventFile file : files) {
					Attachment attachment = new Attachment();
					attachment.setFileName(file.getFileName());
					attachment.setData(ftpHelper.retrieveFile(file.getFileLocation()));
					attachments.add(attachment);
				}

				return attachments;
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
				buffer.append("船动态更新：");

				// 船名
				List<ContractShipmentEvent> events = contractShipmentEventService.findByContractresourceAndEventId(
						resource, ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem());
				if (events.size() == 0)
					buffer.append("");
				else
					buffer.append(events.get(0).getVessel().getName());
				// 商品
				buffer.append("	");
				buffer.append(resource.getCommodity().getName());
				// 数量
				buffer.append("	");
				buffer.append(FormatUtil.formatBigDecimal(resource.getQuantity()));
				// 单位
				buffer.append(resource.getUint().getName());
				// 资源号
				buffer.append("		");
				buffer.append(resource.getResourceRef());
				buffer.append(resource.getUint().getName());
				return buffer.toString();
			}

			@Override
			public List<String> getContent() {
				List<String> content = new ArrayList<>();
				StringBuffer mvBuffer = new StringBuffer();
				mvBuffer.append("船动态：");
				mvBuffer.append(event.getSubeventType().getName());
				mvBuffer.append(", ");
				mvBuffer.append(format.format(event.getEventTime()));
				content.add(mvBuffer.toString());
				return content;
			}

		};
	}

	// 适用于报船事件
	public EmailDataSource buildParameterEmailDataSource(ContractShipmentEvent event) {
		Contractresource resource = event.getContractresource();
		return new EmailDataSource() {

			@Override
			public String getSubjetct() {
				// 贸易条款属于为CIR无需预保，无法发送保险公司

				StringBuffer buffer = new StringBuffer();
				Item incorterms = event.getContractresource().getContract().getIncorterms();
				if (incorterms != null && incorterms.equals(ItemEnum.getInstance().INCORTERM_TYPE_CIF.getItem()))
					buffer.append("船资料：");
				else
					buffer.append("船资料+预保：");

				// 船名
				buffer.append(event.getVessel().getName());
				// 商品
				buffer.append("	");
				buffer.append(resource.getCommodity().getName());
				// 数量
				buffer.append("	");
				buffer.append(FormatUtil.formatBigDecimal(resource.getQuantity()));
				// 单位
				buffer.append(resource.getUint().getName());
				// 资源号
				buffer.append("		");
				buffer.append(resource.getResourceRef());
				return buffer.toString();
			}

			@Override
			public List<String> getContent() {
				List<String> content = new ArrayList<>();

				// 船舶名称
				content.add("1.船舶名称：" + event.getVessel().getName());
				// 资源编号
				content.add("2.资源编号：" + resource.getResourceRef());
				// 货物名称
				content.add("3.货物名称：" + resource.getCommodity().getName() + " " + resource.getCommodity().getCnName());
				// 装港值
				List<CommodityTypicalValue> typicalValues = commodityTypicalValueService
						.findByCommodity(resource.getCommodity());
				StringBuffer typicalValueBuffer = new StringBuffer();
				for (CommodityTypicalValue typicalValue : typicalValues) {
					typicalValueBuffer.append(typicalValue.getPriceComponent().getComponentName());
					typicalValueBuffer.append(": ");
					typicalValueBuffer.append(typicalValue.getStandardValue());
					typicalValueBuffer.append("; ");
				}
				content.add("4.装港数值：" + typicalValueBuffer.toString());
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
				content.add(event.getLoadingPort().getName());
				// 卸货港口
				StringBuffer unloadPort = new StringBuffer("7.卸货港口：");
			
				content.add(unloadPort.toString());
				// 预计船期
				SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
				StringBuffer vesselDate = new StringBuffer("8.预计船期：");

				if (resource.getLaycanStartDate() != null && resource.getLaycanStartDate() != null) {
					// 优先取Laycan
					vesselDate.append("Laycan ");
					vesselDate.append(dateFormat.format(resource.getLaycanStartDate()) + "		"
							+ dateFormat.format(resource.getLaycanStartDate()));
				} else if (resource.getLatestShipmentDate() != null) {
					// 最晚装期
					vesselDate.append("Latest Shipment ");
					vesselDate.append(dateFormat.format(resource.getLatestShipmentDate()));
				}
				content.add(vesselDate.toString());
				// 卸货条款

				return content;
			}

		};
	}

}
