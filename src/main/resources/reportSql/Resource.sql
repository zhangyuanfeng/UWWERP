SELECT
    contractresource.id AS 'ID',
    contractall.cost_center_name AS 'COST_CONTER',
    contractall.counterparty_name AS 'SELLER',
    contractresource.resource_ref AS 'SCTRREF',
    commodity.cn_name AS 'GRADE',
		CONCAT(shipevent.eventName,shipevent.eventTime) AS 'VESSELMOV',
    commodity.description AS 'COMGROUP',
    CASE
	WHEN bls.issue_date IS NOT NULL THEN
		bls.issue_weight
	ELSE
		contractresource.quantity
	END AS 'IMPORT_QTY',
    contractall.ship_name AS 'VESSEL_NAME',
    contractall.dwt AS 'DWT',
    bls.issue_date AS 'ISSUE_DATE',
    contractresource.price_short_form AS 'BUY_PRICE_SHORT_FORM',
    FORMAT(
        adjustment_payment.amount / bls.issue_weight,
        2
    ) AS 'BUY_Adjustment_Unit_Price',

	CASE
	WHEN contractresource.laycan_start_date IS NOT NULL THEN
		TRIM(
			CONCAT(
				DATE_FORMAT(
					contractresource.laycan_start_date,
					'%m-%d'
				),
				'/',
				DATE_FORMAT(
					contractresource.laycan_end_date,
					'%m-%d'
				)
			)
		)
	ELSE
		TRIM(
			DATE_FORMAT(
				contractresource.latest_shipment_date,
				'%m-%d'
			)
		)
	END AS 'SELL_Laycan_Date'
FROM
    contractresource
INNER JOIN (
    SELECT
        contract.*, company.company_code AS 'counterparty_name',
        company_team.team_name AS 'cost_center_name',
        shipcse.ship_name AS 'ship_name',
        shipcse.dwt
    FROM
        contract
    LEFT JOIN company ON company.id = contract.regard_counterparty_id
    LEFT JOIN company_team ON company_team.id = contract.profit_center_id
	LEFT JOIN contract_status ON contract_status.id=contract.status_id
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
    ) AS shipcse ON contract.id = shipcse.contract_id
    WHERE
        contract.role_id = 1 AND contract_status.active_resource_flag>0
) contractall ON contractresource.contract_id = contractall.id
LEFT JOIN commodity ON commodity.id = contractresource.commodity_id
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
) bls ON bls.resource_id = contractresource.id
LEFT JOIN (
    SELECT
        contractresource_id,
        amount
    FROM
        contract_cost
    WHERE
        (contract_cost.cost_status = 129 or contract_cost.cost_status = 374 )
    AND contract_cost.cost_type = 142
    GROUP BY
        contractresource_id
) adjustment_payment ON adjustment_payment.contractresource_id = contractresource.id
LEFT JOIN (
    SELECT
        *
    FROM
        (
            SELECT
                contract.id,
								contract.contract_id,
								contract.counterparty_id,
                contract.operation_user_id,
								contract.profit_center_id,
                contractresource.id AS ci,
                contractresource.counterparty_resource,
                contract.regard_counterparty_id,
                company.company_name AS username,
                contractresource.price_short_form AS buyPSF
            FROM
                contract
            INNER JOIN contractresource ON contractresource.contract_id = contract.id
            LEFT JOIN company ON company.id = contract.regard_counterparty_id
            WHERE
                contract.role_id = 2
            AND contractresource.counterparty_resource IS NOT NULL
        ) t1
    WHERE
        NOT EXISTS (
            SELECT
                *
            FROM
                (
                    SELECT
                        contract.id,
                        contractresource.id AS ci,
                        contractresource.counterparty_resource,
                        contract.regard_counterparty_id,
                        company.company_name AS username,
                        contractresource.price_short_form AS buyPSF
                    FROM
                        contract
                    INNER JOIN contractresource ON contractresource.contract_id = contract.id
                    LEFT JOIN company ON company.id = contract.regard_counterparty_id
                    WHERE
                        contract.role_id = 2
                    AND contractresource.counterparty_resource IS NOT NULL
                ) t2
            WHERE
                t2.counterparty_resource = t1.ci
        )
) cpidTocsid ON cpidTocsid.counterparty_resource = contractresource.id 
LEFT JOIN (select contractresource_id,item.`name` as eventName,date_format(event_time,'%y%m%d') as eventTime from 
(SELECT * from contract_shipment_event 
where event_id = 224 ORDER BY event_time desc ) a
LEFT JOIN item on item.id = subevent_type
GROUP BY contractresource_id) shipevent on contractresource.id = shipevent.contractresource_id
