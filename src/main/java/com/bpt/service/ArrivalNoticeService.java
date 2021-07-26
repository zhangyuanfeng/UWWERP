package com.bpt.service;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.bpt.entity.ArrivalNotice;
import com.bpt.entity.Commodity;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.User;
import com.bpt.entity.UserMemeber;
import com.bpt.repository.ArrivalNoticeRepository;
import com.bpt.repository.ContractresourceRepository;
import com.bpt.repository.LCResourceRepository;
import com.bpt.repository.UserMemeberRepository;
import com.bpt.ui.view.finance.noticeofarrival.NoticeArrivalRequest;
import com.bpt.ui.view.finance.noticeofarrival.NoticeArrivalResponse;
import com.constant.ItemEnum;
import com.vaadin.server.VaadinSession;

@Service
public class ArrivalNoticeService {

	@Autowired
	private ArrivalNoticeRepository arrivalNoticeRepository;
	@Autowired
	private LCResourceRepository lcResourceRepository;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private UserMemeberRepository userMemberRepository;
	@Autowired
	private CommodityService commodityService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;

	public ArrivalNotice save(ArrivalNotice arrivalNotice) {
		return arrivalNoticeRepository.save(arrivalNotice);

	}

	public ArrivalNotice findById(Integer id) {
		return arrivalNoticeRepository.findById(id);

	}
	
	public List<ArrivalNotice> findByPayment(ContractPayment payment){
		return arrivalNoticeRepository.findByPayment(payment);
	}

	public List<ArrivalNotice> findAll() {
		return (List<ArrivalNotice>) arrivalNoticeRepository.findAll();
	}
	
	public List<ArrivalNotice> findByLC(Letterofcredit lc) {
		return arrivalNoticeRepository.findByLcid(lc.getId());
	}

	// �������Repository�е�ͬ������������ֵ����ȷ��һǧ��Ϊʲô
	private List<ArrivalNotice> findByNotCompletePaymentOrderByCreateDateDesc() {
		List<ArrivalNotice> ids = arrivalNoticeRepository.findAllByOrderByPaymentDueDateDesc();
		return ids;
	}

	public List<NoticeArrivalResponse> findAllResponse(NoticeArrivalRequest request) {
		List<Item> itemList = new Vector<>();
		itemList.add(ItemEnum.getInstance().PAYMENT_STATUS_COMPLETED.getItem());
//		itemList.add(ItemEnum.getInstance().PAYMENT_STATUS_CANCEL.getItem());

		List<ArrivalNotice> list = new ArrayList<>();

		List<ArrivalNotice> datas = new ArrayList<>();
		datas.addAll(arrivalNoticeRepository.findByPaymentIsNullOrderByPaymentDueDateDesc());
		datas.addAll(arrivalNoticeRepository.findByNotCompleteCancelPaymentOrderByPaymentDueDate(itemList));

		if (request.getCompanyTeamId() != null) {
			for (ArrivalNotice arrivalNotice : datas) {
				if (arrivalNotice.getContractId() != null
						&& arrivalNotice.getContractId().getProfitCenter().getId().equals(request.getCompanyTeamId())) {
					list.add(arrivalNotice);
				}
			}
		} else {
			list.addAll(datas);
		}

		List<NoticeArrivalResponse> responseList = new Vector<>();

		for (ArrivalNotice item : list) {
			NoticeArrivalResponse response = new NoticeArrivalResponse();

			if (item.getPayment() != null && item.getPayment().getPaymentStatus().getId() == ItemEnum.getInstance().PAYMENT_STATUS_COMPLETED.getItem().getId()) {
				continue;
			}

			if (item.getContractId() != null) {
				response.setContractRef(item.getContractId().getContractId());
				response.setContractOperatorUserName(item.getContractId().getOperationUserId().getName());
			}

			if (item.getLcId() != null) {
				response.setLcReference(item.getLcId().getLcReference());
				List<LcResourceMapping> lcresourceMappings = lcResourceRepository.findByLetterofcredit(item.getLcId());
				StringJoiner result = new StringJoiner("/");
				StringJoiner vessel = new StringJoiner("/");
				StringJoiner commodityGroup = new StringJoiner("/");
				for (LcResourceMapping lcmap : lcresourceMappings) {
					result.add(lcmap.getResource().getResourceRef());
					vessel.add(lcmap.getResource().getShipName());
					Commodity commodity = commodityService.findById(lcmap.getResource().getCommodityId());
					if(commodity!=null)
						commodityGroup.add(commodity.getDescription());
				}
				response.setResourceRef(result.toString());
				response.setVesselName(vessel.toString());
				response.setCommodityGroup(commodityGroup.toString());
			}else {
				Contract contract = item.getContractId();
				List<Contractresource> contractResourceList = contractresourceService.findByContract(contract);
				StringJoiner result = new StringJoiner("/");
				StringJoiner vessel = new StringJoiner("/");
				StringJoiner commodityGroup = new StringJoiner("/");
				for (Contractresource resource : contractResourceList) {
					result.add(resource.getResourceRef());
					vessel.add(resource.getShipName());
					Commodity commodity = commodityService.findById(resource.getCommodityId());
					if(commodity!=null)
						commodityGroup.add(commodity.getDescription());
				}
				response.setResourceRef(result.toString());
				response.setVesselName(vessel.toString());
				response.setCommodityGroup(commodityGroup.toString());
			}
			
			if(item.getContractId().getProfitCenter()!=null)
				response.setProfitCenter(item.getContractId().getProfitCenter().getName());
			
			
			if (item.getOperatorId() != null) {
				response.setNoticeOperatorUserName(item.getOperatorId().getUserid());
			}
			if (item.getNotice() != null) {
				response.setNoticeUserName(item.getNotice().getUserid());
			}
			if (item.getPayment() != null) {
				response.setPaymentStatusName(item.getPayment().getPaymentStatus().getName());
			}
			response.setId(item.getId());
			response.setNoticeDate(item.getNoticeDate());
			response.setCreateDate(item.getCreateDate());
			response.setPaymentDueDate(item.getPaymentDueDate());
			responseList.add(response);
		}

		return responseList;
	}
	
	public void delete(Integer id){
		arrivalNoticeRepository.delete(id);
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}
