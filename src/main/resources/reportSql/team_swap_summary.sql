select * from
(select team_id,swap_type,swap_contract,sum(open_qty*size) as qty ,current_price,sum(market_amount) as market_amount,
SUM(profit) as profit,sum(open_qty*open_price*size)  as open_price
from derivative_swap 
where close_qty = 0 GROUP BY team_id,swap_type,swap_contract)a
WHERE 