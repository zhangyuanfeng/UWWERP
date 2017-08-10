SELECT
    contractresource.id AS 'ID',
    contractall.cost_center_name AS 'COST_CONTER',
    contractall.counterparty_name AS 'SELLER',
    contractresource.resource_ref AS 'SCTRREF',
    commodity.cn_name AS 'GRADE',
    contractresource.quantity AS 'IMPORT_QTY',
    contractall.ship_name AS 'VESSEL_NAME',
    contractall.dwt AS 'DWT',
    bls.issue_date AS 'ISSUE_DATE',
    contractresource.price_short_form AS 'BUY_PRICE_SHORT_FORM',
    FORMAT(
        adjustment_payment.amount / bls.issue_weight,
        2
    ) AS 'BUY_Adjustment_Unit_Price'
    /**,
    ship_agent.port_name AS 'DISPORT'**/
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
    LEFT JOIN company_team ON company_team.id = contract.cost_center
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
        contract.role_id = 1
) contractall ON contractresource.contract_id = contractall.id
/**
LEFT JOIN (
    SELECT
        contractresource.counterparty_resource,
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
    LEFT JOIN contractresource ON disport_declaration.resource_id = contractresource.id
    LEFT JOIN company company_agent ON company_agent.id = disport_declaration.disport_agent
    LEFT JOIN company company_agent_nominator ON company_agent_nominator.id = disport_declaration.agent_nominator
    GROUP BY
        disport_declaration.resource_id
) ship_agent ON ship_agent.counterparty_resource = contractresource.id**/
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
ORDER BY contractresource.resource_ref DESC