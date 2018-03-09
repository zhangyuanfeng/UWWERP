SELECT
	DATE_FORMAT(market_element_data.element_date,'%Y-%m') AS element_date,
	price_index.index_code,
	AVG(market_element_data.element_value) AS element_value
FROM
	market_element_data
LEFT JOIN price_index ON price_index.id = market_element_data.element_id
WHERE
	price_index.index_type_id = 14