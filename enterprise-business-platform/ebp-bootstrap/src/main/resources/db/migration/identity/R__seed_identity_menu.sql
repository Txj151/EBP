-- 菜单种子数据（可重复执行）
-- component 存前端模块相对路径，前端拼成 /src/modules/{component}.vue
-- 目录节点统一使用 layouts/components/RouteGroup

INSERT INTO ebp_identity.iam_menu
    (id, tenant_id, parent_id, menu_code, menu_name, menu_type, path, component, icon,
     permission_code, sort_no, visible, keep_alive, created_by, updated_by)
VALUES
-- 数据分析
(1000000000000001001, 0, 0, 'analytics', '数据分析', 1, '/analytics', 'layouts/components/RouteGroup', 'DataLine', '', 10, 1, 0, 0, 0),
(1000000000000001002, 0, 1000000000000001001, 'analytics.dashboard', '仪表盘', 2, 'dashboard',
 'analytics/views/DashboardView', '', 'bi:dashboard:view', 1, 1, 0, 0, 0),

-- 权限中心
(1000000000000001011, 0, 0, 'identity', '权限中心', 1, '/identity', 'layouts/components/RouteGroup', 'User', '', 20, 1, 0, 0, 0),
(1000000000000001012, 0, 1000000000000001011, 'identity.user.list', '用户管理', 2, 'users',
 'identity/views/UserListView', '', 'iam:user:list', 1, 1, 1, 0, 0),
(1000000000000001013, 0, 1000000000000001011, 'identity.role.list', '角色管理', 2, 'roles',
 'identity/views/RoleListView', '', 'iam:role:list', 2, 1, 1, 0, 0),
(1000000000000001014, 0, 1000000000000001011, 'identity.menu.list', '菜单管理', 2, 'menus',
 'identity/views/MenuListView', '', 'iam:menu:list', 3, 1, 1, 0, 0),

-- 租户中心
(1000000000000001021, 0, 0, 'tenant', '租户中心', 1, '/tenant', 'layouts/components/RouteGroup', 'OfficeBuilding', '', 30, 1, 0, 0, 0),
(1000000000000001022, 0, 1000000000000001021, 'tenant.info.list', '租户管理', 2, 'list',
 'tenant/views/TenantListView', '', 'tenant:info:list', 1, 1, 1, 0, 0),

-- 组织管理
(1000000000000001031, 0, 0, 'organization', '组织管理', 1, '/organization', 'layouts/components/RouteGroup', 'Share', '', 40, 1, 0, 0, 0),
(1000000000000001032, 0, 1000000000000001031, 'organization.department.list', '部门管理', 2, 'departments',
 'organization/views/DepartmentView', '', 'org:department:list', 1, 1, 1, 0, 0),
-- 交易中心
(1000000000000001041, 0, 0, 'transaction', '交易中心', 1, '/transaction', 'layouts/components/RouteGroup', 'ShoppingCart', '', 50, 1, 0, 0, 0),
(1000000000000001042, 0, 1000000000000001041, 'transaction.order.list', '订单管理', 2, 'orders',
 'transaction/views/OrderListView', '', 'txn:order:list', 1, 1, 1, 0, 0),

-- 工作流
(1000000000000001051, 0, 0, 'workflow', '工作流', 1, '/workflow', 'layouts/components/RouteGroup', 'Connection', '', 60, 1, 0, 0, 0),
(1000000000000001052, 0, 1000000000000001051, 'workflow.task.list', '我的待办', 2, 'tasks',
 'workflow/views/TaskListView', '', 'wf:task:list', 1, 1, 1, 0, 0),

-- 消息中心
(1000000000000001061, 0, 0, 'notification', '消息中心', 1, '/notification', 'layouts/components/RouteGroup', 'Bell', '', 70, 1, 0, 0, 0),
(1000000000000001062, 0, 1000000000000001061, 'notification.center', '通知中心', 2, 'center',
 'notification/views/NotificationCenterView', '', 'msg:notification:list', 1, 1, 1, 0, 0),

-- 开放平台
(1000000000000001071, 0, 0, 'integration', '开放平台', 1, '/integration', 'layouts/components/RouteGroup', 'Link', '', 80, 1, 0, 0, 0),
(1000000000000001072, 0, 1000000000000001071, 'integration.app.list', '应用管理', 2, 'apps',
 'integration/views/AppListView', '', 'intg:app:list', 1, 1, 1, 0, 0),

-- 系统管理
(1000000000000001081, 0, 0, 'platform', '系统管理', 1, '/system', 'layouts/components/RouteGroup', 'Setting', '', 90, 1, 0, 0, 0),
(1000000000000001082, 0, 1000000000000001081, 'platform.dict.list', '字典管理', 2, 'dicts',
 'platform/views/DictListView', '', 'sys:dict:list', 1, 1, 1, 0, 0)

ON DUPLICATE KEY UPDATE menu_name       = VALUES(menu_name),
                        menu_type       = VALUES(menu_type),
                        path            = VALUES(path),
                        component       = VALUES(component),
                        icon            = VALUES(icon),
                        permission_code = VALUES(permission_code),
                        sort_no         = VALUES(sort_no),
                        visible         = VALUES(visible),
                        keep_alive      = VALUES(keep_alive);
