/**
 * buyer 业务 VO：模板 / 脚本实际用到的字段。
 * 新代码优先本文件具体接口；迁移期索引暂用 `any`，随 B5 分批收紧。
 */

export type Id = string | number;

/** id 列表（优惠券 / 礼品卡凭证等） */
export type IdList = Array<string | number>;

/** 地区节点（省 / 市 / 区 / 街道） */
export type RegionNode = {
  id?: Id;
  name?: string;
  level?: string;
  children?: RegionNode[];
  [key: string]: unknown;
};

/** 分类树节点 */
export type CategoryNode = {
  id?: Id;
  name?: string;
  level?: number | string;
  parentId?: Id;
  children?: CategoryNode[];
  [key: string]: unknown;
};

/** 商品详情媒体项 */
export interface MediaItem {
  type?: "image" | "video" | string;
  url?: string;
  poster?: string;
  [key: string]: unknown;
}

/** SKU 规格选项 */
export interface SpecOption {
  name?: string;
  value?: string;
  values?: Array<string | SpecOption>;
  [key: string]: unknown;
}

/** 促销条目（秒杀 / 满减等） */
export interface PromotionEntry {
  endTime?: string | number;
  startTime?: string | number;
  fullMinus?: string | number;
  fullRate?: string | number;
  fullMoney?: string | number;
  title?: string;
  promotionName?: string;
  [key: string]: unknown;
}

/** 商品页促销映射 */
export interface PromotionMap {
  SECKILL?: PromotionEntry;
  SINGLE_REDUCTION?: PromotionEntry;
  FULL_DISCOUNT?: PromotionEntry;
  COUPON?: CouponRow[] | PromotionEntry[];
  [key: string]: PromotionEntry | CouponRow[] | PromotionEntry[] | undefined;
}

/** SKU / 商品摘要（详情、列表、购物车、足迹等） */
export interface GoodsSku {
  id?: Id;
  skuId?: Id;
  goodsId?: Id;
  goodsName?: string;
  goodsTitle?: string;
  name?: string;
  sellingPoint?: string;
  thumbnail?: string;
  image?: string;
  small?: string;
  original?: string;
  price?: string | number;
  originalPrice?: string | number;
  promotionPrice?: string | number;
  quantity?: number;
  buyCount?: number;
  commentNum?: number;
  grade?: number | string;
  storeId?: Id;
  storeName?: string;
  sn?: string;
  simpleSpecs?: string;
  salesModel?: string;
  goodsType?: string;
  undercarriage?: boolean | number | string;
  authFlag?: string;
  marketEnable?: string;
  categoryName?: string | string[];
  categoryPath?: string;
  intro?: string;
  mobileIntro?: string;
  goodsVideo?: string;
  goodsGalleryList?: string[];
  goodsGalleryListVO?: Array<{
    original?: string;
    small?: string;
    thumbnail?: string;
    [key: string]: unknown;
  }>;
  specs?: SpecOption[] | Record<string, unknown> | Array<Record<string, unknown>>;
  specList?: SpecOption[];
  data?: GoodsSku;
  [key: string]: unknown;
}

/** 购物车行 */
export interface CartGoods {
  id?: Id;
  num?: number;
  checked?: boolean | number | string;
  goodsSku?: GoodsSku;
  storeId?: Id;
  storeName?: string;
  skuId?: Id;
  goodsId?: Id;
  price?: string | number;
  purchasePrice?: string | number;
  subTotal?: string | number;
  errorMessage?: string;
  isCollected?: boolean | number | string;
  [key: string]: unknown;
}

/** 购物车店铺分组 */
export interface CartShop {
  id?: Id;
  storeId?: Id;
  storeName?: string;
  checked?: boolean | number | string;
  skuList?: CartGoods[];
  couponList?: CouponRow[];
  remark?: string;
  deliveryMethod?: string;
  promotionNotice?: string;
  [key: string]: unknown;
}

/** 价格明细 */
export interface PriceDetail {
  goodsPrice?: string | number;
  freightPrice?: string | number;
  discountPrice?: string | number;
  couponPrice?: string | number;
  flowPrice?: string | number;
  payPoint?: string | number;
  billPrice?: string | number;
  [key: string]: unknown;
}

/** 卡密行 */
export interface CardKeyRow {
  cardNo?: string;
  cardSecret?: string;
  allocatedTime?: string;
  [key: string]: unknown;
}

/** 订单商品行 */
export interface OrderItem {
  id?: Id;
  sn?: string;
  skuId?: Id;
  goodsId?: Id;
  goodsName?: string;
  image?: string;
  thumbnail?: string;
  num?: number;
  price?: string | number;
  goodsPrice?: string | number;
  flowPrice?: string | number;
  unitPrice?: string | number;
  afterSaleStatus?: string;
  complainStatus?: string;
  commentStatus?: string;
  promotionType?: string;
  cardKeys?: CardKeyRow[];
  cardKeyFulfillStatus?: string;
  [key: string]: unknown;
}

/** 订单可操作项 */
export interface OrderAllowOperation {
  pay?: boolean;
  rog?: boolean;
  cancel?: boolean;
  showLogistics?: boolean;
  [key: string]: unknown;
}

/** 订单日志 */
export interface OrderLog {
  createTime?: string;
  message?: string;
  messageType?: string | number;
  [key: string]: unknown;
}

/** 发货包裹 */
export interface OrderPackage {
  /** 包裹内的商品行 */
  orderPackageItemList?: OrderPackageItem[];
  logisticsNo?: string;
  logisticsCode?: string;
  logisticsName?: string;
  logisticsTime?: string;
  deliveryRemark?: string;
  fulfillmentMode?: string;
  traces?: LogisticsTrace[];
  [key: string]: unknown;
}

/** 发货包裹里的商品行 */
export interface OrderPackageItem {
  goodsName?: string;
  logisticsTime?: string;
  deliverNumber?: number | string;
  [key: string]: unknown;
}

/** 物流轨迹点 */
export interface LogisticsTrace {
  AcceptTime?: string;
  AcceptStation?: string;
  [key: string]: unknown;
}

/** 物流详情 */
export interface LogisticsInfo {
  traces?: LogisticsTrace[];
  shipper?: string;
  logisticCode?: string;
  [key: string]: unknown;
}

/** 订单（嵌套 order 对象 / 列表行） */
export interface OrderRow {
  /** 价格明细（运费 / 优惠券 / 礼品卡 / 改价） */
  priceDetailDTO?: PriceDetail;
  id?: Id;
  sn?: string;
  orderStatus?: string;
  orderStatusValue?: string;
  payStatus?: string;
  payStatusValue?: string;
  deliverStatus?: string;
  deliverStatusValue?: string;
  createTime?: string;
  updateTime?: string;
  flowPrice?: string | number;
  goodsPrice?: string | number;
  freightPrice?: string | number;
  storeId?: Id;
  storeName?: string;
  orderItems?: OrderItem[];
  orderItemList?: OrderItem[];
  memberName?: string;
  consigneeName?: string;
  consigneeMobile?: string;
  consigneeDetail?: string;
  consigneeAddressPath?: string;
  deliveryMethod?: string;
  deliveryMethodValue?: string;
  paymentMethodValue?: string;
  logisticsName?: string;
  logisticsNo?: string;
  clientType?: string;
  canReturn?: boolean;
  groupAfterSaleStatus?: string;
  orderType?: string;
  receiptId?: Id;
  pickupCardId?: Id;
  verificationCode?: string;
  storeAddressPath?: string;
  storeAddressMobile?: string;
  [key: string]: unknown;
}

/**
 * 订单详情页根对象（API result）。
 * 含扁平字段 + 嵌套 order / orderItems / receipt。
 */
export interface OrderDetail {
  sn?: string;
  createTime?: string;
  updateTime?: string;
  deliveryMethod?: string;
  deliveryMethodValue?: string;
  paymentMethodValue?: string;
  payStatus?: string;
  payStatusValue?: string;
  orderStatus?: string;
  orderStatusValue?: string;
  deliverStatusValue?: string;
  verificationCode?: string;
  consigneeName?: string;
  consigneeMobile?: string;
  consigneeAddressPath?: string;
  consigneeDetail?: string;
  storeAddressPath?: string;
  storeAddressMobile?: string;
  pickupCardId?: Id;
  receiptId?: Id;
  order?: OrderRow;
  orderItems?: OrderItem[];
  orderLogs?: OrderLog[];
  allowOperation?: OrderAllowOperation;
  allowOperationVO?: OrderAllowOperation;
  receipt?: InvoiceRow;
  [key: string]: unknown;
}

/** 优惠券 */
export interface CouponRow {
  id?: Id;
  couponId?: Id;
  couponName?: string;
  couponType?: string;
  price?: string | number;
  couponDiscount?: string | number;
  discount?: string | number;
  consumeThreshold?: number | string;
  scopeType?: string;
  storeId?: Id;
  storeName?: string;
  startTime?: string;
  endTime?: string;
  getType?: string;
  platformFlag?: boolean | string | number;
  disabled?: boolean | number | string;
  [key: string]: unknown;
}

/** 收货地址 */
export interface AddressRow {
  id?: Id;
  name?: string;
  mobile?: string;
  /** 表单展示用地区文案（接口字段多为 consigneeAddressPath） */
  address?: string;
  /** 展示用地区路径（逗号分隔字符串） */
  consigneeAddressPath?: string;
  consigneeAddressIdPath?: string | string[];
  detail?: string;
  alias?: string;
  isDefault?: boolean | number | string;
  lat?: string | number;
  lon?: string | number;
  [key: string]: unknown;
}

/** 收藏 / 足迹 */
export interface CollectRow {
  id?: Id;
  skuId?: Id;
  goodsId?: Id;
  goodsName?: string;
  image?: string;
  thumbnail?: string;
  price?: string | number;
  storeId?: Id;
  storeName?: string;
  [key: string]: unknown;
}

/** 店铺 */
export interface StoreRow {
  id?: Id;
  storeId?: Id;
  storeName?: string;
  storeLogo?: string;
  storeAddressPath?: string;
  selfOperated?: boolean | number | string;
  collectionNum?: number;
  goodsNum?: number;
  [key: string]: unknown;
}

/** 售后 */
export interface AfterSaleRow {
  id?: Id;
  sn?: string;
  orderSn?: string;
  serviceStatus?: string;
  serviceType?: string;
  goodsId?: Id;
  skuId?: Id;
  goodsName?: string;
  image?: string;
  num?: number;
  applyRefundPrice?: string | number;
  storeId?: Id;
  storeName?: string;
  createTime?: string;
  [key: string]: unknown;
}

/** 交易投诉 */
export interface ComplainRow {
  id?: Id;
  sn?: string;
  orderSn?: string;
  complainStatus?: string;
  complainTopic?: string;
  content?: string;
  /** 接口多为逗号分隔字符串 */
  images?: string;
  appealImages?: string;
  orderComplaintCommunications?: Array<Record<string, any>>;
  createTime?: string;
  [key: string]: unknown;
}

/** 收银台交易详情 */
export interface PayTradeDetail {
  price?: string | number;
  walletValue?: string | number;
  autoCancel?: number | string;
  /** 可用支付方式：字符串（ALIPAY / WECHAT / WALLET）或带名称与渠道的对象 */
  support?: Array<string | { name?: string; way?: string; [key: string]: unknown }>;
  [key: string]: unknown;
}

/** 会员积分汇总 */
export interface PointSummary {
  point?: string | number;
  totalPoint?: string | number;
  [key: string]: unknown;
}

/** 会员消息 */
export interface MemberMessage {
  id?: Id;
  title?: string;
  content?: string;
  createTime?: string;
  status?: string | number;
  read?: boolean | number | string;
  [key: string]: unknown;
}

/** 发票 */
export interface InvoiceRow {
  id?: Id;
  receiptTitle?: string;
  personalName?: string;
  companyName?: string;
  taxpayerId?: string;
  receiptContent?: string;
  receiptPhone?: string;
  receiptEmail?: string;
  companyAddress?: string;
  companyPhone?: string;
  bankName?: string;
  bankAccount?: string;
  receiptType?: string | number;
  invoiceKind?: string;
  invoiceAddress?: string;
  invoiceFileUrl?: string;
  [key: string]: unknown;
}

/** 会员资料 / 用户信息 */
export interface MemberInfo {
  id?: Id;
  nickName?: string;
  username?: string;
  face?: string;
  mobile?: string;
  sex?: string | number | boolean;
  birthday?: string | Date | number | null;
  region?: string;
  regionId?: string | string[];
  [key: string]: unknown;
}

/** 店铺入驻表单（三步共用松散字段，逐步收窄） */
export interface ShopEntryForm {
  companyName?: string;
  companyAddressIdPath?: string | string[];
  companyAddressPath?: string;
  companyAddress?: string;
  employeeNum?: string | number;
  companyPhone?: string;
  registeredCapital?: string | number;
  linkName?: string;
  linkPhone?: string;
  companyEmail?: string;
  licenseNum?: string;
  scope?: string;
  legalName?: string;
  legalId?: string;
  legalPhoto?: string[];
  licencePhoto?: string[];
  settlementBankAccountName?: string;
  settlementBankAccountNum?: string;
  settlementBankBranchName?: string;
  settlementBankJointName?: string;
  storeName?: string;
  /** 表单阶段多为 string[]，提交前再拼成逗号串 */
  storeLogo?: string | string[];
  storeDesc?: string;
  goodsManagementCategory?: string | string[];
  [key: string]: unknown;
}

/** 装修楼层 / 行 */
export interface DecorateRow {
  type?: string;
  list?: DecorateSelected[];
  options?: Record<string, unknown>;
  componentStyle?: Record<string, unknown>;
  rowStyle?: Record<string, unknown>;
  children?: DecorateRow[];
  [key: string]: unknown;
}

/** 会员等级 */
export interface MemberGrade {
  id?: Id;
  gradeName?: string;
  gradeImage?: string;
  gradeSort?: number | string;
  requiredExperience?: number | string;
  gradeState?: string;
  [key: string]: unknown;
}

export interface MemberBenefit {
  id?: Id;
  benefitName?: string;
  benefitState?: string;
  benefitConfig?: string;
  icon?: string;
  description?: string;
  [key: string]: unknown;
}

export interface MemberGradeDetail {
  grade?: MemberGrade;
  benefits?: MemberBenefit[];
  [key: string]: unknown;
}

/** 文章 / 分类 */
export interface ArticleRow {
  id?: Id;
  title?: string;
  content?: string;
  categoryId?: Id;
  sort?: number | string;
  [key: string]: unknown;
}

export interface ArticleCategory {
  id?: Id;
  articleCategoryName?: string;
  name?: string;
  children?: ArticleCategory[];
  [key: string]: unknown;
}

/** 物流公司 */
export interface LogisticsCompany {
  id?: Id;
  name?: string;
  [key: string]: unknown;
}

/** 礼品卡 */
export interface GiftCardRow {
  id?: Id;
  cardNo?: string;
  cardSecret?: string;
  faceValue?: string | number;
  memberCardStatus?: string;
  tradeSn?: string;
  createTime?: string;
  [key: string]: unknown;
}

/** 积分商品（列表顶层字段；详情才有 goodsSku） */
export interface PointGoodsRow {
  id?: Id;
  goodsId?: Id;
  skuId?: Id;
  goodsName?: string;
  thumbnail?: string;
  points?: string | number;
  activePrice?: string | number;
  originalPrice?: string | number;
  pointsGoodsCategoryId?: Id;
  goodsSku?: GoodsSku;
  [key: string]: unknown;
}

/** 钱包 / 充值 / 提现列表行 */
export interface WalletLogRow {
  id?: Id;
  money?: string | number;
  detail?: string;
  createTime?: string;
  [key: string]: unknown;
}

export interface RechargeRow {
  id?: Id;
  rechargeSn?: string;
  rechargeMoney?: string | number;
  rechargeWay?: string;
  payStatus?: string;
  createTime?: string;
  [key: string]: unknown;
}

export interface WithdrawRow {
  id?: Id;
  applyMoney?: string | number;
  applyStatus?: string;
  createTime?: string;
  [key: string]: unknown;
}

/** 分页列表壳（模板常读 records / total） */
export interface PageData<T = unknown> {
  records?: T[];
  total?: number;
  pages?: number;
  current?: number;
  size?: number;
  [key: string]: unknown;
}

/** 分页查询参数（表单 / 列表） */
export interface PageQuery {
  pageNumber?: number;
  pageSize?: number;
  sort?: string;
  order?: string;
  keywords?: string;
  [key: string]: unknown;
}

/** 登录 / 短信表单 */
export interface LoginForm {
  username?: string;
  password?: string;
  [key: string]: unknown;
}

export interface SmsLoginForm {
  mobile?: string;
  code?: string;
  [key: string]: unknown;
}

/** Token 对 */
export interface TokenPair {
  accessToken?: string;
  refreshToken?: string;
  [key: string]: unknown;
}

/** 验证码拼图数据 */
export interface VerifyPuzzle {
  backImage?: string;
  slidingImage?: string;
  originalHeight?: number;
  originalWidth?: number;
  sliderWidth?: number;
  sliderHeight?: number;
  [key: string]: unknown;
}

/** 装修 / 选中项（链接与展示） */
export interface DecorateSelected {
  url?: string;
  name?: string;
  img?: string;
  [key: string]: unknown;
}
