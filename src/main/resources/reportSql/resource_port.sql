
    SELECT
        contractresource.counterparty_resource as 'PORT_ID',
        TRIM(
            GROUP_CONCAT(`port`.`shortname` SEPARATOR '/')
        ) AS 'DISPORT',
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