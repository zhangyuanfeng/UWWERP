-- message 模块
INSERT INTO `erp`.`function_menu_def` (`menu_view_name`, `level`, `basic_function`) VALUES ('messageView', '1', '1');

-- 为每个用户添加该权限
INSERT INTO `erp`.`user_menu_access` (`user_id`, `function_id`, `access_flag`) 
SELECT  u.id, f.id, 1
FROM `user` u
LEFT JOIN(
	SELECT f.id FROM function_menu_def f WHERE f.menu_view_name = 'messageView'
)f on 1=1 ;

