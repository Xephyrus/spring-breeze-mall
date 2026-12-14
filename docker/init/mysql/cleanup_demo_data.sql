-- =============================================================================
-- breeze 演示数据清理脚本
-- 用途：在已初始化的库上执行，清空业务演示数据，保留系统底座
-- 使用前请先备份数据库！
--
-- 保留：
--   表结构全部保留
--   breeze_admin_user / breeze_setting / breeze_menu / breeze_store_menu / breeze_user_role
--   breeze_role / breeze_role_menu（即使当前为空也保留）
--   breeze_region（行政区划）
--   breeze_logistics / breeze_after_sale_reason / breeze_goods_unit
--   breeze_sensitive_words / breeze_custom_words
--   breeze_notice_message / breeze_notice_message_template
--   breeze_member_grade / breeze_member_level
--   breeze_article_category
--   breeze_sms_sign / breeze_sms_template
--   breeze_wechat_mp_message / breeze_wechat_message
--   breeze_app_version
--   xxl_job_group / xxl_job_info / xxl_job_user / xxl_job_lock
--
-- 清空：商品/类目/品牌/店铺/会员/订单/营销/统计等演示业务数据
-- =============================================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ---------- 售后 ----------
TRUNCATE TABLE `breeze_after_sale`;
TRUNCATE TABLE `breeze_after_sale_log`;

-- ---------- 文章（保留分类） ----------
TRUNCATE TABLE `breeze_article`;

-- ---------- 类目 / 品牌 / 规格参数 ----------
TRUNCATE TABLE `breeze_brand`;
TRUNCATE TABLE `breeze_category`;
TRUNCATE TABLE `breeze_category_brand`;
TRUNCATE TABLE `breeze_category_parameter`;
TRUNCATE TABLE `breeze_category_parameter_group`;
TRUNCATE TABLE `breeze_category_parameter_group_rel`;
TRUNCATE TABLE `breeze_category_specification`;
TRUNCATE TABLE `breeze_parameters`;
TRUNCATE TABLE `breeze_specification`;
TRUNCATE TABLE `breeze_spec_values`;

-- ---------- 商品 ----------
TRUNCATE TABLE `breeze_goods`;
TRUNCATE TABLE `breeze_goods_sku`;
TRUNCATE TABLE `breeze_goods_gallery`;
TRUNCATE TABLE `breeze_goods_params`;
TRUNCATE TABLE `breeze_goods_collection`;
TRUNCATE TABLE `breeze_goods_group`;
TRUNCATE TABLE `breeze_goods_group_goods`;
TRUNCATE TABLE `breeze_goods_tag`;
TRUNCATE TABLE `breeze_goods_tag_scope`;
TRUNCATE TABLE `breeze_goods_tag_stat`;
TRUNCATE TABLE `breeze_goods_words`;
TRUNCATE TABLE `breeze_draft_goods`;
TRUNCATE TABLE `breeze_hot_words_history`;

-- ---------- 店铺 / 店员 ----------
TRUNCATE TABLE `breeze_store`;
TRUNCATE TABLE `breeze_store_detail`;
TRUNCATE TABLE `breeze_store_address`;
TRUNCATE TABLE `breeze_store_collection`;
TRUNCATE TABLE `breeze_store_flow`;
TRUNCATE TABLE `breeze_store_goods_label`;
TRUNCATE TABLE `breeze_store_logistics`;
TRUNCATE TABLE `breeze_store_message`;
TRUNCATE TABLE `breeze_store_role`;
TRUNCATE TABLE `breeze_store_menu_role`;
TRUNCATE TABLE `breeze_store_department`;
TRUNCATE TABLE `breeze_store_department_role`;
TRUNCATE TABLE `breeze_store_data_report_form`;
TRUNCATE TABLE `breeze_clerk`;
TRUNCATE TABLE `breeze_clerk_role`;
TRUNCATE TABLE `breeze_freight_template`;
TRUNCATE TABLE `breeze_freight_template_child`;

-- ---------- 会员 ----------
TRUNCATE TABLE `breeze_member`;
TRUNCATE TABLE `breeze_member_address`;
TRUNCATE TABLE `breeze_member_wallet`;
TRUNCATE TABLE `breeze_member_benefit`;
TRUNCATE TABLE `breeze_member_coupon`;
TRUNCATE TABLE `breeze_member_coupon_sign`;
TRUNCATE TABLE `breeze_member_evaluation`;
TRUNCATE TABLE `breeze_member_experience_log`;
TRUNCATE TABLE `breeze_member_grade_benefit_grant`;
TRUNCATE TABLE `breeze_member_group`;
TRUNCATE TABLE `breeze_member_group_user`;
TRUNCATE TABLE `breeze_member_level_record`;
TRUNCATE TABLE `breeze_member_message`;
TRUNCATE TABLE `breeze_member_notice`;
TRUNCATE TABLE `breeze_member_notice_log`;
TRUNCATE TABLE `breeze_member_notice_senter`;
TRUNCATE TABLE `breeze_member_points_history`;
TRUNCATE TABLE `breeze_member_receipt`;
TRUNCATE TABLE `breeze_member_share_buy_log`;
TRUNCATE TABLE `breeze_member_share_code`;
TRUNCATE TABLE `breeze_member_share_log`;
TRUNCATE TABLE `breeze_member_share_register_log`;
TRUNCATE TABLE `breeze_member_sign`;
TRUNCATE TABLE `breeze_member_statistics_data`;
TRUNCATE TABLE `breeze_member_withdraw_apply`;
TRUNCATE TABLE `breeze_connect`;
TRUNCATE TABLE `breeze_connect_config`;
TRUNCATE TABLE `breeze_foot_print`;

-- ---------- 订单 / 交易 / 财务 ----------
TRUNCATE TABLE `breeze_order`;
TRUNCATE TABLE `breeze_order_item`;
TRUNCATE TABLE `breeze_order_log`;
TRUNCATE TABLE `breeze_order_package`;
TRUNCATE TABLE `breeze_order_package_item`;
TRUNCATE TABLE `breeze_order_complaint`;
TRUNCATE TABLE `breeze_order_complaint_communication`;
TRUNCATE TABLE `breeze_order_gift_card_record`;
TRUNCATE TABLE `breeze_trade`;
TRUNCATE TABLE `breeze_bill`;
TRUNCATE TABLE `breeze_receipt`;
TRUNCATE TABLE `breeze_recharge`;
TRUNCATE TABLE `breeze_refund_log`;
TRUNCATE TABLE `breeze_wallet_log`;
TRUNCATE TABLE `payment_log`;

-- ---------- 营销 ----------
TRUNCATE TABLE `breeze_coupon`;
TRUNCATE TABLE `breeze_coupon_activity`;
TRUNCATE TABLE `breeze_coupon_activity_item`;
TRUNCATE TABLE `breeze_full_discount`;
TRUNCATE TABLE `breeze_flash_discount`;
TRUNCATE TABLE `breeze_nth_item_discount`;
TRUNCATE TABLE `breeze_pintuan`;
TRUNCATE TABLE `breeze_promotion_goods`;
TRUNCATE TABLE `breeze_seckill`;
TRUNCATE TABLE `breeze_seckill_apply`;
TRUNCATE TABLE `breeze_kanjia_activity`;
TRUNCATE TABLE `breeze_kanjia_activity_goods`;
TRUNCATE TABLE `breeze_kanjia_activity_log`;
TRUNCATE TABLE `breeze_points_goods`;
TRUNCATE TABLE `breeze_points_goods_category`;
TRUNCATE TABLE `breeze_wholesale`;
TRUNCATE TABLE `breeze_special`;
TRUNCATE TABLE `breeze_gift_card_cash_activity`;
TRUNCATE TABLE `breeze_gift_card_cash_create_batch`;
TRUNCATE TABLE `breeze_gift_card_cash_credential`;
TRUNCATE TABLE `breeze_gift_card_cash_issue_batch`;
TRUNCATE TABLE `breeze_gift_card_cash_user_card`;

-- ---------- 分销 ----------
TRUNCATE TABLE `breeze_distribution`;
TRUNCATE TABLE `breeze_distribution_cash`;
TRUNCATE TABLE `breeze_distribution_goods`;
TRUNCATE TABLE `breeze_distribution_order`;
TRUNCATE TABLE `breeze_distribution_selected_goods`;

-- ---------- 采购 / 库存 / 报损 ----------
TRUNCATE TABLE `breeze_procurement_order`;
TRUNCATE TABLE `breeze_procurement_order_item`;
TRUNCATE TABLE `breeze_procurement_inbound`;
TRUNCATE TABLE `breeze_procurement_inbound_item`;
TRUNCATE TABLE `breeze_purchase_order`;
TRUNCATE TABLE `breeze_purchase_order_item`;
TRUNCATE TABLE `breeze_purchase_quoted`;
TRUNCATE TABLE `breeze_purchase_quoted_item`;
TRUNCATE TABLE `breeze_inventory_count`;
TRUNCATE TABLE `breeze_inventory_count_item`;
TRUNCATE TABLE `breeze_damage_report`;
TRUNCATE TABLE `breeze_damage_report_item`;
TRUNCATE TABLE `breeze_stock_reason`;

-- ---------- 直播 / 小程序直播 ----------
TRUNCATE TABLE `breeze_live_block`;
TRUNCATE TABLE `breeze_live_coupon`;
TRUNCATE TABLE `breeze_live_goods`;
TRUNCATE TABLE `breeze_live_message`;
TRUNCATE TABLE `breeze_live_room`;
TRUNCATE TABLE `breeze_live_user`;
TRUNCATE TABLE `breeze_studio`;
TRUNCATE TABLE `breeze_studio_commodity`;
TRUNCATE TABLE `breeze_commodity`;

-- ---------- 微信视频号 ----------
TRUNCATE TABLE `breeze_wx_channel_category`;
TRUNCATE TABLE `breeze_wx_channel_category_mapping`;
TRUNCATE TABLE `breeze_wx_channel_goods`;
TRUNCATE TABLE `breeze_wx_channel_order`;
TRUNCATE TABLE `breeze_wx_channel_refund`;

-- ---------- IM / 客服 / 消息 ----------
TRUNCATE TABLE `breeze_im_message`;
TRUNCATE TABLE `breeze_im_talk`;
TRUNCATE TABLE `breeze_message`;
TRUNCATE TABLE `breeze_seat`;
TRUNCATE TABLE `breeze_seat_setting`;
TRUNCATE TABLE `breeze_service_notice`;
TRUNCATE TABLE `breeze_sms_reach`;

-- ---------- 页面装修 / 文件 / 其它 ----------
TRUNCATE TABLE `breeze_page_data`;
TRUNCATE TABLE `breeze_file`;
TRUNCATE TABLE `breeze_file_directory`;
TRUNCATE TABLE `breeze_feedback`;
TRUNCATE TABLE `breeze_qa`;
TRUNCATE TABLE `breeze_short_link`;
TRUNCATE TABLE `breeze_verification_source`;
TRUNCATE TABLE `breeze_system_log`;
TRUNCATE TABLE `breeze_department`;
TRUNCATE TABLE `breeze_department_role`;
TRUNCATE TABLE `breeze_data_report_form`;
TRUNCATE TABLE `breeze_data_report_form_item`;
TRUNCATE TABLE `breeze_s_platform_view_data`;

-- ---------- XXL-JOB 运行日志（保留任务配置与用户） ----------
TRUNCATE TABLE `xxl_job_log`;
TRUNCATE TABLE `xxl_job_log_report`;
TRUNCATE TABLE `xxl_job_logglue`;
TRUNCATE TABLE `xxl_job_registry`;

SET FOREIGN_KEY_CHECKS = 1;

-- =============================================================================
-- 执行后建议检查：
--   1. 管理端能否用 admin 登录
--   2. 菜单是否正常
--   3. 修改 breeze_setting 中的域名 / OSS / 支付 / 短信配置
--   4. 重新创建类目、店铺、商品
-- =============================================================================
