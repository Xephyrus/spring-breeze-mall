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

