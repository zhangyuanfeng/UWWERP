select 
c.contract_id 'ContractId',
case when c.role_id = 1 then 'Import'
else 'Export' end AS 'Role',
case when c.role_id = 1 then cr.resource_ref
else crc.resource_ref end AS 'ResourceRef',
cm.company_name AS 'Counterparty',
c.contract_date AS 'ContractDate',
shipcse.ship_name AS 'VesselName',
pa_inv.update_time AS 'PA_INV_TIME',
pa_inv.payment_date AS 'PA_PAY_TIME',
f_inv.update_time AS 'F_INV_TIME',
f_inv.payment_date AS 'F_PAY_TIME',
lay_inv.update_time AS 'LAY_INV_TIME',
lay_inv.payment_date AS 'LAY_PAY_TIME',
com.cn_name AS 'Commodity',
CASE
	WHEN cr.laycan_start_date IS NOT NULL THEN
		TRIM(
			CONCAT(
				DATE_FORMAT(
					cr.laycan_start_date,
					'%y%m%d'
				),
				'-',
				DATE_FORMAT(
					cr.laycan_end_date,
					'%y%m%d'
				)
			)
		)
	ELSE
		TRIM(
			DATE_FORMAT(
				cr.latest_shipment_date,
				'%y%m%d'
			)
		)
	END AS 'Laycan_Date',
cr.quantity AS 'ContractQty',
bls.issue_date 'BLDate',
bls.issue_weight 'BLQty',
cr.price_short_form 'Price'
from contractresource cr
LEFT JOIN contract c on cr.contract_id = c.id
LEFT JOIN contractresource crc on cr.counterparty_resource = crc.id
LEFT JOIN company cm on cm.id = c.counterparty_id
LEFT JOIN commodity com on com.id = cr.commodity_id
LEFT JOIN (
        SELECT DISTINCT
            (
                contract_shipment_event.contract_id
            ),
            ship.`name` AS 'ship_name',
            ship.parameters AS 'ship_parameters',
            ship.dwt
        FROM
            contract_shipment_event
        INNER JOIN ship ON ship.id = contract_shipment_event.vessel_id
        WHERE
            contract_shipment_event.event_id = 170
        ORDER BY
            contract_shipment_event.contract_id
    ) AS shipcse ON c.id = shipcse.contract_id
LEFT JOIN (
    SELECT
        issue_date,
        SUM(weight) AS issue_weight,
        bl_resource_mapping.resource_id
    FROM
        ladingbill
    INNER JOIN bl_resource_mapping ON bl_resource_mapping.bl_id = ladingbill.id
    GROUP BY
        bl_resource_mapping.resource_id
    ORDER BY
        ladingbill.issue_date
) bls ON bls.resource_id = cr.id
LEFT JOIN 
(SELECT
			contract_cost.contractresource_id,
			pa1.update_time,
			pa1.payment_date
		FROM
					contract_invoice
		LEFT JOIN contract_invoice_detail on contract_invoice_detail.invoice_id = contract_invoice.id
		RIGHT JOIN (
			SELECT
				contract_invoice.id,
				contract_invoice.update_time,
				payment.payment_date
		FROM
			contract_invoice
		LEFT JOIN (
			SELECT
				contract_payment_detail.contract_invoice_id,
				IFNULL(contract_payment.payment_date,contract_payment.create_time) as payment_date
			FROM
				contract_payment_detail
			LEFT JOIN contract_payment ON contract_payment.id = contract_payment_detail.payment_id
			WHERE
				contract_payment.payment_status IN (38, 246)
			GROUP BY
				contract_payment_detail.contract_invoice_id
		) payment ON payment.contract_invoice_id = contract_invoice.id
		WHERE
			invoice_type_id = 155 AND invoice_status_id IN (63, 64, 152, 153)
		) pa1 ON pa1.id = contract_invoice_detail.invoice_id
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
		WHERE
			contract_cost.contractresource_id IS NOT NULL AND contract_cost.cost_type = 142
			GROUP BY contract_invoice.id ) pa_inv on pa_inv.contractresource_id = cr.id
LEFT JOIN 
(SELECT
			contract_cost.contractresource_id,
			pa1.update_time,
			pa1.payment_date
		FROM
					contract_invoice
		LEFT JOIN contract_invoice_detail on contract_invoice_detail.invoice_id = contract_invoice.id
		RIGHT JOIN (
			SELECT
				contract_invoice.id,
				contract_invoice.update_time,
				payment.payment_date
		FROM
			contract_invoice
		LEFT JOIN (
			SELECT
				contract_payment_detail.contract_invoice_id,
				IFNULL(contract_payment.payment_date,contract_payment.create_time) as payment_date
			FROM
				contract_payment_detail
			LEFT JOIN contract_payment ON contract_payment.id = contract_payment_detail.payment_id
			WHERE
				contract_payment.payment_status IN (38, 246)
			GROUP BY
				contract_payment_detail.contract_invoice_id
		) payment ON payment.contract_invoice_id = contract_invoice.id
		WHERE
			invoice_type_id = 156 AND invoice_status_id IN (63, 64, 152, 153)
		) pa1 ON pa1.id = contract_invoice_detail.invoice_id
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
		WHERE
			contract_cost.contractresource_id IS NOT NULL AND contract_cost.cost_type = 144
			GROUP BY contract_invoice.id ) f_inv on f_inv.contractresource_id = cr.id
LEFT JOIN 
(SELECT
			contract_cost.contractresource_id,
			pa1.update_time,
			pa1.payment_date
		FROM
					contract_invoice
		LEFT JOIN contract_invoice_detail on contract_invoice_detail.invoice_id = contract_invoice.id
		RIGHT JOIN (
			SELECT
				contract_invoice.id,
				contract_invoice.update_time,
				payment.payment_date
		FROM
			contract_invoice
		LEFT JOIN (
			SELECT
				contract_payment_detail.contract_invoice_id,
				IFNULL(contract_payment.payment_date,contract_payment.create_time) as payment_date
			FROM
				contract_payment_detail
			LEFT JOIN contract_payment ON contract_payment.id = contract_payment_detail.payment_id
			WHERE
				contract_payment.payment_status IN (38, 246)
			GROUP BY
				contract_payment_detail.contract_invoice_id
		) payment ON payment.contract_invoice_id = contract_invoice.id
		WHERE
			invoice_status_id IN (63, 64, 152, 153)
		) pa1 ON pa1.id = contract_invoice_detail.invoice_id
		LEFT JOIN contract_cost ON contract_cost.id = contract_invoice_detail.cost_id
		WHERE
			contract_cost.contractresource_id IS NOT NULL AND contract_cost.cost_type IN (251, 290)
			GROUP BY contract_invoice.id ) lay_inv on lay_inv.contractresource_id = cr.id
WHERE c.status_id IN (3,4,5,6,7,14,15,17,18,24,25) 