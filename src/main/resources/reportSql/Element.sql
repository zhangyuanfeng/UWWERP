
SELECT
contractresource.id  AS 'ID',
 CASE

WHEN load_fe.contract_id IS NOT NULL THEN
    load_fe.`value`
ELSE
    FE_DISCHARGE.`value`
END AS FE,
 CASE
WHEN load_si.contract_id IS NOT NULL THEN
    load_si.`value`
ELSE
    SI_DISCHARGE.`value`
END AS SI,
 CASE
WHEN load_al.contract_id IS NOT NULL THEN
    load_al.`value`
ELSE
    AL_DISCHARGE.`value`
END AS AL,
 CASE
WHEN load_p.contract_id IS NOT NULL THEN
    load_p.`value`
ELSE
    P_DISCHARGE.`value`
END AS P,
 CASE
WHEN load_s.contract_id IS NOT NULL THEN
    load_s.`value`
ELSE
    S_DISCHARGE.`value`
END AS S,
 CASE
WHEN load_h2o.contract_id IS NOT NULL THEN
    load_h2o.`value`
ELSE
    H2O_DISCHARGE.`value`
END AS H2O
FROM contractresource
LEFT JOIN (
    SELECT
        *
    FROM
        (
            SELECT
                rc.contractresource_id,
                contractresource.contract_id,
                rc.event_id,
                pi.index_code,
                rc.`value`
            FROM
                resource_component rc
            LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
            INNER JOIN (
                SELECT
                    price_index.id,
                    price_index.index_code
                FROM
                    price_index
            ) pi ON rc.component_id = pi.id
            WHERE
                rc.component_id = 2
            AND rc.event_id IS NOT NULL
            GROUP BY
                contractresource.contract_id
        ) t1
    WHERE
        NOT EXISTS (
            SELECT
                *
            FROM
                (
                    SELECT
                        rc.contractresource_id,
                        contractresource.contract_id,
                        rc.event_id,
                        pi.index_code,
                        rc.`value`
                    FROM
                        resource_component rc
                    LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
                    INNER JOIN (
                        SELECT
                            price_index.id,
                            price_index.index_code
                        FROM
                            price_index
                    ) pi ON rc.component_id = pi.id
                    WHERE
                        rc.component_id = 2
                    AND rc.event_id IS NOT NULL
                    GROUP BY
                        contractresource.contract_id
                ) t2
            WHERE
                t2.contractresource_id = t1.contractresource_id
            AND t2.event_id > t1.event_id
        )
) AS FE_DISCHARGE ON FE_DISCHARGE.contractresource_id = contractresource.id
LEFT JOIN (
    SELECT
        *
    FROM
        (
            SELECT
                rc.contractresource_id,
                contractresource.contract_id,
                rc.event_id,
                pi.index_code,
                rc.`value`
            FROM
                resource_component rc
            LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
            INNER JOIN (
                SELECT
                    price_index.id,
                    price_index.index_code
                FROM
                    price_index
            ) pi ON rc.component_id = pi.id
            WHERE
                rc.component_id = 12
            AND rc.event_id IS NOT NULL
            GROUP BY
                contractresource.contract_id
        ) t1
    WHERE
        NOT EXISTS (
            SELECT
                *
            FROM
                (
                    SELECT
                        rc.contractresource_id,
                        contractresource.contract_id,
                        rc.event_id,
                        pi.index_code,
                        rc.`value`
                    FROM
                        resource_component rc
                    LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
                    INNER JOIN (
                        SELECT
                            price_index.id,
                            price_index.index_code
                        FROM
                            price_index
                    ) pi ON rc.component_id = pi.id
                    WHERE
                        rc.component_id = 12
                    AND rc.event_id IS NOT NULL
                    GROUP BY
                        contractresource.contract_id
                ) t2
            WHERE
                t2.contractresource_id = t1.contractresource_id
            AND t2.event_id > t1.event_id
        )
) AS SI_DISCHARGE ON SI_DISCHARGE.contractresource_id = contractresource.id
LEFT JOIN (
    SELECT
        *
    FROM
        (
            SELECT
                rc.contractresource_id,
                contractresource.contract_id,
                rc.event_id,
                pi.index_code,
                rc.`value`
            FROM
                resource_component rc
            LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
            INNER JOIN (
                SELECT
                    price_index.id,
                    price_index.index_code
                FROM
                    price_index
            ) pi ON rc.component_id = pi.id
            WHERE
                rc.component_id = 11
            AND rc.event_id IS NOT NULL
            GROUP BY
                contractresource.contract_id
        ) t1
    WHERE
        NOT EXISTS (
            SELECT
                *
            FROM
                (
                    SELECT
                        rc.contractresource_id,
                        contractresource.contract_id,
                        rc.event_id,
                        pi.index_code,
                        rc.`value`
                    FROM
                        resource_component rc
                    LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
                    INNER JOIN (
                        SELECT
                            price_index.id,
                            price_index.index_code
                        FROM
                            price_index
                    ) pi ON rc.component_id = pi.id
                    WHERE
                        rc.component_id = 11
                    AND rc.event_id IS NOT NULL
                    GROUP BY
                        contractresource.contract_id
                ) t2
            WHERE
                t2.contractresource_id = t1.contractresource_id
            AND t2.event_id > t1.event_id
        )
) AS AL_DISCHARGE ON AL_DISCHARGE.contractresource_id = contractresource.id
LEFT JOIN (
    SELECT
        *
    FROM
        (
            SELECT
                rc.contractresource_id,
                contractresource.contract_id,
                rc.event_id,
                pi.index_code,
                rc.`value`
            FROM
                resource_component rc
            LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
            INNER JOIN (
                SELECT
                    price_index.id,
                    price_index.index_code
                FROM
                    price_index
            ) pi ON rc.component_id = pi.id
            WHERE
                rc.component_id = 10
            AND rc.event_id IS NOT NULL
            GROUP BY
                contractresource.contract_id
        ) t1
    WHERE
        NOT EXISTS (
            SELECT
                *
            FROM
                (
                    SELECT
                        rc.contractresource_id,
                        contractresource.contract_id,
                        rc.event_id,
                        pi.index_code,
                        rc.`value`
                    FROM
                        resource_component rc
                    LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
                    INNER JOIN (
                        SELECT
                            price_index.id,
                            price_index.index_code
                        FROM
                            price_index
                    ) pi ON rc.component_id = pi.id
                    WHERE
                        rc.component_id = 10
                    AND rc.event_id IS NOT NULL
                    GROUP BY
                        contractresource.contract_id
                ) t2
            WHERE
                t2.contractresource_id = t1.contractresource_id
            AND t2.event_id > t1.event_id
        )
) AS P_DISCHARGE ON P_DISCHARGE.contractresource_id = contractresource.id
LEFT JOIN (
    SELECT
        *
    FROM
        (
            SELECT
                rc.contractresource_id,
                contractresource.contract_id,
                rc.event_id,
                pi.index_code,
                rc.`value`
            FROM
                resource_component rc
            LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
            INNER JOIN (
                SELECT
                    price_index.id,
                    price_index.index_code
                FROM
                    price_index
            ) pi ON rc.component_id = pi.id
            WHERE
                rc.component_id = 3
            AND rc.event_id IS NOT NULL
            GROUP BY
                contractresource.contract_id
        ) t1
    WHERE
        NOT EXISTS (
            SELECT
                *
            FROM
                (
                    SELECT
                        rc.contractresource_id,
                        contractresource.contract_id,
                        rc.event_id,
                        pi.index_code,
                        rc.`value`
                    FROM
                        resource_component rc
                    LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
                    INNER JOIN (
                        SELECT
                            price_index.id,
                            price_index.index_code
                        FROM
                            price_index
                    ) pi ON rc.component_id = pi.id
                    WHERE
                        rc.component_id = 3
                    AND rc.event_id IS NOT NULL
                    GROUP BY
                        contractresource.contract_id
                ) t2
            WHERE
                t2.contractresource_id = t1.contractresource_id
            AND t2.event_id > t1.event_id
        )
) AS S_DISCHARGE ON S_DISCHARGE.contractresource_id = contractresource.id
LEFT JOIN (
    SELECT
        *
    FROM
        (
            SELECT
                rc.contractresource_id,
                contractresource.contract_id,
                rc.event_id,
                pi.index_code,
                rc.`value`
            FROM
                resource_component rc
            LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
            INNER JOIN (
                SELECT
                    price_index.id,
                    price_index.index_code
                FROM
                    price_index
            ) pi ON rc.component_id = pi.id
            WHERE
                rc.component_id = 9
            AND rc.event_id IS NOT NULL
            GROUP BY
                contractresource.contract_id
        ) t1
    WHERE
        NOT EXISTS (
            SELECT
                *
            FROM
                (
                    SELECT
                        rc.contractresource_id,
                        contractresource.contract_id,
                        rc.event_id,
                        pi.index_code,
                        rc.`value`
                    FROM
                        resource_component rc
                    LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
                    INNER JOIN (
                        SELECT
                            price_index.id,
                            price_index.index_code
                        FROM
                            price_index
                    ) pi ON rc.component_id = pi.id
                    WHERE
                        rc.component_id = 9
                    AND rc.event_id IS NOT NULL
                    GROUP BY
                        contractresource.contract_id
                ) t2
            WHERE
                t2.contractresource_id = t1.contractresource_id
            AND t2.event_id > t1.event_id
        )
) AS H2O_DISCHARGE ON H2O_DISCHARGE.contractresource_id = contractresource.id /*Load value*/
LEFT JOIN (
    SELECT
        rc.contractresource_id,
        contractresource.contract_id,
        pi.index_code,
        rc.`value`
    FROM
        resource_component rc
    LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
    INNER JOIN (
        SELECT
            price_index.id,
            price_index.index_code
        FROM
            price_index
    ) pi ON rc.component_id = pi.id
    WHERE
        rc.component_id = 2
    AND rc.event_id IS NULL
    AND rc.bl_id IS NOT NULL
    AND rc.dd_id IS NULL
    AND rc.component_value_stage LIKE '%Load%'
    GROUP BY
        contractresource.contract_id
) load_fe ON load_fe.contractresource_id = contractresource.id
LEFT JOIN (
    SELECT
        rc.contractresource_id,
        contractresource.contract_id,
        pi.index_code,
        rc.`value`
    FROM
        resource_component rc
    LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
    INNER JOIN (
        SELECT
            price_index.id,
            price_index.index_code
        FROM
            price_index
    ) pi ON rc.component_id = pi.id
    WHERE
        rc.component_id = 12
    AND rc.event_id IS NULL
    AND rc.bl_id IS NOT NULL
    AND rc.dd_id IS NULL
    AND rc.component_value_stage LIKE '%Load%'
    GROUP BY
        contractresource.contract_id
) load_si ON load_si.contractresource_id = contractresource.id
LEFT JOIN (
    SELECT
        rc.contractresource_id,
        contractresource.contract_id,
        pi.index_code,
        rc.`value`
    FROM
        resource_component rc
    LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
    INNER JOIN (
        SELECT
            price_index.id,
            price_index.index_code
        FROM
            price_index
    ) pi ON rc.component_id = pi.id
    WHERE
        rc.component_id = 11
    AND rc.event_id IS NULL
    AND rc.bl_id IS NOT NULL
    AND rc.dd_id IS NULL
    AND rc.component_value_stage LIKE '%Load%'
    GROUP BY
        contractresource.contract_id
) load_al ON load_al.contractresource_id = contractresource.id
LEFT JOIN (
    SELECT
        rc.contractresource_id,
        contractresource.contract_id,
        pi.index_code,
        rc.`value`
    FROM
        resource_component rc
    LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
    INNER JOIN (
        SELECT
            price_index.id,
            price_index.index_code
        FROM
            price_index
    ) pi ON rc.component_id = pi.id
    WHERE
        rc.component_id = 10
    AND rc.event_id IS NULL
    AND rc.bl_id IS NOT NULL
    AND rc.dd_id IS NULL
    AND rc.component_value_stage LIKE '%Load%'
    GROUP BY
        contractresource.contract_id
) load_p ON load_p.contractresource_id = contractresource.id
LEFT JOIN (
    SELECT
        rc.contractresource_id,
        contractresource.contract_id,
        pi.index_code,
        rc.`value`
    FROM
        resource_component rc
    LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
    INNER JOIN (
        SELECT
            price_index.id,
            price_index.index_code
        FROM
            price_index
    ) pi ON rc.component_id = pi.id
    WHERE
        rc.component_id = 3
    AND rc.event_id IS NULL
    AND rc.bl_id IS NOT NULL
    AND rc.dd_id IS NULL
    AND rc.component_value_stage LIKE '%Load%'
    GROUP BY
        contractresource.contract_id
) load_s ON load_s.contractresource_id = contractresource.id
LEFT JOIN (

    SELECT
        rc.contractresource_id,
        contractresource.contract_id,
        pi.index_code,
        rc.`value`
    FROM
        resource_component rc
    LEFT JOIN contractresource ON contractresource.id = rc.contractresource_id
    INNER JOIN (
        SELECT
            price_index.id,
            price_index.index_code
        FROM
            price_index
    ) pi ON rc.component_id = pi.id
    WHERE
        rc.component_id = 9
    AND rc.event_id IS NULL
    AND rc.bl_id IS NOT NULL
    AND rc.dd_id IS NULL
    AND rc.component_value_stage LIKE '%Load%'
    GROUP BY
        contractresource.contract_id
) load_h2o ON load_h2o.contractresource_id = contractresource.id