SELECT

    contractresource.id AS 'ID',
    contractall.cost_center_name AS 'COST_CONTER',
    contractresource.resource_ref AS 'B_REF',
    commodity.cn_name AS 'B_GRADE',
    contractresource.quantity AS 'B_QTY',
    contractall.ship_name AS 'TRANSPORT',
    contractall.dwt AS 'DWT',
    contractall.ship_parameters AS 'PARAMETERS_OF_TRANSPORT',
    bls.issue_date AS 'ISSUE_DATE',
    bls.issue_weight AS 'ISSUE_WEIGHT',
    contractall.ship_dynamic AS 'TRANSPORT_DYNAMICS',
    contractall.additional_remarks AS 'REMARKS',
    contractresource.price_short_form AS 'B_PRICE_SHORT_FORM',
    cs_price.`name` AS 'B_INCOTERMS',
    contractresource.latest_lc_date AS 'B_latest_lc_date',
    lc.lc_date AS 'B_LC_ISSUE_DATE',
    lc.lc_issue_bank AS 'B_LC_ISSUE_BANK',
    TRIM(
        CONCAT(
            CASE
            WHEN lc.positive_tolerance IS NOT NULL THEN
                CONCAT('+', lc.positive_tolerance)
            ELSE
                ''
            END,
            '/',
            CASE
        WHEN lc.negative_tolerance IS NOT NULL THEN
            CONCAT('-', lc.negative_tolerance)
        ELSE
            ''
        END
        )
    ) AS 'B_tolerance',
    lc.lc_amount AS 'B_LC_AMOUNT',
    lc.lc_reference AS 'B_LC_REFERENCE',
    lc.expiry_date_desc AS 'B_LC_EXPIRY_DATE',
    lc.due_date AS 'B_DUE_DATE',
    CASE
WHEN lc.doc_recive_date IS NOT NULL THEN
    'Y'
ELSE
    'N'
END AS 'B_DOC_Presentation_Status',
 FORMAT(
    provisional_payment.amount / bls.issue_weight,
    2
) AS 'B_Provisional_Unit_Price',
 FORMAT(
    provisional_payment.amount,
    2
) AS 'B_Provisional_Amount_Cost',
 FORMAT(
    adjustment_payment.amount / bls.issue_weight,
    2
) AS 'B_Adjustment_Unit_Price',
 FORMAT(
    adjustment_payment.amount,
    2
) AS 'B_Adjustment_Amount_Cost',
 FORMAT(
    final_payment.amount / bls.issue_weight,
    2
) AS 'B_Final_Unit_Price',
 FORMAT(ddstate.amount, 2) AS 'B_Demurrage_Dispatch_Amount',
 FORMAT(final_payment.amount, 2) AS 'B_Final_Amount_Cost',
 contractall.Shipment_Fee AS 'B_Shipment_Fee',
 FORMAT(port_charge.amount, 2) AS 'B_Port_Charge',
 contractall.counterparty_name AS 'SELLER',
 ship_agent.port_name AS 'DISPORT',
 ship_agent.agent AS 'Agent',
 ship_agent.agent_nominator AS 'Agent_Nominator',
 contractall.NOR AS 'NOR',
 contractall.Discharge_Finish_Date AS 'Discharge_Finish_Date',
 contractresource.latest_ciq_date AS 'B_latest_ciq_date'
FROM

    contractresource
INNER JOIN (
    SELECT
        contract.*, company.company_code AS 'counterparty_name',
        company_team.team_name AS 'cost_center_name',
        shipcse.ship_name AS 'ship_name',
        shipcse.ship_parameters AS 'ship_parameters',
        shipcse.dwt,
        ship_dynamic.ship_dynamic AS 'ship_dynamic',
        ship_nor.detail AS 'NOR',
        ship_disport_over.event_time AS 'Discharge_Finish_Date',
        shipmentFee.amount AS 'Shipment_Fee'
    FROM
        contract
    LEFT JOIN (
        SELECT
            contract_cost.contract_id,
            contract_cost.amount
        FROM
            contract_cost
        WHERE
            contract_cost.cost_status = 129
        AND contract_cost.cost_type = 31
    ) shipmentFee ON shipmentFee.contract_id = contract.id
    INNER JOIN company ON company.id = contract.regard_counterparty_id
    INNER JOIN company_team ON company_team.id = contract.cost_center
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
    LEFT JOIN (
        SELECT
            contract_shipment_event.contract_id,
            TRIM(
                CONCAT(
                    contract_shipment_event.event_time,
                    '  ',
                    contract_shipment_event.detail
                )
            ) AS 'ship_dynamic'
        FROM
            contract_shipment_event
        WHERE
            contract_shipment_event.event_id = 224
        GROUP BY
            contract_shipment_event.contract_id
    ) ship_dynamic ON ship_dynamic.contract_id = contract.id /*NOR*/
    LEFT JOIN (
        SELECT
            contract_shipment_event.contract_id,
            contract_shipment_event.detail
        FROM
            contract_shipment_event
        WHERE
            contract_shipment_event.event_id = 211
    ) ship_nor ON ship_nor.contract_id = contract.id
    LEFT JOIN (
        SELECT
            contract_shipment_event.contract_id,
            contract_shipment_event.event_time
        FROM
            contract_shipment_event
        WHERE
            contract_shipment_event.event_id = 210
    ) ship_disport_over ON ship_disport_over.contract_id = contract.id
    WHERE
        contract.role_id = 1
) contractall ON contractresource.contract_id = contractall.id
LEFT JOIN (
    SELECT
        disport_declaration.resource_id,
        TRIM(
            GROUP_CONCAT(`port`.`name` SEPARATOR '/')
        ) AS 'port_name',
        TRIM(
            GROUP_CONCAT(
                company_agent.company_code SEPARATOR '/'
            )
        ) AS 'agent',
        TRIM(
            GROUP_CONCAT(
                company_agent_nominator.company_code SEPARATOR '/'
            )
        ) AS 'agent_nominator'
    FROM
        disport_declaration
    LEFT JOIN `port` ON `port`.id = disport_declaration.port_id
    LEFT JOIN company company_agent ON company_agent.id = disport_declaration.disport_agent
    LEFT JOIN company company_agent_nominator ON company_agent_nominator.id = disport_declaration.agent_nominator
    GROUP BY
        disport_declaration.resource_id
) ship_agent ON ship_agent.resource_id = contractresource.id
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
LEFT JOIN item cs_price ON cs_price.id = contractresource.incoterms_id
LEFT JOIN (
    SELECT
        cr.id AS contractresource_id,
        cr.counterparty_resource,
        lcdate.due_date,
        lcdate.doc_recive_date,
        lcdate.positive_tolerance,
        lcdate.negative_tolerance,
        lcdate.lc_date,
        lcdate.lc_issue_bank,
        lcdate.lc_amount,
        lcdate.lc_reference,
        lcdate.expiry_date_desc
    FROM
        contractresource cr
    INNER JOIN (
        SELECT
            lc.lc_date,
            lc.lc_amount,
            lc.lc_reference,
            lc.expiry_date_desc,
            lc.due_date,
            lc.doc_recive_date,
            lc.positive_tolerance,
            lc.negative_tolerance,
            lrm.resource_id,
            company.company_code AS 'lc_issue_bank'
        FROM
            letterofcredit lc
        INNER JOIN lc_resource_mapping lrm ON lrm.lc_id = lc.id
        LEFT JOIN company ON company.id = lc.issue_bank_id
        GROUP BY
            lrm.resource_id
    ) lcdate ON lcdate.resource_id = cr.id
    GROUP BY
        cr.id
) lc ON contractresource.id = lc.contractresource_id
LEFT JOIN (

    SELECT
        contractresource_id,
        amount
    FROM
        contract_cost
    WHERE
        contract_cost.cost_status = 129
    AND contract_cost.cost_type = 29
    GROUP BY
        contractresource_id
) provisional_payment ON provisional_payment.contractresource_id = contractresource.id
LEFT JOIN (
    SELECT
        contractresource_id,
        amount
    FROM
        contract_cost
    WHERE
        contract_cost.cost_status = 129
    AND contract_cost.cost_type = 142
    GROUP BY
        contractresource_id
) adjustment_payment ON adjustment_payment.contractresource_id = contractresource.id
LEFT JOIN (

    SELECT
        contractresource_id,
        amount
    FROM
        contract_cost
    WHERE
        contract_cost.cost_status = 129
    AND contract_cost.cost_type = 144
    GROUP BY
        contractresource_id
) final_payment ON final_payment.contractresource_id = contractresource.id
LEFT JOIN (

    SELECT
        contract_cost.contractresource_id,
        contract_cost.id,
        contract_cost.amount,
        contract_cost.cost_type,
        item.description AS cost_description,
        invoice_payment.description AS invoice_description
    FROM
        contract_cost
    LEFT JOIN (
        SELECT
            contract_invoice_detail.cost_id,
            item.description
        FROM
            contract_invoice
        LEFT JOIN item ON item.id = contract_invoice.invoice_status_id
        LEFT JOIN contract_invoice_detail ON contract_invoice_detail.invoice_id = contract_invoice.id
        GROUP BY
            contract_invoice_detail.cost_id
    ) invoice_payment ON invoice_payment.cost_id = contract_cost.id
    LEFT JOIN item ON item.id = contract_cost.cost_type
    WHERE
        contract_cost.cost_type = 251
    GROUP BY
        contract_cost.contractresource_id
) ddstate ON ddstate.contractresource_id = contractresource.id
LEFT JOIN (

    SELECT
        contractresource_id,
        amount
    FROM
        contract_cost
    WHERE
        contract_cost.cost_status = 129
    AND contract_cost.cost_type = 92
    GROUP BY
        contractresource_id
) port_charge ON port_charge.contractresource_id = contractresource.id
LEFT JOIN (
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