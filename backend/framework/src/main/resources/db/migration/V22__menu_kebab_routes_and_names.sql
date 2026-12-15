-- V22：把历史 menu-kebab 补丁纳入 Flyway 迁移链。
-- 重新初始化后 breeze_menu / breeze_store_menu 仍是 camelCase，
-- 原因：这些 2026-11-26/28 补丁只存在于 docker/init/mysql/patches，
-- 未进入 Flyway；V8–V10 只覆盖拼团/砍价/少量残留。
-- 本迁移合并以下补丁（均为幂等 UPDATE）：
--   2026-11-26-menu-kebab-front-route.sql
--   2026-11-26-menu-kebab-names.sql
--   2026-11-26-menu-kebab-routes.sql
--   2026-11-28-store-menu-kebab-front-route.sql
--   2026-11-28-store-menu-kebab-names.sql
--   2026-11-28-store-menu-kebab-paths.sql
--   2026-11-28-store-menu-orphan-cleanup.sql

-- ===== 2026-11-26-menu-kebab-front-route.sql =====
-- =============================================================================
-- 菜单 front_route 命名统一（第三阶段）
--
-- 背景：把 front_route 里最后两处非 kebab 的值统一：
--   'Main'                        → 'main'                        （28 行，分组节点用布局组件）
--   'member/list/memberRecycle'   → 'member/list/member-recycle'  （1 行，回收站页面）
--
-- 生成时间：2026-11-26
-- 幂等性：UPDATE 带 WHERE 旧值，重复执行无副作用。
-- 执行时机：在 docker/init/mysql/breeze.sql 之后。
--
-- 注意：
--   1. 前端 libs/lazyLoading.ts 里保留了 Main/main 两个别名，兼容旧数据；
--   2. 前端 libs/util.ts 的 DEPRECATED_FRONT_ROUTES 已同步成 member-recycle；
--   3. 菜单管理页新增菜单的默认 frontRoute 也已从 'Main' 改为 'main'。
-- =============================================================================
-- 菜单 front_route 命名统一（Main -> main，驼峰 -> kebab）
-- 生成时间：2026-11-26
-- 幂等：UPDATE 带 WHERE 旧值

UPDATE breeze_menu SET front_route = 'main' WHERE front_route = 'Main';
UPDATE breeze_menu SET front_route = 'member/list/member-recycle' WHERE front_route = 'member/list/memberRecycle';

-- ===== 2026-11-26-menu-kebab-names.sql =====
-- =============================================================================
-- 菜单 name / path 统一 kebab-case（阶段 2）
--
-- 背景：路由 name 与 path 里仍混用 camelCase / 下划线，例如
--   name=orderList / path=pcFloor / name=home_index
--   统一为 kebab-case：order-list / pc-floor / home-index
--
-- 生成时间：2026-11-26
-- 幂等性：UPDATE 带 WHERE 旧值，重复执行无副作用。
-- 执行时机：在 docker/init/mysql/breeze.sql 之后。
--
-- 影响：breeze_menu 的 name（71 条规则）、path（57 条规则）。
-- 注意：前端已同步修改 router.push({ name }) / removeTag() / firstRouterName，
--       若只改库不改前端会出现「菜单点了没反应」。
-- =============================================================================
-- 菜单 name / path 统一 kebab-case（阶段 2）
-- 生成时间：2026-11-26
-- 幂等：UPDATE 带 WHERE 旧值

UPDATE breeze_menu SET name = 'stock-reason-manage' WHERE name = 'stockReasonManage';
UPDATE breeze_menu SET name = 'manager-goods-group' WHERE name = 'managerGoodsGroup';
UPDATE breeze_menu SET name = 'overview-statistics' WHERE name = 'overviewStatistics';
UPDATE breeze_menu SET name = 'points-statistics' WHERE name = 'pointsStatistics';
UPDATE breeze_menu SET name = 'deposit-statistics' WHERE name = 'depositStatistics';
UPDATE breeze_menu SET name = 'marketing-statistics' WHERE name = 'marketingStatistics';
UPDATE breeze_menu SET name = 'distribution-statistics' WHERE name = 'distributionStatistics';
UPDATE breeze_menu SET name = 'data-report' WHERE name = 'dataReport';
UPDATE breeze_menu SET name = 'auth-login' WHERE name = 'authLogin';
UPDATE breeze_menu SET name = 'sensitive-words' WHERE name = 'sensitiveWords';
UPDATE breeze_menu SET name = 'app-version' WHERE name = 'appVersion';
UPDATE breeze_menu SET name = 'menu-manage' WHERE name = 'menuManage';
UPDATE breeze_menu SET name = 'member-list' WHERE name = 'memberList';
UPDATE breeze_menu SET name = 'member-recycle' WHERE name = 'memberRecycle';
UPDATE breeze_menu SET name = 'wallet-log' WHERE name = 'walletLog';
UPDATE breeze_menu SET name = 'withdraw-apply' WHERE name = 'withdrawApply';
UPDATE breeze_menu SET name = 'goods-review' WHERE name = 'goodsReview';
UPDATE breeze_menu SET name = 'order-list' WHERE name = 'orderList';
UPDATE breeze_menu SET name = 'after-sale-order' WHERE name = 'afterSaleOrder';
UPDATE breeze_menu SET name = 'order-complaint' WHERE name = 'orderComplaint';
UPDATE breeze_menu SET name = 'after-sale-reason' WHERE name = 'afterSaleReason';
UPDATE breeze_menu SET name = 'goods-manager' WHERE name = 'goodsManager';
UPDATE breeze_menu SET name = 'manager-goods' WHERE name = 'managerGoods';
UPDATE breeze_menu SET name = 'apply-goods' WHERE name = 'applyGoods';
UPDATE breeze_menu SET name = 'goods-category' WHERE name = 'goodsCategory';
UPDATE breeze_menu SET name = 'goods-brand' WHERE name = 'goodsBrand';
UPDATE breeze_menu SET name = 'goods-spec' WHERE name = 'goodsSpec';
UPDATE breeze_menu SET name = 'goods-unit' WHERE name = 'goodsUnit';
UPDATE breeze_menu SET name = 'shop-manager' WHERE name = 'shopManager';
UPDATE breeze_menu SET name = 'shop-list' WHERE name = 'shopList';
UPDATE breeze_menu SET name = 'shop-auth' WHERE name = 'shopAuth';
UPDATE breeze_menu SET name = 'bill-list' WHERE name = 'billList';
UPDATE breeze_menu SET name = 'promotions-manager' WHERE name = 'promotionsManager';
UPDATE breeze_menu SET name = 'pc-floor' WHERE name = 'pcFloor';
UPDATE breeze_menu SET name = 'wap-list' WHERE name = 'wapList';
UPDATE breeze_menu SET name = 'hot-key-word' WHERE name = 'hotKeyWord';
UPDATE breeze_menu SET name = 'article-list' WHERE name = 'articleList';
UPDATE breeze_menu SET name = 'member-statistics' WHERE name = 'memberStatistics';
UPDATE breeze_menu SET name = 'order-statistics' WHERE name = 'orderStatistics';
UPDATE breeze_menu SET name = 'goods-statistics' WHERE name = 'goodsStatistics';
UPDATE breeze_menu SET name = 'traffic-statistics' WHERE name = 'trafficStatistics';
UPDATE breeze_menu SET name = 'payment-log' WHERE name = 'paymentLog';
UPDATE breeze_menu SET name = 'refund-log' WHERE name = 'refundLog';
UPDATE breeze_menu SET name = 'account-statement-bill' WHERE name = 'accountStatementBill';
UPDATE breeze_menu SET name = 'distribution-manager' WHERE name = 'distributionManager';
UPDATE breeze_menu SET name = 'distribution-setting' WHERE name = 'distributionSetting';
UPDATE breeze_menu SET name = 'distribution-goods' WHERE name = 'distributionGoods';
UPDATE breeze_menu SET name = 'distribution-order' WHERE name = 'distributionOrder';
UPDATE breeze_menu SET name = 'notice-message-template' WHERE name = 'noticeMessageTemplate';
UPDATE breeze_menu SET name = 'live-manage' WHERE name = 'liveManage';
UPDATE breeze_menu SET name = 'point-manage' WHERE name = 'pointManage';
UPDATE breeze_menu SET name = 'distribution-cash' WHERE name = 'distributionCash';
UPDATE breeze_menu SET name = 'custom-words' WHERE name = 'customWords';
UPDATE breeze_menu SET name = 'distribution-grade' WHERE name = 'distributionGrade';
UPDATE breeze_menu SET name = 'finance-center' WHERE name = 'financeCenter';
UPDATE breeze_menu SET name = 'timed-task' WHERE name = 'timedTask';
UPDATE breeze_menu SET name = 'paid-member-manage' WHERE name = 'paidMemberManage';
UPDATE breeze_menu SET name = 'wechat-order-list' WHERE name = 'wechatOrderList';
UPDATE breeze_menu SET name = 'wechat-order-manage' WHERE name = 'wechatOrderManage';
UPDATE breeze_menu SET name = 'other-router' WHERE name = 'otherRouter';
UPDATE breeze_menu SET name = 'message-template' WHERE name = 'messageTemplate';
UPDATE breeze_menu SET name = 'home-index' WHERE name = 'home_index';
UPDATE breeze_menu SET name = 'change-password' WHERE name = 'change_password';
UPDATE breeze_menu SET name = 'add-kan-jia-activity-goods' WHERE name = 'add-kanJia-activity-goods';
UPDATE breeze_menu SET name = 'edit-kan-jia-activity-goods' WHERE name = 'edit-kanJia-activity-goods';
UPDATE breeze_menu SET name = 'store-performance-report' WHERE name = 'storePerformanceReport';
UPDATE breeze_menu SET name = 'goods-comparison-report' WHERE name = 'goodsComparisonReport';
UPDATE breeze_menu SET name = 'sales-order-detail-report' WHERE name = 'salesOrderDetailReport';
UPDATE breeze_menu SET name = 'goods-sales-summary-report' WHERE name = 'goodsSalesSummaryReport';
UPDATE breeze_menu SET name = 'distribution-import-record' WHERE name = 'distributionImportRecord';
UPDATE breeze_menu SET name = 'distribution-grade-history' WHERE name = 'distributionGradeHistory';

UPDATE breeze_menu SET path = 'stock-reason-manage' WHERE path = 'stockReasonManage';
UPDATE breeze_menu SET path = 'overview-statistics' WHERE path = 'overviewStatistics';
UPDATE breeze_menu SET path = 'points-statistics' WHERE path = 'pointsStatistics';
UPDATE breeze_menu SET path = 'deposit-statistics' WHERE path = 'depositStatistics';
UPDATE breeze_menu SET path = 'marketing-statistics' WHERE path = 'marketingStatistics';
UPDATE breeze_menu SET path = 'distribution-statistics' WHERE path = 'distributionStatistics';
UPDATE breeze_menu SET path = 'data-report' WHERE path = 'dataReport';
UPDATE breeze_menu SET path = 'auth-login' WHERE path = 'authLogin';
UPDATE breeze_menu SET path = 'sensitive-words' WHERE path = 'sensitiveWords';
UPDATE breeze_menu SET path = 'app-version' WHERE path = 'appVersion';
UPDATE breeze_menu SET path = 'member-list' WHERE path = 'memberList';
UPDATE breeze_menu SET path = 'member-recycle' WHERE path = 'memberRecycle';
UPDATE breeze_menu SET path = 'wallet-log' WHERE path = 'walletLog';
UPDATE breeze_menu SET path = 'withdraw-apply' WHERE path = 'withdrawApply';
UPDATE breeze_menu SET path = 'goods-review' WHERE path = 'goodsReview';
UPDATE breeze_menu SET path = 'order-list' WHERE path = 'orderList';
UPDATE breeze_menu SET path = 'after-sale-order' WHERE path = 'afterSaleOrder';
UPDATE breeze_menu SET path = 'order-complaint' WHERE path = 'orderComplaint';
UPDATE breeze_menu SET path = 'after-sale-reason' WHERE path = 'afterSaleReason';
UPDATE breeze_menu SET path = 'manager-goods' WHERE path = 'managerGoods';
UPDATE breeze_menu SET path = 'apply-goods' WHERE path = 'applyGoods';
UPDATE breeze_menu SET path = 'goods-category' WHERE path = 'goodsCategory';
UPDATE breeze_menu SET path = 'goods-brand' WHERE path = 'goodsBrand';
UPDATE breeze_menu SET path = 'goods-spec' WHERE path = 'goodsSpec';
UPDATE breeze_menu SET path = 'goods-unit' WHERE path = 'goodsUnit';
UPDATE breeze_menu SET path = 'shop-list' WHERE path = 'shopList';
UPDATE breeze_menu SET path = 'shop-auth' WHERE path = 'shopAuth';
UPDATE breeze_menu SET path = 'bill-list' WHERE path = 'billList';
UPDATE breeze_menu SET path = 'pc-floor' WHERE path = 'pcFloor';
UPDATE breeze_menu SET path = 'wap-list' WHERE path = 'wapList';
UPDATE breeze_menu SET path = 'hot-key-word' WHERE path = 'hotKeyWord';
UPDATE breeze_menu SET path = 'article-list' WHERE path = 'articleList';
UPDATE breeze_menu SET path = 'member-statistics' WHERE path = 'memberStatistics';
UPDATE breeze_menu SET path = 'order-statistics' WHERE path = 'orderStatistics';
UPDATE breeze_menu SET path = 'goods-statistics' WHERE path = 'goodsStatistics';
UPDATE breeze_menu SET path = 'traffic-statistics' WHERE path = 'trafficStatistics';
UPDATE breeze_menu SET path = 'payment-log' WHERE path = 'paymentLog';
UPDATE breeze_menu SET path = 'refund-log' WHERE path = 'refundLog';
UPDATE breeze_menu SET path = 'account-statement-bill' WHERE path = 'accountStatementBill';
UPDATE breeze_menu SET path = 'distribution-setting' WHERE path = 'distributionSetting';
UPDATE breeze_menu SET path = 'distribution-goods' WHERE path = 'distributionGoods';
UPDATE breeze_menu SET path = 'distribution-order' WHERE path = 'distributionOrder';
UPDATE breeze_menu SET path = 'notice-message-template' WHERE path = 'noticeMessageTemplate';
UPDATE breeze_menu SET path = 'distribution-cash' WHERE path = 'distributionCash';
UPDATE breeze_menu SET path = 'custom-words' WHERE path = 'customWords';
UPDATE breeze_menu SET path = 'distribution-grade' WHERE path = 'distributionGrade';
UPDATE breeze_menu SET path = 'theme-setting' WHERE path = 'themeSetting';
UPDATE breeze_menu SET path = 'category-setting' WHERE path = 'categorySetting';
UPDATE breeze_menu SET path = 'wechat-order-list' WHERE path = 'wechatOrderList';
UPDATE breeze_menu SET path = '/floor-list/main' WHERE path = '/floorList/main';
UPDATE breeze_menu SET path = '/floor-list/renovation' WHERE path = '/floorList/renovation';
UPDATE breeze_menu SET path = 'message-template' WHERE path = 'messageTemplate';
UPDATE breeze_menu SET path = 'goods/goods-info/goods-detail' WHERE path = 'goods/goods-info/goodsDetail';
UPDATE breeze_menu SET path = 'promotions/add-kan-jia-activity-goods' WHERE path = 'promotions/add-kanJia-activity-goods';
UPDATE breeze_menu SET path = 'promotions/edit-kan-jia-activity-goods' WHERE path = 'promotions/edit-kanJia-activity-goods';
UPDATE breeze_menu SET path = 'distribution-import-record' WHERE path = 'distributionImportRecord';
UPDATE breeze_menu SET path = 'distribution-grade-history' WHERE path = 'distributionGradeHistory';

-- ===== 2026-11-26-menu-kebab-routes.sql =====
-- =============================================================================
-- 菜单 front_route 与前端文件命名规范对齐（camelCase / PascalCase → kebab-case）
--
-- 背景：apps/manager 的视图文件统一改为 kebab-case
--       例：distributionCash.vue → distribution-cash.vue
--           LotteryManage.vue    → lottery-manage.vue
--       后端菜单 breeze_menu.front_route 存的是「视图文件路径」，必须同步，
--       否则菜单点进去是空白页。
--
-- 生成时间：2026-11-26
-- 幂等性：每条 UPDATE 都带 WHERE front_route = 旧值，重复执行无副作用。
-- 执行时机：在 docker/init/mysql/breeze.sql 之后（或对已运行库直接执行）。
--
-- 影响行数：38（breeze_menu）。另有若干菜单的 front_route 未变（本来就是 kebab），
--   以及 15 条无法直接命中文件的，已确认由前端 VIEW_ALIASES 映射或
--   DEPRECATED_FRONT_ROUTES 跳过，无需改动。
-- =============================================================================
UPDATE breeze_menu SET front_route = 'procurement/reason/reason-manage' WHERE id = 102162342145425438 AND front_route = 'procurement/reason/reasonManage';
UPDATE breeze_menu SET front_route = 'promotions/lottery/lottery-manage' WHERE id = 102162342145425439 AND front_route = 'promotions/lottery/LotteryManage';
UPDATE breeze_menu SET front_route = 'sys/setting-manage/setting-manage' WHERE id = 1349246048900243456 AND front_route = 'sys/setting-manage/settingManage';
UPDATE breeze_menu SET front_route = 'sys/oss-manage/oss-manage' WHERE id = 1349246347597602816 AND front_route = 'sys/oss-manage/ossManage';
UPDATE breeze_menu SET front_route = 'sys/setting-manage/setting-manage' WHERE id = 1349246896661356544 AND front_route = 'sys/setting-manage/settingManage';
UPDATE breeze_menu SET front_route = 'sys/setting-manage/setting-manage' WHERE id = 1349247081504333824 AND front_route = 'sys/setting-manage/settingManage';
UPDATE breeze_menu SET front_route = 'sys/user-manage/user-manage' WHERE id = 1349254815809298432 AND front_route = 'sys/user-manage/userManage';
UPDATE breeze_menu SET front_route = 'sys/department-manage/department-manage' WHERE id = 1349255214977015808 AND front_route = 'sys/department-manage/departmentManage';
UPDATE breeze_menu SET front_route = 'sys/role-manage/role-manage' WHERE id = 1349255404425338880 AND front_route = 'sys/role-manage/roleManage';
UPDATE breeze_menu SET front_route = 'sys/log-manage/log-manage' WHERE id = 1349256082979840000 AND front_route = 'sys/log-manage/logManage';
UPDATE breeze_menu SET front_route = 'sys/app-version/app-version' WHERE id = 1357584224760102912 AND front_route = 'sys/app-version/appVersion';
UPDATE breeze_menu SET front_route = 'sys/menu-manage/menu-manage' WHERE id = 1357873097859923969 AND front_route = 'sys/menu-manage/menuManage';
UPDATE breeze_menu SET front_route = 'member/advance/wallet-log' WHERE id = 1367042664410644480 AND front_route = 'member/advance/walletLog';
UPDATE breeze_menu SET front_route = 'member/advance/withdraw-apply' WHERE id = 1367042804944994305 AND front_route = 'member/advance/withdrawApply';
UPDATE breeze_menu SET front_route = 'order/order/order-list' WHERE id = 1367043642379730944 AND front_route = 'order/order/orderList';
UPDATE breeze_menu SET front_route = 'order/after-order/after-sale-order' WHERE id = 1367043980407078912 AND front_route = 'order/after-order/afterSaleOrder';
UPDATE breeze_menu SET front_route = 'order/after-order/order-complaint' WHERE id = 1367044121163726848 AND front_route = 'order/after-order/orderComplaint';
UPDATE breeze_menu SET front_route = 'order/after-order/after-sale' WHERE id = 1367044247978508288 AND front_route = 'order/after-order/afterSale';
UPDATE breeze_menu SET front_route = 'goods/goods-info/goods-apply' WHERE id = 1367045630710513664 AND front_route = 'goods/goods-info/goodsApply';
UPDATE breeze_menu SET front_route = 'seller/shop/shop-list' WHERE id = 1367048832210173952 AND front_route = 'seller/shop/shopList';
UPDATE breeze_menu SET front_route = 'seller/shop/shop-audit-list' WHERE id = 1367048967635861504 AND front_route = 'seller/shop/shopAuditList';
UPDATE breeze_menu SET front_route = 'page-decoration/floor-list' WHERE id = 1367050530030878720 AND front_route = 'page-decoration/floorList';
UPDATE breeze_menu SET front_route = 'page-decoration/wap/wap-list' WHERE id = 1367050673312497664 AND front_route = 'page-decoration/wap/wapList';
UPDATE breeze_menu SET front_route = 'page/article-manage/hot-words' WHERE id = 1367050829697122304 AND front_route = 'page/article-manage/hotWords';
UPDATE breeze_menu SET front_route = 'page/article-manage/article-category' WHERE id = 1367050939084570624 AND front_route = 'page/article-manage/ArticleCategory';
UPDATE breeze_menu SET front_route = 'page/article-manage/article-list' WHERE id = 1367051048232943616 AND front_route = 'page/article-manage/articleList';
UPDATE breeze_menu SET front_route = 'order/flow/payment-log' WHERE id = 1372808148565360640 AND front_route = 'order/flow/paymentLog';
UPDATE breeze_menu SET front_route = 'order/flow/refund-log' WHERE id = 1372808352295288832 AND front_route = 'order/flow/refundLog';
UPDATE breeze_menu SET front_route = 'seller/bill/account-statement-bill' WHERE id = 1373791578371391488 AND front_route = 'seller/bill/accountStatementBill';
UPDATE breeze_menu SET front_route = 'distribution/distribution-setting' WHERE id = 1374177618072436736 AND front_route = 'distribution/distributionSetting';
UPDATE breeze_menu SET front_route = 'distribution/distribution-goods' WHERE id = 1374177789581721600 AND front_route = 'distribution/distributionGoods';
UPDATE breeze_menu SET front_route = 'distribution/distribution-order' WHERE id = 1374177910411231232 AND front_route = 'distribution/distributionOrder';
UPDATE breeze_menu SET front_route = 'sys/message/notice-message-template' WHERE id = 1376450662098796544 AND front_route = 'sys/message/noticeMessageTemplate';
UPDATE breeze_menu SET front_route = 'distribution/distribution-cash' WHERE id = 1410862675914764290 AND front_route = 'distribution/distributionCash';
UPDATE breeze_menu SET front_route = 'distribution/distribution-grade' WHERE id = 1495665663207432193 AND front_route = 'distribution/distributionGrade';
UPDATE breeze_menu SET front_route = 'finance/wallet-log' WHERE id = 1996010100000000006 AND front_route = 'finance/walletLog';
UPDATE breeze_menu SET front_route = 'member/benefit/benefit-delivery-records' WHERE id = 2121558191760000006 AND front_route = 'member/benefit/BenefitDeliveryRecords';
UPDATE breeze_menu SET front_route = 'order/wechat/order-list' WHERE id = 2121900000000000001 AND front_route = 'order/wechat/orderList';

-- ===== 2026-11-28-store-menu-kebab-front-route.sql =====
-- =============================================================================
-- breeze_store_menu.front_route 统一为 kebab-case（幂等）
--
-- 背景：商家端 views/ 下的页面文件已统一 kebab-case，菜单表存的是视图相对路径，
--       因此必须同步，否则菜单点进去会空白（lazyLoading 找不到视图）。
--
-- 由 scripts 依据重命名映射生成；只用 UPDATE ... WHERE 旧值，可重复执行。
-- 用法：mysql -u root -p breeze < backend/DB/store-menu-kebab-front-route.sql
--
-- 共 53 条
-- =============================================================================

UPDATE breeze_store_menu SET front_route = 'appointment/components/service-area-fence' WHERE front_route = 'appointment/components/ServiceAreaFence';
UPDATE breeze_store_menu SET front_route = 'appointment/components/system-form-field-preview' WHERE front_route = 'appointment/components/SystemFormFieldPreview';
UPDATE breeze_store_menu SET front_route = 'appointment/in-store-settings' WHERE front_route = 'appointment/inStoreSettings';
UPDATE breeze_store_menu SET front_route = 'appointment/on-site-settings' WHERE front_route = 'appointment/onSiteSettings';
UPDATE breeze_store_menu SET front_route = 'appointment/service-calendar' WHERE front_route = 'appointment/serviceCalendar';
UPDATE breeze_store_menu SET front_route = 'appointment/service-staff-list' WHERE front_route = 'appointment/serviceStaffList';
UPDATE breeze_store_menu SET front_route = 'appointment/system-form-designer' WHERE front_route = 'appointment/systemFormDesigner';
UPDATE breeze_store_menu SET front_route = 'appointment/system-form-list' WHERE front_route = 'appointment/systemFormList';
UPDATE breeze_store_menu SET front_route = 'appointment/work-order-list' WHERE front_route = 'appointment/workOrderList';
UPDATE breeze_store_menu SET front_route = 'distribution/data-json' WHERE front_route = 'distribution/dataJson';
UPDATE breeze_store_menu SET front_route = 'distribution/distribution-goods' WHERE front_route = 'distribution/distributionGoods';
UPDATE breeze_store_menu SET front_route = 'distribution/distribution-order' WHERE front_route = 'distribution/distributionOrder';
UPDATE breeze_store_menu SET front_route = 'forget-password' WHERE front_route = 'ForgetPassword';
UPDATE breeze_store_menu SET front_route = 'goods/card-key/card-key-pool' WHERE front_route = 'goods/card-key/cardKeyPool';
UPDATE breeze_store_menu SET front_route = 'goods/goods-seller/alert-quantity' WHERE front_route = 'goods/goods-seller/alertQuantity';
UPDATE breeze_store_menu SET front_route = 'goods/goods-seller/alert-quantity-warn' WHERE front_route = 'goods/goods-seller/alertQuantityWarn';
UPDATE breeze_store_menu SET front_route = 'goods/goods-seller/components/appointment-publish-panel' WHERE front_route = 'goods/goods-seller/components/AppointmentPublishPanel';
UPDATE breeze_store_menu SET front_route = 'goods/goods-seller/components/goods-import-dialog' WHERE front_route = 'goods/goods-seller/components/GoodsImportDialog';
UPDATE breeze_store_menu SET front_route = 'goods/goods-seller/draft-goods' WHERE front_route = 'goods/goods-seller/draftGoods';
UPDATE breeze_store_menu SET front_route = 'goods/goods-seller/goods-operation' WHERE front_route = 'goods/goods-seller/goodsOperation';
UPDATE breeze_store_menu SET front_route = 'goods/goods-seller/goods-operation-first' WHERE front_route = 'goods/goods-seller/goodsOperationFirst';
UPDATE breeze_store_menu SET front_route = 'goods/goods-seller/goods-operation-sec' WHERE front_route = 'goods/goods-seller/goodsOperationSec';
UPDATE breeze_store_menu SET front_route = 'goods/goods-seller/goods-operation-third' WHERE front_route = 'goods/goods-seller/goodsOperationThird';
UPDATE breeze_store_menu SET front_route = 'main' WHERE front_route = 'Main';
UPDATE breeze_store_menu SET front_route = 'member/member-comment' WHERE front_route = 'member/memberComment';
UPDATE breeze_store_menu SET front_route = 'order/after-order/order-complaint' WHERE front_route = 'order/after-order/orderComplaint';
UPDATE breeze_store_menu SET front_route = 'order/after-order/order-complaint-detail' WHERE front_route = 'order/after-order/orderComplaintDetail';
UPDATE breeze_store_menu SET front_route = 'order/after-order/return-goods-order' WHERE front_route = 'order/after-order/returnGoodsOrder';
UPDATE breeze_store_menu SET front_route = 'order/after-order/return-money-order' WHERE front_route = 'order/after-order/returnMoneyOrder';
UPDATE breeze_store_menu SET front_route = 'order/after-order/reurn-goods-order-detail' WHERE front_route = 'order/after-order/reurnGoodsOrderDetail';
UPDATE breeze_store_menu SET front_route = 'order/order/export-order-deliver' WHERE front_route = 'order/order/exportOrderDeliver';
UPDATE breeze_store_menu SET front_route = 'order/order/order-detail' WHERE front_route = 'order/order/orderDetail';
UPDATE breeze_store_menu SET front_route = 'order/order/order-list' WHERE front_route = 'order/order/orderList';
UPDATE breeze_store_menu SET front_route = 'order/order/order-verification' WHERE front_route = 'order/order/orderVerification';
UPDATE breeze_store_menu SET front_route = 'order/order/virtual-order-list' WHERE front_route = 'order/order/virtualOrderList';
UPDATE breeze_store_menu SET front_route = 'promotion/live/add-live' WHERE front_route = 'promotion/live/addLive';
UPDATE breeze_store_menu SET front_route = 'promotion/live/live-goods' WHERE front_route = 'promotion/live/liveGoods';
UPDATE breeze_store_menu SET front_route = 'shop/address-manage' WHERE front_route = 'shop/addressManage';
UPDATE breeze_store_menu SET front_route = 'shop/bill/account-statement-bill' WHERE front_route = 'shop/bill/accountStatementBill';
UPDATE breeze_store_menu SET front_route = 'shop/bill/bill-detail' WHERE front_route = 'shop/bill/billDetail';
UPDATE breeze_store_menu SET front_route = 'shop/bill/store-bill' WHERE front_route = 'shop/bill/storeBill';
UPDATE breeze_store_menu SET front_route = 'shop/floor-list' WHERE front_route = 'shop/floorList';
UPDATE breeze_store_menu SET front_route = 'shop/ship/ship-template' WHERE front_route = 'shop/ship/shipTemplate';
UPDATE breeze_store_menu SET front_route = 'shop/shop-address' WHERE front_route = 'shop/shopAddress';
UPDATE breeze_store_menu SET front_route = 'shop/shop-info' WHERE front_route = 'shop/shopInfo';
UPDATE breeze_store_menu SET front_route = 'shop/shop-setting' WHERE front_route = 'shop/shopSetting';
UPDATE breeze_store_menu SET front_route = 'shop/system/clerk/clerk-manage' WHERE front_route = 'shop/system/clerk/clerkManage';
UPDATE breeze_store_menu SET front_route = 'shop/system/department/store-department-manage' WHERE front_route = 'shop/system/department/storeDepartmentManage';
UPDATE breeze_store_menu SET front_route = 'shop/system/role/store-role-manage' WHERE front_route = 'shop/system/role/storeRoleManage';
UPDATE breeze_store_menu SET front_route = 'shop/wap/wap-list' WHERE front_route = 'shop/wap/wapList';
UPDATE breeze_store_menu SET front_route = 'statistics/order/order-detail' WHERE front_route = 'statistics/order/orderDetail';
UPDATE breeze_store_menu SET front_route = 'statistics/order/refund-order' WHERE front_route = 'statistics/order/refundOrder';
UPDATE breeze_store_menu SET front_route = 'sys/oss-manage/oss-manage' WHERE front_route = 'sys/oss-manage/ossManage';

UPDATE breeze_store_menu SET front_route = 'order/receipt-manager/receipt' WHERE front_route = 'order/receiptManager/receipt';

-- ===== 2026-11-28-store-menu-kebab-names.sql =====
-- =============================================================================
-- breeze_store_menu.name 统一为 kebab-case（幂等）
--
-- 背景：前端路由名与菜单 name 一一对应（util.initRouterNode 直接拿 name 注册路由），
--       改名后必须同步数据库，否则动态路由注册的名字与代码里的 name 引用对不上。
--
-- 共 40 条；只用 UPDATE ... WHERE 旧值，可重复执行。
-- 用法：mysql -u root -p breeze < backend/DB/store-menu-kebab-names.sql
-- =============================================================================

UPDATE breeze_store_menu SET name = 'procurement-stock-list' WHERE name = 'procurementStockList';
UPDATE breeze_store_menu SET name = 'procurement-purchase-order-list' WHERE name = 'procurementPurchaseOrderList';
UPDATE breeze_store_menu SET name = 'procurement-inbound-list' WHERE name = 'procurementInboundList';
UPDATE breeze_store_menu SET name = 'procurement-inventory-count-list' WHERE name = 'procurementInventoryCountList';
UPDATE breeze_store_menu SET name = 'procurement-damage-report-list' WHERE name = 'procurementDamageReportList';
UPDATE breeze_store_menu SET name = 'stock-warning-manage' WHERE name = 'stockWarningManage';
UPDATE breeze_store_menu SET name = 'alert-quantity-warn' WHERE name = 'alertQuantityWarn';
UPDATE breeze_store_menu SET name = 'stock-manage' WHERE name = 'stockManage';
UPDATE breeze_store_menu SET name = 'stock-outbound-list' WHERE name = 'stockOutboundList';
UPDATE breeze_store_menu SET name = 'stock-flow-list' WHERE name = 'stockFlowList';
UPDATE breeze_store_menu SET name = 'oss-manage' WHERE name = 'ossManage';
UPDATE breeze_store_menu SET name = 'order-verification' WHERE name = 'orderVerification';
UPDATE breeze_store_menu SET name = 'address-manage' WHERE name = 'addressManage';
UPDATE breeze_store_menu SET name = 'shop-info' WHERE name = 'shopInfo';
UPDATE breeze_store_menu SET name = 'data-report' WHERE name = 'dataReport';
UPDATE breeze_store_menu SET name = 'main' WHERE name = 'Main';
UPDATE breeze_store_menu SET name = 'order-list' WHERE name = 'orderList';
UPDATE breeze_store_menu SET name = 'member-comment' WHERE name = 'memberComment';
UPDATE breeze_store_menu SET name = 'return-goods-order' WHERE name = 'returnGoodsOrder';
UPDATE breeze_store_menu SET name = 'return-money-order' WHERE name = 'returnMoneyOrder';
UPDATE breeze_store_menu SET name = 'order-complaint' WHERE name = 'orderComplaint';
UPDATE breeze_store_menu SET name = 'store-bill' WHERE name = 'storeBill';
UPDATE breeze_store_menu SET name = 'live-goods' WHERE name = 'liveGoods';
UPDATE breeze_store_menu SET name = 'distribution-goods' WHERE name = 'distributionGoods';
UPDATE breeze_store_menu SET name = 'distribution-order' WHERE name = 'distributionOrder';
UPDATE breeze_store_menu SET name = 'goods-statistics' WHERE name = 'goodsStatistics';
UPDATE breeze_store_menu SET name = 'order-statistics' WHERE name = 'orderStatistics';
UPDATE breeze_store_menu SET name = 'traffic-statistics' WHERE name = 'trafficStatistics';
UPDATE breeze_store_menu SET name = 'ship-template' WHERE name = 'shipTemplate';
UPDATE breeze_store_menu SET name = 'shop-setting' WHERE name = 'shopSetting';
UPDATE breeze_store_menu SET name = 'shop-address' WHERE name = 'shopAddress';
UPDATE breeze_store_menu SET name = 'message-index' WHERE name = 'message_index';
UPDATE breeze_store_menu SET name = 'clerk-manage' WHERE name = '\nclerkManage';
UPDATE breeze_store_menu SET name = 'store-department-manage' WHERE name = 'storeDepartmentManage';
UPDATE breeze_store_menu SET name = 'store-role-manage' WHERE name = 'storeRoleManage';
UPDATE breeze_store_menu SET name = 'floor-list' WHERE name = 'floorList';
UPDATE breeze_store_menu SET name = 'wap-list' WHERE name = 'wapList';
UPDATE breeze_store_menu SET name = 'forget-password' WHERE name = 'forgetPassword';
UPDATE breeze_store_menu SET name = 'home-index' WHERE name = 'home_index';
UPDATE breeze_store_menu SET name = 'change-password' WHERE name = 'change_pass';

-- ===== 2026-11-28-store-menu-kebab-paths.sql =====
-- =============================================================================
-- breeze_store_menu.path 统一为 kebab-case（幂等）
--
-- 背景：前端路由 path 由菜单 path 拼装（util.registerDynamicRoutes），
--       文件名/name 已 kebab 化，path 不统一会让 URL 风格混杂。
--
-- 注意：这是**破坏性**变更——旧 URL（如 /orderList）会 404，属计划内确认项。
-- 共 33 条；只用 UPDATE ... WHERE 旧值，可重复执行。
-- 用法：mysql -u root -p breeze < backend/DB/store-menu-kebab-paths.sql
-- =============================================================================

UPDATE breeze_store_menu SET path = 'procurement-purchase-order-list' WHERE path = 'procurementPurchaseOrderList';
UPDATE breeze_store_menu SET path = 'procurement-inbound-list' WHERE path = 'procurementInboundList';
UPDATE breeze_store_menu SET path = 'procurement-inventory-count-list' WHERE path = 'procurementInventoryCountList';
UPDATE breeze_store_menu SET path = 'procurement-damage-report-list' WHERE path = 'procurementDamageReportList';
UPDATE breeze_store_menu SET path = 'alert-quantity-warn' WHERE path = 'alertQuantityWarn';
UPDATE breeze_store_menu SET path = 'stock-outbound-list' WHERE path = 'stockOutboundList';
UPDATE breeze_store_menu SET path = 'stock-flow-list' WHERE path = 'stockFlowList';
UPDATE breeze_store_menu SET path = 'oss-manage' WHERE path = 'ossManage';
UPDATE breeze_store_menu SET path = 'order-verification' WHERE path = 'orderVerification';
UPDATE breeze_store_menu SET path = 'address-manage' WHERE path = 'addressManage';
UPDATE breeze_store_menu SET path = 'shop-info' WHERE path = 'shopInfo';
UPDATE breeze_store_menu SET path = 'data-report' WHERE path = 'dataReport';
UPDATE breeze_store_menu SET path = 'order-list' WHERE path = 'orderList';
UPDATE breeze_store_menu SET path = 'member-comment' WHERE path = 'memberComment';
UPDATE breeze_store_menu SET path = 'return-goods-order' WHERE path = 'returnGoodsOrder';
UPDATE breeze_store_menu SET path = 'return-money-order' WHERE path = 'returnMoneyOrder';
UPDATE breeze_store_menu SET path = 'order-complaint' WHERE path = 'orderComplaint';
UPDATE breeze_store_menu SET path = 'store-bill' WHERE path = 'storeBill';
UPDATE breeze_store_menu SET path = 'live-goods' WHERE path = 'liveGoods';
UPDATE breeze_store_menu SET path = 'distribution-goods' WHERE path = 'distributionGoods';
UPDATE breeze_store_menu SET path = 'distribution-order' WHERE path = 'distributionOrder';
UPDATE breeze_store_menu SET path = 'goods-statistics' WHERE path = 'goodsStatistics';
UPDATE breeze_store_menu SET path = 'order-statistics' WHERE path = 'orderStatistics';
UPDATE breeze_store_menu SET path = 'traffic-statistics' WHERE path = 'trafficStatistics';
UPDATE breeze_store_menu SET path = 'ship-template' WHERE path = 'shipTemplate';
UPDATE breeze_store_menu SET path = 'shop-setting' WHERE path = 'shopSetting';
UPDATE breeze_store_menu SET path = 'shop-address' WHERE path = 'shopAddress';
UPDATE breeze_store_menu SET path = 'clerk-manage' WHERE path = '\nclerkManage';
UPDATE breeze_store_menu SET path = 'store-department-manage' WHERE path = 'storeDepartmentManage';
UPDATE breeze_store_menu SET path = 'store-role-manage' WHERE path = 'storeRoleManage';
UPDATE breeze_store_menu SET path = 'floor-list' WHERE path = 'floorList';
UPDATE breeze_store_menu SET path = 'wap-list' WHERE path = 'wapList';
UPDATE breeze_store_menu SET path = 'forget-password' WHERE path = 'forgetPassword';

-- ===== 2026-11-28-store-menu-orphan-cleanup.sql =====
-- =============================================================================
-- 清理商家端菜单中的孤儿节点（幂等）
--
-- 背景：breeze_store_menu 里存在 parent_id 指向已删除节点的行
--       （例如 id=1784768265218302 的「素材管理」，父节点 136704626214678528 已不存在）。
--       孤儿节点会被后端当成一级菜单返回，进而在前端注册出与正常菜单同名的路由，
--       表现为「同一个菜单出现两次，点第二个跳到第一个」。
--
-- 处理：把父节点不存在的行软删除（delete_flag = 1），不物理删除，便于回滚。
-- 用法：mysql -u root -p breeze < backend/DB/store-menu-orphan-cleanup.sql
-- =============================================================================

UPDATE breeze_store_menu AS m
LEFT JOIN breeze_store_menu AS p ON m.parent_id = p.id
SET m.delete_flag = 1
WHERE IFNULL(m.parent_id, '') <> ''
  AND p.id IS NULL
  AND IFNULL(m.delete_flag, 0) = 0;
